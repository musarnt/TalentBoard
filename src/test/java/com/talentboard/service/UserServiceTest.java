package com.talentboard.service;

import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User recruiter;
    private User candidate;

    @BeforeEach
    void setUp() {
        recruiter = User.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john@test.com")
                .password("raw123")
                .role(Role.RECRUITER)
                .active(true)
                .build();

        candidate = User.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane@test.com")
                .password("raw456")
                .role(Role.CANDIDATE)
                .active(true)
                .build();
    }

    @Nested
    @DisplayName("createRecruiter")
    class CreateRecruiter {

        @Test
        @DisplayName("should create recruiter with encoded password and RECRUITER role")
        void happyPath() {
            when(userRepository.existsByEmail(recruiter.getEmail())).thenReturn(false);
            when(passwordEncoder.encode("raw123")).thenReturn("encoded123");
            when(userRepository.save(any(User.class))).thenReturn(recruiter);

            User result = userService.createRecruiter(recruiter);

            assertThat(result).isNotNull();
            verify(passwordEncoder).encode("raw123");
            verify(userRepository).save(recruiter);
            assertThat(recruiter.getRole()).isEqualTo(Role.RECRUITER);
            assertThat(recruiter.getActive()).isTrue();
        }

        @Test
        @DisplayName("should throw BusinessException when email already exists")
        void duplicateEmail() {
            when(userRepository.existsByEmail(recruiter.getEmail())).thenReturn(true);

            assertThatThrownBy(() -> userService.createRecruiter(recruiter))
                    .isInstanceOf(BusinessException.class)
                    .hasMessage("Email already registered");

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("updateProfile")
    class UpdateProfile {

        @Test
        @DisplayName("should update first name, last name and phone")
        void happyPath() {
            User updated = User.builder()
                    .firstName("Updated")
                    .lastName("Name")
                    .phone("3001234567")
                    .build();

            when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter));
            when(userRepository.save(any(User.class))).thenReturn(recruiter);

            userService.updateProfile(1L, updated);

            assertThat(recruiter.getFirstName()).isEqualTo("Updated");
            assertThat(recruiter.getLastName()).isEqualTo("Name");
            assertThat(recruiter.getPhone()).isEqualTo("3001234567");
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException for invalid id")
        void notFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.updateProfile(99L, new User()))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("toggleActive")
    class ToggleActive {

        @Test
        @DisplayName("should deactivate an active user")
        void deactivate() {
            recruiter.setActive(true);
            when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter));
            when(userRepository.save(any())).thenReturn(recruiter);

            userService.toggleActive(1L);

            assertThat(recruiter.getActive()).isFalse();
        }

        @Test
        @DisplayName("should activate an inactive user")
        void activate() {
            recruiter.setActive(false);
            when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter));
            when(userRepository.save(any())).thenReturn(recruiter);

            userService.toggleActive(1L);

            assertThat(recruiter.getActive()).isTrue();
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("should return user when found")
        void found() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(recruiter));

            User result = userService.findById(1L);

            assertThat(result).isEqualTo(recruiter);
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when not found")
        void notFound() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("findAll and findByRole")
    class FindQueries {

        @Test
        @DisplayName("findAll should return all users")
        void findAll() {
            when(userRepository.findAll()).thenReturn(List.of(recruiter, candidate));

            List<User> result = userService.findAll();

            assertThat(result).hasSize(2);
        }

        @Test
        @DisplayName("findByRole should filter by role")
        void findByRole() {
            when(userRepository.findByRole(Role.CANDIDATE)).thenReturn(List.of(candidate));

            List<User> result = userService.findByRole(Role.CANDIDATE);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRole()).isEqualTo(Role.CANDIDATE);
        }
    }
}