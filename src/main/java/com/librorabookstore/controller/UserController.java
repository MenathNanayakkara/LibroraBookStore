package com.librorabookstore.controller;

import com.librorabookstore.config.JwtUtil;
import com.librorabookstore.model.User;
import com.librorabookstore.model.Customer;
import com.librorabookstore.service.UserService;
import com.librorabookstore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://127.0.0.1:5173", "http://127.0.0.1:5174"}, allowCredentials = "true")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        // Remove passwords from response
        users.forEach(user -> user.setPassword(null));
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userService.findUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(null); // Don't return password
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createUser(@Valid @RequestBody User user) {
        try {
            // Check if username already exists
            if (userService.existsByUsername(user.getUsername())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username is already taken. Please choose a different username."));
            }

            // Check if email already exists
            if (userService.existsByEmail(user.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email address is already registered. Please use a different email address."));
            }

            User created = userService.saveUser(user);
            created.setPassword(null); // Don't return password
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody User userDetails) {
        try {
            // Validate that the user exists
            if (!userService.findUserById(id).isPresent()) {
                return ResponseEntity.notFound().build();
            }

            User updated = userService.updateUser(id, userDetails);
            updated.setPassword(null); // Don't return password
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An unexpected error occurred while updating user"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/type/{userType}")
    public ResponseEntity<List<User>> getUsersByType(@PathVariable String userType) {
        try {
            User.UserType type = User.UserType.valueOf(userType.toUpperCase());
            List<User> users = userService.getUsersByType(type);
            users.forEach(user -> user.setPassword(null)); // Don't return passwords
            return ResponseEntity.ok(users);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/active")
    public ResponseEntity<List<User>> getActiveUsers() {
        List<User> users = userService.getActiveUsers();
        users.forEach(user -> user.setPassword(null)); // Don't return passwords
        return ResponseEntity.ok(users);
    }

    @PostMapping("/{id}/toggle-status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id) {
        try {
            User updated = userService.toggleUserStatus(id);
            updated.setPassword(null); // Don't return password
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> credentials) {
        try {
            String identifier = credentials.get("identifier");
            String password = credentials.get("password");

            if (identifier == null || password == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username/email and password are required"));
            }

            Optional<User> userOpt = userService.authenticateUser(identifier, password);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                userService.updateLastLogin(user.getId());

                // Generate JWT token
                String token = jwtUtil.generateToken(user.getUsername(), user.getUserType().name(), user.getId());

                // Return user data with token
                Map<String, Object> response = Map.of(
                    "user", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "email", user.getEmail(),
                        "userType", user.getUserType().name(),
                        "isActive", user.getIsActive(),
                        "lastLogin", user.getLastLogin(),
                        "createdAt", user.getCreatedAt(),
                        "updatedAt", user.getUpdatedAt()
                    ),
                    "token", token,
                    "message", "Authentication successful"
                );

                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid credentials"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> userData) {
        try {
            String username = userData.get("username");
            String email = userData.get("email");
            String password = userData.get("password");
            String userType = userData.get("userType");
            String fullName = userData.get("fullName");
            String phoneNumber = userData.get("phoneNumber");
            String address = userData.get("address");

            // Default to customer if userType is not provided
            if (userType == null || userType.trim().isEmpty()) {
                userType = "customer";
            }

            if (username == null || email == null || password == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username, email, and password are required"));
            }

            // For customers, validate required fields
            if (userType.equalsIgnoreCase("customer")) {
                if (fullName == null || fullName.trim().isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Full name is required for customer registration"));
                }
                if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Phone number is required for customer registration"));
                }
                if (address == null || address.trim().isEmpty()) {
                    return ResponseEntity.badRequest()
                            .body(Map.of("error", "Address is required for customer registration"));
                }
            }

            // Check if username already exists
            if (userService.findUserByUsername(username).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username is already taken. Please choose a different username."));
            }

            // Check if email already exists
            if (userService.findUserByEmail(email).isPresent()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email address is already registered. Please use a different email address."));
            }

            // Create new user
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(password);
            newUser.setUserType(User.UserType.valueOf(userType.toLowerCase()));
            newUser.setIsActive(true);

            User savedUser = userService.saveUser(newUser);

            // If user type is customer, also create a customer record
            if (savedUser.getUserType() == User.UserType.customer) {
                try {
                    Customer customer = new Customer();
                    customer.setName(fullName != null ? fullName : username); // Use provided fullName or username
                    customer.setEmail(email);
                    customer.setPassword(password); // Will be encoded by CustomerService
                    customer.setAddress(address != null ? address : "Address not provided");
                    customer.setPhone(phoneNumber != null ? phoneNumber : "+1234567890");
                    customer.setUser(savedUser); // Link to the user

                    customerService.saveCustomer(customer);
                } catch (Exception e) {
                    // If customer creation fails, clean up the user record
                    userService.deleteUser(savedUser.getId());
                    throw new RuntimeException("Failed to create customer profile: " + e.getMessage());
                }
            }

            // Generate JWT token
            String token = jwtUtil.generateToken(savedUser.getUsername(), savedUser.getUserType().name(), savedUser.getId());

            // Return user data with token
            Map<String, Object> response = Map.of(
                "user", Map.of(
                    "id", savedUser.getId(),
                    "username", savedUser.getUsername(),
                    "email", savedUser.getEmail(),
                    "userType", savedUser.getUserType().name(),
                    "isActive", savedUser.getIsActive(),
                    "createdAt", savedUser.getCreatedAt()
                ),
                "token", token,
                "message", "Registration successful"
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestBody Map<String, String> request) {
        try {
            String token = request.get("token");
            if (token == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Token is required"));
            }

            jwtUtil.getUsernameFromToken(token);
            jwtUtil.getUserTypeFromToken(token);
            Long userId = jwtUtil.getUserIdFromToken(token);

            if (jwtUtil.isTokenExpired(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Token has expired"));
            }

            // Get user details
            Optional<User> userOpt = userService.findUserById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "User not found"));
            }

            User user = userOpt.get();
            Map<String, Object> response = Map.of(
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail(),
                    "userType", user.getUserType().name(),
                    "isActive", user.getIsActive(),
                    "lastLogin", user.getLastLogin()
                ),
                "valid", true
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid token"));
        }
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getUserCount() {
        long totalCount = userService.getTotalUserCount();
        long activeCount = userService.getActiveUserCount();
        return ResponseEntity.ok(Map.of(
                "total", totalCount,
                "active", activeCount
        ));
    }

    @GetMapping("/count/type/{userType}")
    public ResponseEntity<Map<String, Long>> getUserCountByType(@PathVariable String userType) {
        try {
            User.UserType type = User.UserType.valueOf(userType.toUpperCase());
            long count = userService.countUsersByType(type);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long userId) {
        try {
            Optional<User> userOpt = userService.findUserById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User user = userOpt.get();
            user.setPassword(null); // Don't return password

            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user profile"));
        }
    }

    @PutMapping("/profile/{userId}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long userId, @Valid @RequestBody Map<String, String> profileData) {
        try {
            Optional<User> userOpt = userService.findUserById(userId);
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            User updatedUser = new User();

            // Update only provided fields
            if (profileData.containsKey("username") && profileData.get("username") != null && !profileData.get("username").trim().isEmpty()) {
                updatedUser.setUsername(profileData.get("username"));
            }
            if (profileData.containsKey("email") && profileData.get("email") != null && !profileData.get("email").trim().isEmpty()) {
                updatedUser.setEmail(profileData.get("email"));
            }

            User result = userService.updateUser(userId, updatedUser);
            result.setPassword(null); // Don't return password

            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update user profile"));
        }
    }
}
