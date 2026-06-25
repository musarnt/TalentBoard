package com.talentboard.service;

import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.Role;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkModality;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.VacancyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VacancyService Unit Tests")
class VacancyServiceTest {

    @Mock
    private VacancyRepository vacancyRepository;

    @InjectMocks
    private VacancyService vacancyService;

    private User recruiter;
    private User otherRecruiter;
    private User admin;
    private Vacancy vacancy;

    @BeforeEach
    void setUp() {
        recruiter = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").role(Role.RECRUITER).active(true)
                .build();

        otherRecruiter = User.builder()
                .id(2L).firstName("Other").lastName("Recruiter")
                .email("other@test.com").role(Role.RECRUITER).active(true)
                .build();

        admin = User.builder()
                .id(3L).firstName("Admin").lastName("User")
                .email("admin@test.com").role(Role.ADMIN).active(true)
                .build();

        vacancy = Vacancy.builder()
                .id(1L)
                .title("Java Developer")
                .description("Spring Boot position")
                .category("Engineering")
                .workModality(WorkModality.REMOTE)
                .salaryMin(new BigDecimal("3000000"))
                .salaryMax(new BigDecimal("5000000"))
                .status(VacancyStatus.DRAFT)
                .recruiter(recruiter)
                .build();
    }

    @Nested
    @DisplayName("create")
    class Create {

        @Test
        @DisplayName("should create vacancy with DRAFT status and assigned recruiter")
        void happyPath() {
            when(vacancyRepository.save(any(Vacancy.class))).thenReturn(vacancy);

            Vacancy result = vacancyService.create(vacancy, recruiter);

            assertThat(result.getStatus()).isEqualTo(VacancyStatus.DRAFT);
            assertThat(result.getRecruiter()).isEqualTo(recruiter);
            verify(vacancyRepository).save(vacancy);
        }
    }

    @Nested
    @DisplayName("update")
    class Update {

        @Test
        @DisplayName("should update vacancy fields when owner")
        void happyPath() {
            Vacancy updated = Vacancy.builder()
                    .title("Senior Java Developer")
                    .description("Updated description")
                    .category("Tech")
                    .workModality(WorkModality.HYBRID)
                    .salaryMin(new BigDecimal("4000000"))
                    .salaryMax(new BigDecimal("7000000"))
                    .closingDate(LocalDate.now().plusDays(30))
                    .build();

            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
            when(vacancyRepository.save(any(Vacancy.class))).thenReturn(vacancy);

            vacancyService.update(1L, updated, recruiter);

            assertThat(vacancy.getTitle()).isEqualTo("Senior Java Developer");
            assertThat(vacancy.getCategory()).isEqualTo("Tech");
            assertThat(vacancy.getWorkModality()).isEqualTo(WorkModality.HYBRID);
        }

        @Test
        @DisplayName("should throw BusinessException when non-owner tries to update")
        void nonOwner() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

            assertThatThrownBy(() -> vacancyService.update(1L, new Vacancy(), otherRecruiter))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("You can only manage your own vacancies");
        }

        @Test
        @DisplayName("should allow admin to update any vacancy")
        void adminCanUpdate() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
            when(vacancyRepository.save(any(Vacancy.class))).thenReturn(vacancy);

            assertThatCode(() -> vacancyService.update(1L, vacancy, admin))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("changeStatus")
    class ChangeStatus {

        @Test
        @DisplayName("should set publication date when opening for the first time")
        void openSetsPublicationDate() {
            vacancy.setPublicationDate(null);
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
            when(vacancyRepository.save(any())).thenReturn(vacancy);

            vacancyService.changeStatus(1L, VacancyStatus.OPEN, recruiter);

            assertThat(vacancy.getStatus()).isEqualTo(VacancyStatus.OPEN);
            assertThat(vacancy.getPublicationDate()).isEqualTo(LocalDate.now());
        }

        @Test
        @DisplayName("should not overwrite publication date on subsequent opens")
        void reopenKeepsDate() {
            LocalDate originalDate = LocalDate.of(2025, 1, 1);
            vacancy.setPublicationDate(originalDate);
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
            when(vacancyRepository.save(any())).thenReturn(vacancy);

            vacancyService.changeStatus(1L, VacancyStatus.OPEN, recruiter);

            assertThat(vacancy.getPublicationDate()).isEqualTo(originalDate);
        }

        @Test
        @DisplayName("should close vacancy")
        void close() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));
            when(vacancyRepository.save(any())).thenReturn(vacancy);

            vacancyService.changeStatus(1L, VacancyStatus.CLOSED, recruiter);

            assertThat(vacancy.getStatus()).isEqualTo(VacancyStatus.CLOSED);
        }

        @Test
        @DisplayName("should throw when non-owner changes status")
        void nonOwner() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

            assertThatThrownBy(() -> vacancyService.changeStatus(1L, VacancyStatus.OPEN, otherRecruiter))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return vacancy when found")
        void found() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

            assertThat(vacancyService.findById(1L)).isEqualTo(vacancy);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void notFound() {
            when(vacancyRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> vacancyService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("queries")
    class Queries {

        @Test
        @DisplayName("findAll returns all vacancies")
        void findAll() {
            when(vacancyRepository.findAll()).thenReturn(List.of(vacancy));
            assertThat(vacancyService.findAll()).hasSize(1);
        }

        @Test
        @DisplayName("findByRecruiter returns filtered list")
        void findByRecruiter() {
            when(vacancyRepository.findByRecruiterId(1L)).thenReturn(List.of(vacancy));
            assertThat(vacancyService.findByRecruiter(1L)).hasSize(1);
        }

        @Test
        @DisplayName("findOpen returns only OPEN vacancies")
        void findOpen() {
            vacancy.setStatus(VacancyStatus.OPEN);
            when(vacancyRepository.findByStatus(VacancyStatus.OPEN)).thenReturn(List.of(vacancy));
            assertThat(vacancyService.findOpen()).hasSize(1);
        }
    }

    @Nested
    @DisplayName("delete")
    class Delete {

        @Test
        @DisplayName("should delete existing vacancy")
        void happyPath() {
            when(vacancyRepository.findById(1L)).thenReturn(Optional.of(vacancy));

            vacancyService.delete(1L);

            verify(vacancyRepository).delete(vacancy);
        }

        @Test
        @DisplayName("should throw when vacancy not found")
        void notFound() {
            when(vacancyRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> vacancyService.delete(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}