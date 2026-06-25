package com.talentboard.controller.api;

import com.talentboard.dto.InterviewRequest;
import com.talentboard.dto.api.ApiResponse;
import com.talentboard.dto.api.InterviewResponse;
import com.talentboard.entity.Interview;
import com.talentboard.enums.InterviewResult;
import com.talentboard.enums.InterviewType;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IInterviewService;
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
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "Interview management endpoints")
public class ApiInterviewController {

    private final IInterviewService interviewService;

    @PostMapping("/{applicationId}")
    @Operation(summary = "Schedule an interview (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<InterviewResponse>> schedule(
            @PathVariable Long applicationId,
            @Valid @RequestBody InterviewRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Interview interview = Interview.builder()
                .interviewDate(request.getInterviewDate())
                .interviewTime(request.getInterviewTime())
                .type(request.getType())
                .build();

        Interview created = interviewService.schedule(interview, applicationId, userDetails.getUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview scheduled",
                        InterviewResponse.from(created)));
    }

    @GetMapping("/application/{applicationId}")
    @Operation(summary = "List interviews for an application")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> byApplication(
            @PathVariable Long applicationId) {

        List<InterviewResponse> interviews = interviewService
                .findByApplication(applicationId).stream()
                .map(InterviewResponse::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.ok(interviews));
    }

    @GetMapping("/my")
    @Operation(summary = "List current user's interviews (as interviewer or candidate)")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> myInterviews(
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        String role = userDetails.getUser().getRole().name();
        Long userId = userDetails.getUser().getId();

        List<InterviewResponse> interviews;
        if ("CANDIDATE".equals(role)) {
            interviews = interviewService.findByCandidate(userId).stream()
                    .map(InterviewResponse::from).toList();
        } else {
            interviews = interviewService.findByInterviewer(userId).stream()
                    .map(InterviewResponse::from).toList();
        }
        return ResponseEntity.ok(ApiResponse.ok(interviews));
    }

    @PatchMapping("/{id}/result")
    @Operation(summary = "Record interview result (RECRUITER/ADMIN)")
    public ResponseEntity<ApiResponse<InterviewResponse>> recordResult(
            @PathVariable Long id,
            @RequestParam InterviewResult result,
            @RequestParam(required = false) String observations,
            @AuthenticationPrincipal CustomUserDetails userDetails) {

        Interview updated = interviewService.recordResult(id, result, observations, userDetails.getUser());
        return ResponseEntity.ok(ApiResponse.ok("Result recorded",
                InterviewResponse.from(updated)));
    }
}