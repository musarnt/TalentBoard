package com.talentboard.service;

import com.talentboard.entity.User;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;

import java.util.List;

public interface IVacancyService {
    Vacancy create(Vacancy vacancy, User recruiter);
    Vacancy update(Long id, Vacancy updated, User currentUser);
    void changeStatus(Long id, VacancyStatus newStatus, User currentUser);
    Vacancy findById(Long id);
    List<Vacancy> findAll();
    List<Vacancy> findByRecruiter(Long recruiterId);
    List<Vacancy> findOpen();
    void delete(Long id);
}