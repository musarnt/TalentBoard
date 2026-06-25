package com.talentboard.service;

import com.talentboard.entity.Application;
import com.talentboard.entity.Interview;
import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.*;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.InterviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("InterviewService Unit Tests")
class InterviewServiceTest {

    @Mock
    private InterviewRepository interviewRepository;

    @Mock
    private ApplicationService applicationService;

    @InjectMocks
    private InterviewService interviewService;

    private User recruiter;
    private User candidate;
    private Vacancy vacancy;
    private Application application;
    private Interview interview;

    @BeforeEach
    void setUp() {
        recruiter = User.builder()
                .id(1L).firstName("John").lastName("Doe")
                .email("john@test.com").role(Role.RECRUITER).active(true)
                .build();

        candidate = User.builder()
                .id(2L).firstName("Jane").lastName("Smith")
                .email("jane@test.com").role(Role.CANDIDATE).active(true)
                .build();

        vacancy = Vacancy.builder()
                .id(1L).title("Java Dev").description("Desc")
                .category("Eng").workModality(WorkModality.REMOTE)
                .status(VacancyStatus.OPEN).recruiter(recruiter)
                .build();

        application = Application.builder()
                .id(1L).candidate(candidate).vacancy(vacancy)
                .status(ApplicationStatus.APPLIED)
                .applicationDate(LocalDate.now())
                .build();

        interview = Interview.builder()
                .id(1L)
                .interviewDate(LocalDate.now().plusDays(7))
                .interviewTime(LocalTime.of(10, 0))
                .type(InterviewType.TECHNICAL)
                .result(InterviewResult.PENDING)
                .build();
    }

    @Nested
    @DisplayName("schedule")
    class Schedule {

        @Test
        @DisplayName("should schedule interview with future date and update application status")
        void happyPath() {
            when(applicationService.findById(1L)).thenReturn(application);
            when(interviewRepository.save(any(Interview.class))).thenReturn(interview);

            Interview result = interviewService.schedule(interview, 1L, recruiter);

            assertThat(result).isNotNull();
            assertThat(result.getResult()).isEqualTo(InterviewResult.PENDING);
            verify(applicationService).changeStatus(1L, ApplicationStatus.INTERVIEW_SCHEDULED, recruiter);
            verify(interviewRepository).save(interview);
        }

        @Test
        @DisplayName("should throw when date is in the past")
        void pastDate() {
            interview.setInterviewDate(LocalDate.now().minusDays(1));

            when(applicationService.findById(1L)).thenReturn(application);

            assertThatThrownBy(() -> interviewService.schedule(interview, 1L, recruiter))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Interview date cannot be in the past");

            verify(interviewRepository, never()).save(any());
        }

        @Test
        @DisplayName("should not change application status if already INTERVIEW_SCHEDULED or beyond")
        void alreadyScheduled() {
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            when(applicationService.findById(1L)).thenReturn(application);
            when(interviewRepository.save(any())).thenReturn(interview);

            interviewService.schedule(interview, 1L, recruiter);

            verify(applicationService, never()).changeStatus(anyLong(), any(), any());
        }
    }

    @Nested
    @DisplayName("recordResult")
    class RecordResult {

        @Test
        @DisplayName("should record APPROVED result and update application to INTERVIEWED")
        void approved() {
            interview.setApplication(application);
            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));
            when(interviewRepository.save(any())).thenReturn(interview);

            interviewService.recordResult(1L, InterviewResult.APPROVED, "Great performance", recruiter);

            assertThat(interview.getResult()).isEqualTo(InterviewResult.APPROVED);
            assertThat(interview.getObservations()).isEqualTo("Great performance");
            verify(applicationService).changeStatus(1L, ApplicationStatus.INTERVIEWED, recruiter);
        }

        @Test
        @DisplayName("should record REJECTED result and update application to INTERVIEWED")
        void rejected() {
            interview.setApplication(application);
            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));
            when(interviewRepository.save(any())).thenReturn(interview);

            interviewService.recordResult(1L, InterviewResult.REJECTED, "Not a fit", recruiter);

            assertThat(interview.getResult()).isEqualTo(InterviewResult.REJECTED);
            verify(applicationService).changeStatus(1L, ApplicationStatus.INTERVIEWED, recruiter);
        }

        @Test
        @DisplayName("should not change application status for PENDING result")
        void pending() {
            interview.setApplication(application);
            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));
            when(interviewRepository.save(any())).thenReturn(interview);

            interviewService.recordResult(1L, InterviewResult.PENDING, null, recruiter);

            verify(applicationService, never()).changeStatus(anyLong(), any(), any());
        }
    }

    @Nested
    @DisplayName("reschedule")
    class Reschedule {

        @Test
        @DisplayName("should update date and time with future date")
        void happyPath() {
            LocalDate newDate = LocalDate.now().plusDays(14);
            LocalTime newTime = LocalTime.of(14, 30);

            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));
            when(interviewRepository.save(any())).thenReturn(interview);

            interviewService.reschedule(1L, newDate, newTime);

            assertThat(interview.getInterviewDate()).isEqualTo(newDate);
            assertThat(interview.getInterviewTime()).isEqualTo(newTime);
        }

        @Test
        @DisplayName("should throw when rescheduling to past date")
        void pastDate() {
            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));

            assertThatThrownBy(() -> interviewService.reschedule(1L, LocalDate.now().minusDays(1), LocalTime.of(10, 0)))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Interview date cannot be in the past");
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return interview when found")
        void found() {
            when(interviewRepository.findById(1L)).thenReturn(Optional.of(interview));
            assertThat(interviewService.findById(1L)).isEqualTo(interview);
        }

        @Test
        @DisplayName("should throw when not found")
        void notFound() {
            when(interviewRepository.findById(99L)).thenReturn(Optional.empty());
            assertThatThrownBy(() -> interviewService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("queries")
    class Queries {

        @Test
        @DisplayName("findByApplication returns interviews for an application")
        void byApplication() {
            when(interviewRepository.findByApplicationId(1L)).thenReturn(List.of(interview));
            assertThat(interviewService.findByApplication(1L)).hasSize(1);
        }

        @Test
        @DisplayName("findByInterviewer returns interviews for an interviewer")
        void byInterviewer() {
            when(interviewRepository.findByInterviewerId(1L)).thenReturn(List.of(interview));
            assertThat(interviewService.findByInterviewer(1L)).hasSize(1);
        }

        @Test
        @DisplayName("findByCandidate returns interviews for a candidate")
        void byCandidate() {
            when(interviewRepository.findByCandidateId(2L)).thenReturn(List.of(interview));
            assertThat(interviewService.findByCandidate(2L)).hasSize(1);
        }

        @Test
        @DisplayName("findAll returns all interviews")
        void findAll() {
            when(interviewRepository.findAll()).thenReturn(List.of(interview));
            assertThat(interviewService.findAll()).hasSize(1);
        }
    }
}