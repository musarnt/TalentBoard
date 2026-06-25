package com.talentboard.service;

import com.talentboard.entity.User;
import com.talentboard.enums.Role;
import com.talentboard.exception.BusinessException;
import com.talentboard.exception.ResourceNotFoundException;
import com.talentboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements IUserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User createRecruiter(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BusinessException("Email already registered");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.RECRUITER);
        user.setActive(true);
        return userRepository.save(user);
    }

    public User updateProfile(Long id, User updated) {
        User user = findById(id);
        user.setFirstName(updated.getFirstName());
        user.setLastName(updated.getLastName());
        user.setPhone(updated.getPhone());
        return userRepository.save(user);
    }

    public void toggleActive(Long id) {
        User user = findById(id);
        user.setActive(!user.getActive());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<User> findByRole(Role role) {
        return userRepository.findByRole(role);
    }
}