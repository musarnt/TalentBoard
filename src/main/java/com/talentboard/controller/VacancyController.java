package com.talentboard.controller;

import com.talentboard.dto.VacancyRequest;
import com.talentboard.entity.Vacancy;
import com.talentboard.enums.VacancyStatus;
import com.talentboard.enums.WorkModality;
import com.talentboard.security.CustomUserDetails;
import com.talentboard.service.IVacancyService;
import com.talentboard.service.VacancyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recruiter/vacancies")
@RequiredArgsConstructor
public class VacancyController {

    private final IVacancyService vacancyService;

    @GetMapping
    public String list(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("vacancies", vacancyService.findByRecruiter(userDetails.getUser().getId()));
        model.addAttribute("vacancyRequest", new VacancyRequest());
        return "recruiter/vacancies/list";
    }

    @GetMapping("/create")
    public String showCreate(Model model) {
        model.addAttribute("vacancyRequest", new VacancyRequest());
        model.addAttribute("modalities", WorkModality.values());
        return "recruiter/vacancies/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute VacancyRequest vacancyRequest,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal CustomUserDetails userDetails,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("modalities", WorkModality.values());
            return "recruiter/vacancies/form";
        }
        Vacancy vacancy = mapToVacancy(vacancyRequest);
        vacancyService.create(vacancy, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Vacancy created successfully");
        return "redirect:/recruiter/vacancies";
    }

    @GetMapping("/edit/{id}")
    public String showEdit(@PathVariable Long id, Model model) {
        Vacancy v = vacancyService.findById(id);
        VacancyRequest req = new VacancyRequest();
        req.setTitle(v.getTitle());
        req.setDescription(v.getDescription());
        req.setCategory(v.getCategory());
        req.setWorkModality(v.getWorkModality());
        req.setSalaryMin(v.getSalaryMin());
        req.setSalaryMax(v.getSalaryMax());
        model.addAttribute("vacancyRequest", req);
        model.addAttribute("modalities", WorkModality.values());
        model.addAttribute("vacancyId", id);
        return "recruiter/vacancies/form";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute VacancyRequest vacancyRequest,
                         BindingResult bindingResult,
                         @AuthenticationPrincipal CustomUserDetails userDetails,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("modalities", WorkModality.values());
            model.addAttribute("vacancyId", id);
            return "recruiter/vacancies/form";
        }
        vacancyService.update(id, mapToVacancy(vacancyRequest), userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Vacancy updated successfully");
        return "redirect:/recruiter/vacancies";
    }

    private Vacancy mapToVacancy(VacancyRequest req) {
        return Vacancy.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .category(req.getCategory())
                .workModality(req.getWorkModality())
                .salaryMin(req.getSalaryMin())
                .salaryMax(req.getSalaryMax())
                .build();
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id,
                               @RequestParam VacancyStatus status,
                               @AuthenticationPrincipal CustomUserDetails userDetails,
                               RedirectAttributes redirectAttributes) {
        vacancyService.changeStatus(id, status, userDetails.getUser());
        redirectAttributes.addFlashAttribute("success", "Status updated");
        return "redirect:/recruiter/vacancies";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("vacancy", vacancyService.findById(id));
        return "recruiter/vacancies/detail";
    }
}