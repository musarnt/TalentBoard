package com.talentboard.controller;

import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Nested
    @DisplayName("GET /login")
    class LoginPage {

        @Test
        @DisplayName("should return login page")
        void showsLoginPage() throws Exception {
            mockMvc.perform(get("/login"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/login"));
        }
    }

    @Nested
    @DisplayName("GET /register")
    class RegisterPage {

        @Test
        @DisplayName("should return register page")
        void showsRegisterPage() throws Exception {
            mockMvc.perform(get("/register"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"));
        }
    }

    @Nested
    @DisplayName("POST /register")
    class Register {

        @Test
        @DisplayName("should register new candidate and redirect to login")
        void happyPath() throws Exception {
            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("firstName", "Test")
                            .param("lastName", "User")
                            .param("email", "test@test.com")
                            .param("password", "Test123!"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));

            User saved = userRepository.findByEmail("test@test.com").orElse(null);
            assertThat(saved).isNotNull();
            assertThat(saved.getRole()).isEqualTo(Role.CANDIDATE);
            assertThat(saved.getActive()).isTrue();
        }

        @Test
        @DisplayName("should reject duplicate email and redirect to register")
        void duplicateEmail() throws Exception {
            User existing = User.builder()
                    .firstName("Existing").lastName("User")
                    .email("dup@test.com").password(passwordEncoder.encode("pass"))
                    .role(Role.CANDIDATE).active(true)
                    .build();
            userRepository.save(existing);

            mockMvc.perform(post("/register")
                            .with(csrf())
                            .param("firstName", "Another")
                            .param("lastName", "User")
                            .param("email", "dup@test.com")
                            .param("password", "Test123!"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("auth/register"));
        }
    }

    @Nested
    @DisplayName("POST /login")
    class Login {

        @Test
        @DisplayName("should authenticate valid candidate and redirect to dashboard")
        void validLogin() throws Exception {
            User user = User.builder()
                    .firstName("Cand").lastName("Idate")
                    .email("cand@test.com")
                    .password(passwordEncoder.encode("Pass123!"))
                    .role(Role.CANDIDATE).active(true)
                    .build();
            userRepository.save(user);

            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("username", "cand@test.com")
                            .param("password", "Pass123!"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/candidate/dashboard"));
        }

        @Test
        @DisplayName("should reject invalid credentials")
        void invalidLogin() throws Exception {
            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("username", "nobody@test.com")
                            .param("password", "wrong"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error"));
        }

        @Test
        @DisplayName("should reject inactive user")
        void inactiveUser() throws Exception {
            User user = User.builder()
                    .firstName("Inactive").lastName("User")
                    .email("inactive@test.com")
                    .password(passwordEncoder.encode("Pass123!"))
                    .role(Role.CANDIDATE).active(false)
                    .build();
            userRepository.save(user);

            mockMvc.perform(post("/login")
                            .with(csrf())
                            .param("username", "inactive@test.com")
                            .param("password", "Pass123!"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login?error"));
        }
    }

    @Nested
    @DisplayName("Security access control")
    class AccessControl {

        @Test
        @DisplayName("should block unauthenticated access to admin dashboard")
        void adminBlocked() throws Exception {
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("should block unauthenticated access to recruiter dashboard")
        void recruiterBlocked() throws Exception {
            mockMvc.perform(get("/recruiter/dashboard"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("should block unauthenticated access to candidate dashboard")
        void candidateBlocked() throws Exception {
            mockMvc.perform(get("/candidate/dashboard"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        @DisplayName("should allow candidate to access candidate dashboard")
        void candidateAccess() throws Exception {
            User user = User.builder()
                    .firstName("Cand").lastName("Idate")
                    .email("access@test.com")
                    .password(passwordEncoder.encode("Pass123!"))
                    .role(Role.CANDIDATE).active(true)
                    .build();
            userRepository.save(user);

            mockMvc.perform(get("/candidate/dashboard")
                            .with(SecurityMockMvcRequestPostProcessors
                                    .user("access@test.com")
                                    .roles("CANDIDATE")))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("should block candidate from accessing admin dashboard")
        void candidateBlockedFromAdmin() throws Exception {
            mockMvc.perform(get("/admin/dashboard")
                            .with(SecurityMockMvcRequestPostProcessors
                                    .user("cand@test.com")
                                    .roles("CANDIDATE")))
                    .andExpect(status().isForbidden());
        }
    }
}