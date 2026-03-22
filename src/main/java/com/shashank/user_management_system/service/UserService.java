package com.shashank.user_management_system.service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shashank.user_management_system.entity.Role;
import com.shashank.user_management_system.entity.User;
import com.shashank.user_management_system.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Get logged-in user email
    private String getLoggedInUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    // Get logged-in user entity
    private User getLoggedInUser() {
        return repository.findByEmail(getLoggedInUserEmail())
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));
    }

    // ADMIN ONLY - Create user
    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return repository.save(user);
    }

    // ADMIN ONLY - Delete user
    public void deleteUser(Long id) {
        repository.deleteById(id);
    }

    // ALL ROLES - View all users
    public List<User> getAllUsers() {
        return repository.findAll();
    }

    // CORE RBAC LOGIC
    public User updateUser(Long id, User updatedUser) {

        User existingUser = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User loggedInUser = getLoggedInUser();

        // CASE 1: ADMIN → full access
        if (loggedInUser.getRole() == Role.ADMIN) {

            existingUser.setName(updatedUser.getName());
            existingUser.setAddress(updatedUser.getAddress());
            existingUser.setRole(updatedUser.getRole());

            return repository.save(existingUser);
        }

        // CASE 2: MANAGER → cannot update password
        if (loggedInUser.getRole() == Role.MANAGER) {

            existingUser.setName(updatedUser.getName());
            existingUser.setAddress(updatedUser.getAddress());

            // ignore password change
            return repository.save(existingUser);
        }

        // CASE 3: USER → only update self
        if (loggedInUser.getRole() == Role.USER) {

            if (!existingUser.getEmail().equals(loggedInUser.getEmail())) {
                throw new RuntimeException("You can only update your own profile");
            }

            existingUser.setName(updatedUser.getName());
            existingUser.setAddress(updatedUser.getAddress());

            return repository.save(existingUser);
        }

        throw new RuntimeException("Unauthorized");
    }
}
