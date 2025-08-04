package com.librorabookstore.service;

import com.librorabookstore.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    /**
     * Save a new user
     */
    User saveUser(User user);

    /**
     * Update an existing user
     */
    User updateUser(Long id, User user);

    /**
     * Find user by ID
     */
    Optional<User> findUserById(Long id);

    /**
     * Find user by username
     */
    Optional<User> findUserByUsername(String username);

    /**
     * Find user by email
     */
    Optional<User> findUserByEmail(String email);

    /**
     * Find user by username or email
     */
    Optional<User> findUserByUsernameOrEmail(String identifier);

    /**
     * Get all users
     */
    List<User> getAllUsers();

    /**
     * Get users by type
     */
    List<User> getUsersByType(User.UserType userType);

    /**
     * Get active users
     */
    List<User> getActiveUsers();

    /**
     * Delete user by ID
     */
    void deleteUser(Long id);

    /**
     * Check if username exists
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     */
    boolean existsByEmail(String email);

    /**
     * Authenticate user (check username/email and password)
     */
    Optional<User> authenticateUser(String identifier, String password);

    /**
     * Update last login time
     */
    void updateLastLogin(Long userId);

    /**
     * Activate/Deactivate user
     */
    User toggleUserStatus(Long userId);

    /**
     * Count users by type
     */
    long countUsersByType(User.UserType userType);

    /**
     * Get total user count
     */
    long getTotalUserCount();

    /**
     * Get active user count
     */
    long getActiveUserCount();

    /**
     * Find the first admin user (for audit logging purposes)
     */
    User findFirstAdminUser();
}
