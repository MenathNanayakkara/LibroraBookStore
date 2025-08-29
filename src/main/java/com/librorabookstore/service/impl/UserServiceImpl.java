package com.librorabookstore.service.impl;

import com.librorabookstore.model.AuditLog;
import com.librorabookstore.model.User;
import com.librorabookstore.repository.UserRepository;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuditService auditService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Override
    public User saveUser(User user) {
        // Validate password is not null for new users
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("Password is required for new users");
        }

        // Encode password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);

        // Log the user creation action
        auditService.logUserAction(AuditLog.ActionType.CREATE, "user", savedUser.getId(),
                                 savedUser.getUsername(),
                                 "User created: " + savedUser.getUsername() + " (" + savedUser.getEmail() + "), Type: " + savedUser.getUserType(),
                                 savedUser.getId(), savedUser.getUsername());

        return savedUser;
    }

    @Override
    public User updateUser(Long id, User user) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Check for duplicate username (if changed)
        if (!existingUser.getUsername().equals(user.getUsername()) &&
            userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username is already taken. Please choose a different username.");
        }

        // Check for duplicate email (if changed)
        if (!existingUser.getEmail().equals(user.getEmail()) &&
            userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email address is already registered. Please use a different email address.");
        }

        // Keep original password if new password is null or empty
        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        // Update fields only if they are not null
        if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
            existingUser.setUsername(user.getUsername());
        }
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getUserType() != null) {
            existingUser.setUserType(user.getUserType());
        }
        if (user.getIsActive() != null) {
            existingUser.setIsActive(user.getIsActive());
        }

        User updatedUser = userRepository.save(existingUser);

        // Log the user update action
        auditService.logUserAction(AuditLog.ActionType.UPDATE, "user", updatedUser.getId(),
                                 updatedUser.getUsername(),
                                 "User updated: " + updatedUser.getUsername() + " (" + updatedUser.getEmail() + ")",
                                 updatedUser.getId(), updatedUser.getUsername());

        return updatedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findUserByUsernameOrEmail(String identifier) {
        return userRepository.findByUsernameOrEmail(identifier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByType(User.UserType userType) {
        return userRepository.findActiveUsersByType(userType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getActiveUsers() {
        return userRepository.findAll().stream()
                .filter(User::getIsActive)
                .toList();
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Log the user deletion action
        auditService.logUserAction(AuditLog.ActionType.DELETE, "user", user.getId(),
                                 user.getUsername(),
                                 "User deleted: " + user.getUsername() + " (" + user.getEmail() + ")",
                                 user.getId(), user.getUsername());

        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> authenticateUser(String identifier, String password) {
        Optional<User> userOpt = userRepository.findByUsernameOrEmail(identifier);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getIsActive() && passwordEncoder.matches(password, user.getPassword())) {
                return Optional.of(user);
            }
        }

        return Optional.empty();
    }

    @Override
    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public User toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        user.setIsActive(!user.getIsActive());
        User updatedUser = userRepository.save(user);

        // Log the status change action
        String action = updatedUser.getIsActive() ? "activated" : "deactivated";
        auditService.logUserAction(AuditLog.ActionType.UPDATE, "user", updatedUser.getId(),
                                 updatedUser.getUsername(),
                                 "User " + action + ": " + updatedUser.getUsername(),
                                 updatedUser.getId(), updatedUser.getUsername());

        return updatedUser;
    }

    @Override
    @Transactional(readOnly = true)
    public long countUsersByType(User.UserType userType) {
        return userRepository.countByUserType(userType);
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalUserCount() {
        return userRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveUserCount() {
        return userRepository.countByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public User findFirstAdminUser() {
        // Try to find any admin-type user (admin, super_admin, manager, etc.)
        List<User.UserType> adminTypes = List.of(
            User.UserType.admin,
            User.UserType.super_admin,
            User.UserType.manager,
            User.UserType.inventory_staff,
            User.UserType.sales_staff,
            User.UserType.support_staff,
            User.UserType.marketing_staff
        );

        for (User.UserType adminType : adminTypes) {
            List<User> adminUsers = userRepository.findActiveUsersByType(adminType);
            if (!adminUsers.isEmpty()) {
                return adminUsers.get(0); // Return the first admin user found
            }
        }

        return null; // No admin user found
    }
}
