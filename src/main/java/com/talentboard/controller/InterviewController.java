package com.talentboard.controller;

import com.talentboard.dto.InterviewRequest;
import com.talentboard.entity.Interview;
import com.talentboard.enums.InterviewResult;
import com.talentboard.enums.InterviewType;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IInterviewService;
import com.talentboard.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/recruiter/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final IInterviewService interviewService;

    @GetMapping
    public String listAll(Model model) {
        model.addAttribute("interviews", interviewService.findAll());
        return "recruiter/interviews/list";
    }

    @GetMapping("/application/{applicationId}")
    public String listByApplication(@PathVariable Long applicationId, Model model) {
        model.addAttribute("interviews", interviewService.findByApplication(applicationId));
        model.addAttribute("applicationId", applicationId);
        return "recruiter/interviews/list";
    }

    @GetMapping("/schedule/{applicationId}")
    public String showSchedule(@PathVariable Long applicationId, Model model) {
        model.addAttribute("interviewRequest", new InterviewRequest());
        model.addAttribute("applicationId", applicationId);
        model.addAttribute("types", InterviewType.values());
        return "recruiter/interviews/form";
    }

    @PostMapping("/schedule/{applicationId}")
    public String schedule(@PathVariable Long applicationId,
                           @Valid @ModelAttribute InterviewRequest interviewRequest,
                           BindingResult bindingResult,
                           @AuthenticationPrincipal CustomUserDetails userDetails,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("applicationId", applicationId);
            model.addAttribute("types", InterviewType.values());
            return "recruiter/interviews/form";
        }
        Interview interview = Interview.builder()
                .interviewDate(interviewRequest.getInterviewDate())
                .interviewTime(interviewRequest.getInterviewTime())
                .type(interviewRequest.getType())
                .build();
        interviewService.schedule(interview, applicationId, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Interview scheduled");
        return "redirect:/recruiter/interviews/application/" + applicationId;
    }

    @PostMapping("/{id}/result")
    public String recordResult(@PathVariable Long id,
                               @RequestParam InterviewResult result,
                               @RequestParam(required = false) String observations,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        interviewService.recordResult(id, result, observations, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Result recorded");
        return "redirect:/recruiter/interviews/application/" +
                interviewService.findById(id).getApplication().getId();
    }

    @PostMapping("/{id}/reschedule")
    public String reschedule(@PathVariable Long id,
                             @RequestParam LocalDate newDate,
                             @RequestParam LocalTime newTime,
                             RedirectAttributes redirectAttributes) {
        interviewService.reschedule(id, newDate, newTime);
        redirectAttributes.addFlashAttribute("success", "Interview rescheduled");
        return "redirect:/recruiter/interviews/application/" +
                interviewService.findById(id).getApplication().getId();
    }
}