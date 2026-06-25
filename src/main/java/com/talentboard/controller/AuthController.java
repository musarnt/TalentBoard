package com.talentboard.controller;

import com.talentboard.dto.RegisterRequest;
import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.repository.UserRepository;
import com.talentboard.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage(Principal principal) {
        if (principal != null) {
            // Already authenticated — redirect to their dashboard
            CustomUserDetails userDetails = (CustomUserDetails)
                    ((Authentication) principal).getPrincipal();
            return switch (userDetails.getUser().getRole()) {
                case ADMIN -> "redirect:/admin/dashboard";
                case RECRUITER -> "redirect:/recruiter/dashboard";
                case CANDIDATE -> "redirect:/candidate/dashboard";
            };
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest registerRequest,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Email already registered");
            return "auth/register";
        }

        User user = User.builder()
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .phone(registerRequest.getPhone())
                .role(Role.CANDIDATE)
                .active(true)
                .build();
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("success", "Registration successful. Please log in.");
        return "redirect:/login";
    }
}