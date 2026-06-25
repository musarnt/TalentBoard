package com.talentboard.dto.api;

import com.talentboard.entity.Application;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {
    private Long id;
    private String candidateName;
    private String candidateEmail;
    private String vacancyTitle;
    private Long vacancyId;
    private String status;
    private String observations;
    private LocalDate applicationDate;

    public static ApplicationResponse from(Application a) {
        return ApplicationResponse.builder()
                .id(a.getId())
                .candidateName(a.getCandidate().getFullName())
                .candidateEmail(a.getCandidate().getEmail())
                .vacancyTitle(a.getVacancy().getTitle())
                .vacancyId(a.getVacancy().getId())
                .status(a.getStatus().name())
                .observations(a.getObservations())
                .applicationDate(a.getApplicationDate())
                .build();
    }
}