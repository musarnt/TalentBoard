package com.talentboard.dto.api;

import com.talentboard.entity.Interview;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResponse {
    private Long id;
    private Long applicationId;
    private String candidateName;
    private String vacancyTitle;
    private String interviewerName;
    private LocalDate interviewDate;
    private LocalTime interviewTime;
    private String type;
    private String result;
    private String observations;

    public static InterviewResponse from(Interview i) {
        return InterviewResponse.builder()
                .id(i.getId())
                .applicationId(i.getApplication().getId())
                .candidateName(i.getApplication().getCandidate().getFullName())
                .vacancyTitle(i.getApplication().getVacancy().getTitle())
                .interviewerName(i.getInterviewer().getFullName())
                .interviewDate(i.getInterviewDate())
                .interviewTime(i.getInterviewTime())
                .type(i.getType().name())
                .result(i.getResult().name())
                .observations(i.getObservations())
                .build();
    }
}