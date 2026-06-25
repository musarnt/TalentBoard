package com.talentboard.service;

import com.talentboard.entity.Interview;
import com.talentboard.entity.User;
import com.talentboard.enums.InterviewResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface IInterviewService {
    Interview schedule(Interview interview, Long applicationId, User interviewer);
    Interview recordResult(Long id, InterviewResult result, String observations, User currentUser);
    Interview reschedule(Long id, LocalDate newDate, LocalTime newTime);
    Interview findById(Long id);

    List<Interview> findByApplication(Long applicationId);
    List<Interview> findByInterviewer(Long interviewerId);
    List<Interview> findByCandidate(Long candidateId);
    List<Interview> findAll();
}