package com.talentboard.repository;

import com.talentboard.entity.Interview;
import com.talentboard.enums.InterviewResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    List<Interview> findByApplicationId(Long applicationId);

    List<Interview> findByInterviewerId(Long interviewerId);

    List<Interview> findByInterviewDate(LocalDate date);

    List<Interview> findByResult(InterviewResult result);

    @Query("SELECT i FROM Interview i WHERE i.application.candidate.id = :candidateId")
    List<Interview> findByCandidateId(@Param("candidateId") Long candidateId);

    @Query("SELECT i FROM Interview i WHERE i.application.vacancy.recruiter.id = :recruiterId")
    List<Interview> findByRecruiterId(@Param("recruiterId") Long recruiterId);

    @Query("SELECT i FROM Interview i WHERE i.interviewDate >= :startDate AND i.interviewDate <= :endDate")
    List<Interview> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
