package com.talentboard.controller;

import com.talentboard.dto.RegisterRequest;
import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.repository.ApplicationRepository;
import com.talentboard.repository.VacancyRepository;
import com.talentboard.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final IUserService userService;
    private final IVacancyService vacancyService;
    private final IApplicationService applicationService;
    private final VacancyRepository vacancyRepository;
    private final ApplicationRepository applicationRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("totalVacancies", vacancyRepository.count());
        model.addAttribute("totalApplications", applicationRepository.count());
        model.addAttribute("openVacancies", vacancyService.findOpen().size());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/users/create-recruiter")
    public String showCreateRecruiter(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "admin/users/recruiter-form";
    }

    @PostMapping("/users/create-recruiter")
    public String createRecruiter(@Valid @ModelAttribute RegisterRequest registerRequest,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/users/recruiter-form";
        }
        User user = User.builder()
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .email(registerRequest.getEmail())
                .password(registerRequest.getPassword())
                .phone(registerRequest.getPhone())
                .build();
        try {
            userService.createRecruiter(user);
            redirectAttributes.addFlashAttribute("success", "Recruiter created successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.toggleActive(id);
        redirectAttributes.addFlashAttribute("success", "User status updated");
        return "redirect:/admin/users";
    }

    @GetMapping("/vacancies")
    public String listVacancies(Model model) {
        model.addAttribute("vacancies", vacancyService.findAll());
        return "admin/vacancies/list";
    }

    @GetMapping("/applications")
    public String listApplications(Model model) {
        model.addAttribute("applications", applicationService.findAll());
        return "admin/applications/list";
    }

    @PostMapping("/vacancies/{id}/delete")
    public String deleteVacancy(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        vacancyService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Vacancy deleted");
        return "redirect:/admin/vacancies";
    }
}