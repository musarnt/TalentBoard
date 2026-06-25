package com.talentboard.dto;

import com.talentboard.enums.InterviewType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InterviewRequest {
    @NotNull(message = "Date is required")
    @FutureOrPresent(message = "Date cannot be in the past")
    private LocalDate interviewDate;

    @NotNull(message = "Time is required")
    private LocalTime interviewTime;

    @NotNull(message = "Interview type is required")
    private InterviewType type;
}