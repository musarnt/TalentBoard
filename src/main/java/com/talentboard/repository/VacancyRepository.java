package com.talentboard.repository;

import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VacancyRepository extends JpaRepository<Vacancy, Long> {

    List<Vacancy> findByStatus(VacancyStatus status);

    List<Vacancy> findByRecruiterId(Long recruiterId);

    List<Vacancy> findByRecruiterIdAndStatus(Long recruiterId, VacancyStatus status);

    List<Vacancy> findByCategoryIgnoreCase(String category);

    long countByStatus(VacancyStatus status);

    long countByRecruiterId(Long recruiterId);
}
