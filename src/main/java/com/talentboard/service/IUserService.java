package com.talentboard.service;

import com.talentboard.entity.User;
import com.talentboard.enums.Role;

import java.util.List;

public interface IUserService {
    User createRecruiter(User user);
    User updateProfile(Long id, User updated);
    void toggleActive(Long id);
    User findById(Long id);
    List<User> findAll();
    List<User> findByRole(Role role);
}