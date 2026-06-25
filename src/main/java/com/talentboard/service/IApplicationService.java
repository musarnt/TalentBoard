package com.talentboard.service;

import com.talentboard.entity.Application;
import com.talentboard.entity.User;
import com.talentboard.enums.ApplicationStatus;

import java.util.List;

public interface IApplicationService {
    Application apply(Long vacancyId, User candidate);
    Application changeStatus(Long id, ApplicationStatus newStatus, User currentUser);
    Application addObservation(Long id, String observation, User currentUser);
    Application withdraw(Long id, User candidate);
    Application findById(Long id);
    List<Application> findByCandidate(Long candidateId);
    List<Application> findByVacancy(Long vacancyId);
    List<Application> findAll();
}