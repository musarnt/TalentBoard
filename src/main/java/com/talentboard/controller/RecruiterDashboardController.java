package com.talentboard.controller;

import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IInterviewService;
import com.talentboard.service.IVacancyService;
import com.talentboard.service.InterviewService;
import com.talentboard.service.VacancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/recruiter")
@RequiredArgsConstructor
public class RecruiterDashboardController {

    private final IVacancyService vacancyService;
    private final IInterviewService interviewService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Long recruiterId = userDetails.getUser().getId();
        model.addAttribute("vacancies", vacancyService.findByRecruiter(recruiterId));
        model.addAttribute("interviews", interviewService.findByInterviewer(recruiterId));
        return "recruiter/dashboard";
    }
}