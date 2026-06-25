package com.talentboard.controller;

import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/candidate")
@RequiredArgsConstructor
public class CandidateController {

    private final IVacancyService vacancyService;
    private final IApplicationService applicationService;
    private final IInterviewService interviewService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long candidateId = userDetails.getUser().getId();
        model.addAttribute("applications", applicationService.findByCandidate(candidateId));
        model.addAttribute("interviews", interviewService.findByCandidate(candidateId));
        return "candidate/dashboard";
    }

    @GetMapping("/vacancies")
    public String openVacancies(Model model) {
        model.addAttribute("vacancies", vacancyService.findOpen());
        return "candidate/vacancies";
    }

    @GetMapping("/vacancies/{id}")
    public String vacancyDetail(@PathVariable Long id, Model model) {
        model.addAttribute("vacancy", vacancyService.findById(id));
        return "candidate/vacancy-detail";
    }

    @PostMapping("/apply/{vacancyId}")
    public String apply(@PathVariable Long vacancyId,
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        RedirectAttributes redirectAttributes) {
        try {
            applicationService.apply(vacancyId, userDetails.getUser());
            redirectAttributes.addFlashAttribute("success", "Application submitted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/candidate/vacancies";
    }

    @PostMapping("/applications/{id}/withdraw")
    public String withdraw(@PathVariable Long id,
                           @AuthenticationPrincipal CustomUserDetails userDetails,
                           RedirectAttributes redirectAttributes) {
        try {
            applicationService.withdraw(id, userDetails.getUser());
            redirectAttributes.addFlashAttribute("success", "Application withdrawn");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/candidate/dashboard";
    }
}