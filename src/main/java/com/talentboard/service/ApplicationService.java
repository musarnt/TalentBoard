package com.talentboard.service;

import com.talentboard.entity.Application;
import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApplicationService implements IApplicationService{

    private final ApplicationRepository applicationRepository;
    private final IVacancyService vacancyService;

    public Application apply(Long vacancyId, User candidate) {
        Vacancy vacancy = vacancyService.findById(vacancyId);

        if (vacancy.getStatus() != VacancyStatus.OPEN) {
            throw new BusinessException("Cannot apply to a vacancy that is not open");
        }

        if (applicationRepository.existsByCandidateIdAndVacancyId(candidate.getId(), vacancyId)) {
            throw new BusinessException("You have already applied to this vacancy");
        }

        Application application = Application.builder()
                .candidate(candidate)
                .vacancy(vacancy)
                .status(ApplicationStatus.APPLIED)
                .applicationDate(LocalDate.now())
                .build();

        return applicationRepository.save(application);
    }

    public Application changeStatus(Long id, ApplicationStatus newStatus, User currentUser) {
        Application application = findById(id);
        validateRecruiterAccess(application, currentUser);
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    public Application addObservation(Long id, String observation, User currentUser) {
        Application application = findById(id);
        validateRecruiterAccess(application, currentUser);

        String current = application.getObservations();
        String updated = (current == null || current.isBlank())
                ? observation
                : current + "\n---\n" + observation;

        application.setObservations(updated);
        return applicationRepository.save(application);
    }

    public Application withdraw(Long id, User candidate) {
        Application application = findById(id);
        if (!application.getCandidate().getId().equals(candidate.getId())) {
            throw new BusinessException("You can only withdraw your own applications");
        }
        if (application.getStatus() == ApplicationStatus.HIRED ||
                application.getStatus() == ApplicationStatus.REJECTED) {
            throw new BusinessException("Cannot withdraw a finalized application");
        }
        application.setStatus(ApplicationStatus.WITHDRAWN);
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application", id));
    }

    @Transactional(readOnly = true)
    public List<Application> findByCandidate(Long candidateId) {
        return applicationRepository.findByCandidateId(candidateId);
    }

    @Transactional(readOnly = true)
    public List<Application> findByVacancy(Long vacancyId) {
        return applicationRepository.findByVacancyId(vacancyId);
    }

    @Transactional(readOnly = true)
    public List<Application> findAll() {
        return applicationRepository.findAll();
    }

    private void validateRecruiterAccess(Application application, User user) {
        if (user.getRole().name().equals("ADMIN")) return;
        if (!application.getVacancy().getRecruiter().getId().equals(user.getId())) {
            throw new BusinessException("You can only manage applications for your own vacancies");
        }
    }
}