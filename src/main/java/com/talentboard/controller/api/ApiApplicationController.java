package com.talentboard.controller.api;

import com.talentboard.dto.api.ApiResponse;
import com.talentboard.dto.api.ApplicationResponse;
import com.talentboard.enums.ApplicationStatus;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Application management endpoints")
public class ApiApplicationController {

    private final IApplicationService applicationService;

    @PostMapping("/{vacancyId}")
    @Operation(summary = "Apply to a vacancy (CANDIDATE)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> apply(
            @PathVariable Long vacancyId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        var application = applicationService.apply(vacancyId, userDetails.getUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted",
                        ApplicationResponse.from(application)));
    }

    @GetMapping("/my")
    @Operation(summary = "List current user's applications (CANDIDATE)")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> myApplications(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        List<ApplicationResponse> apps = applicationService
                .findByCandidate(userDetails.getUser().getId()).stream()
                .map(ApplicationResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(apps));
    }

    @GetMapping("/vacancy/{vacancyId}")
    @Operation(summary = "List applications for a vacancy (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> byVacancy(
            @PathVariable Long vacancyId) {

        List<ApplicationResponse> apps = applicationService
                .findByVacancy(vacancyId).stream()
                .map(ApplicationResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(apps));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Change application status (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<ApplicationResponse>> changeStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        var updated = applicationService.changeStatus(id, status, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok("Status updated",
                ApplicationResponse.from(updated)));
    }

    @PatchMapping("/{id}/withdraw")
    @Operation(summary = "Withdraw an application (CANDIDATE)")
    public ResponseEntity<ApiResponse<Void>> withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        applicationService.withdraw(id, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok("Application withdrawn", null));
    }
}