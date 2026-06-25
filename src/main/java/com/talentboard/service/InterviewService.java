package com.talentboard.service;

import com.talentboard.entity.Application;
import com.talentboard.entity.Interview;
import com.talentboard.entity.User;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.enums.InterviewResult;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.InterviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InterviewService implements IInterviewService{

    private final InterviewRepository interviewRepository;
    private final IApplicationService applicationService;

    public Interview schedule(Interview interview, Long applicationId, User interviewer) {
        Application application = applicationService.findById(applicationId);

        if (interview.getInterviewDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Interview date cannot be in the past");
        }

        interview.setApplication(application);
        interview.setInterviewer(interviewer);
        interview.setResult(InterviewResult.PENDING);

        if (application.getStatus() == ApplicationStatus.APPLIED ||
                application.getStatus() == ApplicationStatus.REVIEWING) {
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            applicationService.changeStatus(application.getId(),
                    ApplicationStatus.INTERVIEW_SCHEDULED, interviewer);
        }

        return interviewRepository.save(interview);
    }

    public Interview recordResult(Long id, InterviewResult result, String observations, User currentUser) {
        Interview interview = findById(id);

        interview.setResult(result);
        interview.setObservations(observations);

        if (result == InterviewResult.APPROVED || result == InterviewResult.REJECTED) {
            applicationService.changeStatus(
                    interview.getApplication().getId(),
                    ApplicationStatus.INTERVIEWED,
                    currentUser
            );
        }

        return interviewRepository.save(interview);
    }

    public Interview reschedule(Long id, LocalDate newDate, java.time.LocalTime newTime) {
        Interview interview = findById(id);

        if (newDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Interview date cannot be in the past");
        }

        interview.setInterviewDate(newDate);
        interview.setInterviewTime(newTime);
        return interviewRepository.save(interview);
    }

    @Transactional(readOnly = true)
    public Interview findById(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview", id));
    }

    @Transactional(readOnly = true)
    public List<Interview> findByApplication(Long applicationId) {
        return interviewRepository.findByApplicationId(applicationId);
    }

    @Transactional(readOnly = true)
    public List<Interview> findByInterviewer(Long interviewerId) {
        return interviewRepository.findByInterviewerId(interviewerId);
    }

    @Transactional(readOnly = true)
    public List<Interview> findByCandidate(Long candidateId) {
        return interviewRepository.findByCandidateId(candidateId);
    }

    @Transactional(readOnly = true)
    public List<Interview> findAll() {
        return interviewRepository.findAll();
    }
}