package com.talentboard.controller.api;

import com.talentboard.dto.VacancyRequest;
import com.talentboard.dto.api.ApiResponse;
import com.talentboard.dto.api.VacancyResponse;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkModality;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IVacancyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vacancies")
@RequiredArgsConstructor
@Tag(name = "Vacancies", description = "Vacancy management endpoints")
public class ApiVacancyController {

    private final IVacancyService vacancyService;

    @GetMapping
    @Operation(summary = "List all open vacancies")
    public ResponseEntity<ApiResponse<List<VacancyResponse>>> listOpen() {
        List<VacancyResponse> vacancies = vacancyService.findOpen().stream()
                .map(VacancyResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(vacancies));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vacancy details")
    public ResponseEntity<ApiResponse<VacancyResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.ok(VacancyResponse.from(vacancyService.findById(id))));
    }

    @GetMapping("/manage")
    @Operation(summary = "List recruiter's own vacancies (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<List<VacancyResponse>>> listOwn(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<VacancyResponse> vacancies = vacancyService
                .findByRecruiter(userDetails.getUser().getId()).stream()
                .map(VacancyResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(vacancies));
    }

    @PostMapping("/manage")
    @Operation(summary = "Create a new vacancy (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<VacancyResponse>> create(
            @Valid @RequestBody VacancyRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Vacancy vacancy = Vacancy.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .workModality(request.getWorkModality())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .build();

        Vacancy created = vacancyService.create(vacancy, userDetails.getUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Vacancy created", VacancyResponse.from(created)));
    }

    @PutMapping("/manage/{id}")
    @Operation(summary = "Update a vacancy (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<VacancyResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody VacancyRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Vacancy updated = Vacancy.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .workModality(request.getWorkModality())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .build();

        Vacancy result = vacancyService.update(id, updated, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok("Vacancy updated", VacancyResponse.from(result)));
    }

    @PatchMapping("/manage/{id}/status")
    @Operation(summary = "Change vacancy status (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<Void>> changeStatus(
            @PathVariable Long id,
            @RequestParam VacancyStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        vacancyService.changeStatus(id, status, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok("Status changed to " + status, null));
    }
}