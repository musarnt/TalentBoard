package com.talentboard.dto;

import com.talentboard.enums.WorkModality;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class VacancyRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Description is required")
    private String description;

    @NotBlank(message = "Category is required")
    @Size(max = 100)
    private String category;

    @NotNull(message = "Work modality is required")
    private WorkModality workModality;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salaryMax;
}