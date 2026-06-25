package com.talentboard.controller;

import com.talentboard.enums.ApplicationStatus;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.ApplicationService;
import com.talentboard.service.IApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recruiter/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final IApplicationService applicationService;

    @GetMapping("/vacancy/{vacancyId}")
    public String listByVacancy(@PathVariable Long vacancyId, Model model) {
        model.addAttribute("applications", applicationService.findByVacancy(vacancyId));
        model.addAttribute("vacancyId", vacancyId);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "recruiter/applications/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("application", applicationService.findById(id));
        model.addAttribute("statuses", ApplicationStatus.values());
        return "recruiter/applications/detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam ApplicationStatus status,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        applicationService.changeStatus(id, status, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Status updated");
        return "redirect:/recruiter/applications/" + id;
    }

    @PostMapping("/{id}/observation")
    public String addObservation(@PathVariable Long id,
                                 @RequestParam String observation,
                                 @AuthenticationPrincipal CustomUserDetails userDetails,
                                 RedirectAttributes redirectAttributes) {
        applicationService.addObservation(id, observation, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Observation added");
        return "redirect:/recruiter/applications/" + id;
    }
}