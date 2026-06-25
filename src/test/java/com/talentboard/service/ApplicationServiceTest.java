package com.talentboard.service;

import com.talentboard.entity.Application;
import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.enums.Role;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkModality;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.ApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApplicationService Unit Tests")
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private VacancyService vacancyService;

    @InjectMocks
    private ApplicationService applicationService;

    private User candidate;
    private User recruiter;
    private User otherCandidate;
    private Vacancy openVacancy;
    private Vacancy closedVacancy;
    private Application application;

    @BeforeEach
    void setUp() {
        candidate = User.builder()
                .id(1L).firstName("Jane").lastName("Smith")
                .email("jane@test.com").role(Role.CANDIDATE).active(true)
                .build();

        otherCandidate = User.builder()
                .id(4L).firstName("Other").lastName("Candidate")
                .email("other@test.com").role(Role.CANDIDATE).active(true)
                .build();

        recruiter = User.builder()
                .id(2L).firstName("John").lastName("Doe")
                .email("john@test.com").role(Role.RECRUITER).active(true)
                .build();

        openVacancy = Vacancy.builder()
                .id(1L).title("Java Dev").description("Desc")
                .category("Engineering").workModality(WorkModality.REMOTE)
                .status(VacancyStatus.OPEN).recruiter(recruiter)
                .build();

        closedVacancy = Vacancy.builder()
                .id(2L).title("Closed Position").description("Desc")
                .category("Engineering").workModality(WorkModality.ON_SITE)
                .status(VacancyStatus.CLOSED).recruiter(recruiter)
                .build();

        application = Application.builder()
                .id(1L)
                .candidate(candidate)
                .vacancy(openVacancy)
                .status(ApplicationStatus.APPLIED)
                .applicationDate(LocalDate.now())
                .build();
    }

    @Nested
    @DisplayName("apply")
    class Apply {

        @Test
        @DisplayName("should create application for open vacancy")
        void happyPath() {
            when(vacancyService.findById(1L)).thenReturn(openVacancy);
            when(applicationRepository.existsByCandidateIdAndVacancyId(1L, 1L)).thenReturn(false);
            when(applicationRepository.save(any(Application.class))).thenReturn(application);

            Application result = applicationService.apply(1L, candidate);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
            verify(applicationRepository).save(any(Application.class));
        }

        @Test
        @DisplayName("should throw when vacancy is closed")
        void closedVacancy() {
            when(vacancyService.findById(2L)).thenReturn(closedVacancy);

            assertThatThrownBy(() -> applicationService.apply(2L, candidate))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Cannot apply to a vacancy that is not open");

            verify(applicationRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw when vacancy is in DRAFT status")
        void draftVacancy() {
            Vacancy draft = Vacancy.builder()
                    .id(3L).title("Draft").description("Desc")
                    .category("Eng").workModality(WorkModality.REMOTE)
                    .status(VacancyStatus.DRAFT).recruiter(recruiter)
                    .build();
            when(vacancyService.findById(3L)).thenReturn(draft);

            assertThatThrownBy(() -> applicationService.apply(3L, candidate))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("should throw when candidate already applied")
        void duplicateApplication() {
            when(vacancyService.findById(1L)).thenReturn(openVacancy);
            when(applicationRepository.existsByCandidateIdAndVacancyId(1L, 1L)).thenReturn(true);

            assertThatThrownBy(() -> applicationService.apply(1L, candidate))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("You have already applied to this vacancy");

            verify(applicationRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("changeStatus")
    class ChangeStatus {

        @Test
        @DisplayName("should change status when recruiter owns the vacancy")
        void happyPath() {
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenReturn(application);

            applicationService.changeStatus(1L, ApplicationStatus.REVIEWING, recruiter);

            assertThat(application.getStatus()).isEqualTo(ApplicationStatus.REVIEWING);
        }

        @Test
        @DisplayName("should throw when non-owner recruiter changes status")
        void nonOwner() {
            User otherRecruiter = User.builder()
                    .id(5L).firstName("Other").lastName("Rec")
                    .email("orec@test.com").role(Role.RECRUITER).active(true)
                    .build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

            assertThatThrownBy(() -> applicationService.changeStatus(1L, ApplicationStatus.REVIEWING, otherRecruiter))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("You can only manage applications for your own vacancies");
        }

        @Test
        @DisplayName("should allow admin to change status of any application")
        void adminAccess() {
            User admin = User.builder()
                    .id(3L).firstName("Admin").lastName("User")
                    .email("admin@test.com").role(Role.ADMIN).active(true)
                    .build();

            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenReturn(application);

            assertThatCode(() -> applicationService.changeStatus(1L, ApplicationStatus.REVIEWING, admin))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("addObservation")
    class AddObservation {

        @Test
        @DisplayName("should set observation when empty")
        void firstObservation() {
            application.setObservations(null);
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenReturn(application);

            applicationService.addObservation(1L, "Good candidate", recruiter);

            assertThat(application.getObservations()).isEqualTo("Good candidate");
        }

        @Test
        @DisplayName("should append observation with separator")
        void appendObservation() {
            application.setObservations("First note");
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenReturn(application);

            applicationService.addObservation(1L, "Second note", recruiter);

            assertThat(application.getObservations()).contains("First note");
            assertThat(application.getObservations()).contains("---");
            assertThat(application.getObservations()).contains("Second note");
        }
    }

    @Nested
    @DisplayName("withdraw")
    class Withdraw {

        @Test
        @DisplayName("should withdraw own application")
        void happyPath() {
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            when(applicationRepository.save(any())).thenReturn(application);

            applicationService.withdraw(1L, candidate);

            assertThat(application.getStatus()).isEqualTo(ApplicationStatus.WITHDRAWN);
        }

        @Test
        @DisplayName("should throw when withdrawing another candidate's application")
        void wrongCandidate() {
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

            assertThatThrownBy(() -> applicationService.withdraw(1L, otherCandidate))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("You can only withdraw your own applications");
        }

        @Test
        @DisplayName("should throw when withdrawing a HIRED application")
        void alreadyHired() {
            application.setStatus(ApplicationStatus.HIRED);
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

            assertThatThrownBy(() -> applicationService.withdraw(1L, candidate))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Cannot withdraw a finalized application");
        }

        @Test
        @DisplayName("should throw when withdrawing a REJECTED application")
        void alreadyRejected() {
            application.setStatus(ApplicationStatus.REJECTED);
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));

            assertThatThrownBy(() -> applicationService.withdraw(1L, candidate))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Cannot withdraw a finalized application");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return application when found")
        void found() {
            when(applicationRepository.findById(1L)).thenReturn(Optional.of(application));
            assertThat(applicationService.findById(1L)).isEqualTo(application);
        }

        @Test
        @DisplayName("should throw when not found")
        void notFound() {
            when(applicationRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> applicationService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("queries")
    class Queries {

        @Test
        @DisplayName("findByCandidate returns filtered list")
        void findByCandidate() {
            when(applicationRepository.findByCandidateId(1L)).thenReturn(List.of(application));
            assertThat(applicationService.findByCandidate(1L)).hasSize(1);
        }

        @Test
        @DisplayName("findByVacancy returns filtered list")
        void findByVacancy() {
            when(applicationRepository.findByVacancyId(1L)).thenReturn(List.of(application));
            assertThat(applicationService.findByVacancy(1L)).hasSize(1);
        }

        @Test
        @DisplayName("findAll returns all applications")
        void findAll() {
            when(applicationRepository.findAll()).thenReturn(List.of(application));
            assertThat(applicationService.findAll()).hasSize(1);
        }
    }
}