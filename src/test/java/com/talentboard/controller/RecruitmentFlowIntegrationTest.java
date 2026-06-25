package com.talentboard.controller;

import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.*;
import com.talentboard.repository.ApplicationRepository;
import com.talentboard.repository.InterviewRepository;
import com.talentboard.repository.UserRepository;
import com.talentboard.repository.VacancyRepository;
import com.talentboard.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("End-to-End Recruitment Flow Integration Tests")
class RecruitmentFlowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private VacancyRepository vacancyRepository;
    @Autowired private ApplicationRepository applicationRepository;
    @Autowired private InterviewRepository interviewRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private User recruiter;
    private User candidate;
    private Vacancy vacancy;
    private CustomUserDetails recruiterDetails;
    private CustomUserDetails candidateDetails;

    @BeforeEach
    void setUp() {
        interviewRepository.deleteAll();
        applicationRepository.deleteAll();
        vacancyRepository.deleteAll();
        userRepository.deleteAll();

        recruiter = userRepository.save(User.builder()
                .firstName("Recruiter").lastName("Test")
                .email("recruiter@test.com")
                .password(passwordEncoder.encode("Pass123!"))
                .role(Role.RECRUITER).active(true)
                .build());

        candidate = userRepository.save(User.builder()
                .firstName("Candidate").lastName("Test")
                .email("candidate@test.com")
                .password(passwordEncoder.encode("Pass123!"))
                .role(Role.CANDIDATE).active(true)
                .build());

        vacancy = vacancyRepository.save(Vacancy.builder()
                .title("Java Developer")
                .description("Spring Boot position")
                .category("Engineering")
                .workModality(WorkModality.REMOTE)
                .salaryMin(new BigDecimal("3000000"))
                .salaryMax(new BigDecimal("5000000"))
                .status(VacancyStatus.OPEN)
                .publicationDate(LocalDate.now())
                .recruiter(recruiter)
                .build());

        recruiterDetails = new CustomUserDetails(recruiter);
        candidateDetails = new CustomUserDetails(candidate);
    }

    @Test
    @DisplayName("Full flow: candidate applies → recruiter changes status → schedules interview → records result")
    void fullRecruitmentFlow() throws Exception {

        // === STEP 1: Candidate views open vacancies ===
        mockMvc.perform(get("/candidate/vacancies")
                        .with(user(candidateDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("candidate/vacancies"))
                .andExpect(model().attributeExists("vacancies"));

        // === STEP 2: Candidate applies to vacancy ===
        mockMvc.perform(post("/candidate/apply/" + vacancy.getId())
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/candidate/vacancies"));

        var applications = applicationRepository.findByCandidateId(candidate.getId());
        assertThat(applications).hasSize(1);
        assertThat(applications.get(0).getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        Long applicationId = applications.get(0).getId();

        // === STEP 3: Candidate cannot apply again to the same vacancy ===
        mockMvc.perform(post("/candidate/apply/" + vacancy.getId())
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findByCandidateId(candidate.getId())).hasSize(1);

        // === STEP 4: Recruiter views applications for vacancy ===
        mockMvc.perform(get("/recruiter/applications/vacancy/" + vacancy.getId())
                        .with(user(recruiterDetails)))
                .andExpect(status().isOk())
                .andExpect(view().name("recruiter/applications/list"))
                .andExpect(model().attributeExists("applications"));

        // === STEP 5: Recruiter changes application status to REVIEWING ===
        mockMvc.perform(post("/recruiter/applications/" + applicationId + "/status")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("status", "REVIEWING"))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findById(applicationId).get().getStatus())
                .isEqualTo(ApplicationStatus.REVIEWING);

        // === STEP 6: Recruiter adds observation ===
        mockMvc.perform(post("/recruiter/applications/" + applicationId + "/observation")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("observation", "Strong Java background"))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findById(applicationId).get().getObservations())
                .contains("Strong Java background");

        // === STEP 7: Recruiter schedules interview ===
        mockMvc.perform(post("/recruiter/interviews/schedule/" + applicationId)
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("interviewDate", LocalDate.now().plusDays(7).toString())
                        .param("interviewTime", "10:00")
                        .param("type", "TECHNICAL"))
                .andExpect(status().is3xxRedirection());

        var interviews = interviewRepository.findByApplicationId(applicationId);
        assertThat(interviews).hasSize(1);
        assertThat(interviews.get(0).getType()).isEqualTo(InterviewType.TECHNICAL);
        assertThat(interviews.get(0).getResult()).isEqualTo(InterviewResult.PENDING);
        Long interviewId = interviews.get(0).getId();

        assertThat(applicationRepository.findById(applicationId).get().getStatus())
                .isEqualTo(ApplicationStatus.INTERVIEW_SCHEDULED);

        // === STEP 8: Recruiter records interview result ===
        mockMvc.perform(post("/recruiter/interviews/" + interviewId + "/result")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("result", "APPROVED")
                        .param("observations", "Excellent technical skills"))
                .andExpect(status().is3xxRedirection());

        assertThat(interviewRepository.findById(interviewId).get().getResult())
                .isEqualTo(InterviewResult.APPROVED);
        assertThat(applicationRepository.findById(applicationId).get().getStatus())
                .isEqualTo(ApplicationStatus.INTERVIEWED);

        // === STEP 9: Recruiter moves to OFFERED ===
        mockMvc.perform(post("/recruiter/applications/" + applicationId + "/status")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("status", "OFFERED"))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findById(applicationId).get().getStatus())
                .isEqualTo(ApplicationStatus.OFFERED);

        // === STEP 10: Recruiter moves to HIRED ===
        mockMvc.perform(post("/recruiter/applications/" + applicationId + "/status")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("status", "HIRED"))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findById(applicationId).get().getStatus())
                .isEqualTo(ApplicationStatus.HIRED);
    }

    @Test
    @DisplayName("Candidate can withdraw application before finalization")
    void withdrawFlow() throws Exception {
        mockMvc.perform(post("/candidate/apply/" + vacancy.getId())
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection());

        Long appId = applicationRepository.findByCandidateId(candidate.getId()).get(0).getId();

        mockMvc.perform(post("/candidate/applications/" + appId + "/withdraw")
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findById(appId).get().getStatus())
                .isEqualTo(ApplicationStatus.WITHDRAWN);
    }

    @Test
    @DisplayName("Candidate cannot apply to closed vacancy")
    void cannotApplyToClosedVacancy() throws Exception {
        vacancy.setStatus(VacancyStatus.CLOSED);
        vacancyRepository.save(vacancy);

        mockMvc.perform(post("/candidate/apply/" + vacancy.getId())
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection());

        assertThat(applicationRepository.findByCandidateId(candidate.getId())).isEmpty();
    }

    @Test
    @DisplayName("Recruiter cannot access another recruiter's vacancy applications")
    void crossRecruiterAccessBlocked() throws Exception {
        mockMvc.perform(post("/candidate/apply/" + vacancy.getId())
                        .with(csrf())
                        .with(user(candidateDetails)))
                .andExpect(status().is3xxRedirection());

        Long appId = applicationRepository.findByCandidateId(candidate.getId()).get(0).getId();

        User otherRecruiter = userRepository.save(User.builder()
                .firstName("Other").lastName("Recruiter")
                .email("other@test.com")
                .password(passwordEncoder.encode("Pass123!"))
                .role(Role.RECRUITER).active(true)
                .build());
        CustomUserDetails otherDetails = new CustomUserDetails(otherRecruiter);

        mockMvc.perform(post("/recruiter/applications/" + appId + "/status")
                        .with(csrf())
                        .with(user(otherDetails))
                        .param("status", "REVIEWING"))
                .andExpect(status().isOk())
                .andExpect(view().name("error/400"));
    }

    @Test
    @DisplayName("Recruiter full vacancy lifecycle: create → open → close")
    void vacancyLifecycle() throws Exception {
        mockMvc.perform(post("/recruiter/vacancies/create")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("title", "New Position")
                        .param("description", "A new role")
                        .param("category", "Engineering")
                        .param("workModality", "HYBRID"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/recruiter/vacancies"));

        var vacancies = vacancyRepository.findByRecruiterId(recruiter.getId());
        Vacancy created = vacancies.stream()
                .filter(v -> v.getTitle().equals("New Position"))
                .findFirst().orElseThrow();
        assertThat(created.getStatus()).isEqualTo(VacancyStatus.DRAFT);

        mockMvc.perform(post("/recruiter/vacancies/" + created.getId() + "/status")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("status", "OPEN"))
                .andExpect(status().is3xxRedirection());

        assertThat(vacancyRepository.findById(created.getId()).get().getStatus())
                .isEqualTo(VacancyStatus.OPEN);
        assertThat(vacancyRepository.findById(created.getId()).get().getPublicationDate())
                .isEqualTo(LocalDate.now());

        mockMvc.perform(post("/recruiter/vacancies/" + created.getId() + "/status")
                        .with(csrf())
                        .with(user(recruiterDetails))
                        .param("status", "CLOSED"))
                .andExpect(status().is3xxRedirection());

        assertThat(vacancyRepository.findById(created.getId()).get().getStatus())
                .isEqualTo(VacancyStatus.CLOSED);
    }
}