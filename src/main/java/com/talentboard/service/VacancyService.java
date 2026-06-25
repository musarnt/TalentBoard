package com.talentboard.service;

import com.talentboard.entity.Vacancy;
import com.talentboard.entity.User;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VacancyService implements IVacancyService{

    private final VacancyRepository vacancyRepository;

    public Vacancy create(Vacancy vacancy, User recruiter) {
        vacancy.setRecruiter(recruiter);
        vacancy.setStatus(VacancyStatus.DRAFT);
        return vacancyRepository.save(vacancy);
    }

    public Vacancy update(Long id, Vacancy updated, User currentUser) {
        Vacancy vacancy = findById(id);
        validateOwnership(vacancy, currentUser);

        vacancy.setTitle(updated.getTitle());
        vacancy.setDescription(updated.getDescription());
        vacancy.setCategory(updated.getCategory());
        vacancy.setWorkModality(updated.getWorkModality());
        vacancy.setSalaryMin(updated.getSalaryMin());
        vacancy.setSalaryMax(updated.getSalaryMax());
        vacancy.setClosingDate(updated.getClosingDate());

        return vacancyRepository.save(vacancy);
    }

    public void changeStatus(Long id, VacancyStatus newStatus, User currentUser) {
        Vacancy vacancy = findById(id);
        validateOwnership(vacancy, currentUser);

        if (newStatus == VacancyStatus.OPEN && vacancy.getPublicationDate() == null) {
            vacancy.setPublicationDate(LocalDate.now());
        }

        vacancy.setStatus(newStatus);
        vacancyRepository.save(vacancy);
    }

    @Transactional(readOnly = true)
    public Vacancy findById(Long id) {
        return vacancyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacancy", id));
    }

    @Transactional(readOnly = true)
    public List<Vacancy> findAll() {
        return vacancyRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Vacancy> findByRecruiter(Long recruiterId) {
        return vacancyRepository.findByRecruiterId(recruiterId);
    }

    @Transactional(readOnly = true)
    public List<Vacancy> findOpen() {
        return vacancyRepository.findByStatus(VacancyStatus.OPEN);
    }

    public void delete(Long id) {
        Vacancy vacancy = findById(id);
        vacancyRepository.delete(vacancy);
    }

    private void validateOwnership(Vacancy vacancy, User user) {
        if (user.getRole().name().equals("ADMIN")) return;
        if (!vacancy.getRecruiter().getId().equals(user.getId())) {
            throw new BusinessException("You can only manage your own vacancies");
        }
    }
}