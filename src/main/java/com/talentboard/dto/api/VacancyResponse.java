package com.talentboard.dto.api;

import com.talentboard.entity.Vacancy;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VacancyResponse {
    private Long id;
    private String title;
    private String description;
    private String category;
    private String workModality;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String status;
    private LocalDate publicationDate;
    private LocalDate closingDate;
    private String recruiterName;
    private int applicationCount;

    public static VacancyResponse from(Vacancy v) {
        return VacancyResponse.builder()
                .id(v.getId())
                .title(v.getTitle())
                .description(v.getDescription())
                .category(v.getCategory())
                .workModality(v.getWorkModality().name())
                .salaryMin(v.getSalaryMin())
                .salaryMax(v.getSalaryMax())
                .status(v.getStatus().name())
                .publicationDate(v.getPublicationDate())
                .closingDate(v.getClosingDate())
                .recruiterName(v.getRecruiter().getFullName())
                .applicationCount(v.getApplications() != null ? v.getApplications().size() : 0)
                .build();
    }
}