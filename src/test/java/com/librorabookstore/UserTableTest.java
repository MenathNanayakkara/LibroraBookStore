package com.librorabookstore;

import com.librorabookstore.model.User;
import com.librorabookstore.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserTableTest {

    @Autowired
    private UserService userService;

    @Test
    void savesCustomerAndAuthenticatesByUsernameAndEmail() {
        User customer = new User("integration_customer", "integration_customer@example.com",
                "password123", User.UserType.customer);

        User saved = userService.saveUser(customer);

        assertNotNull(saved.getId());
        assertNotEquals("password123", saved.getPassword(), "Stored passwords must be encoded");
        assertEquals(saved.getId(), userService.findUserById(saved.getId()).orElseThrow().getId());
        assertEquals(saved.getId(), userService.authenticateUser("integration_customer", "password123")
                .orElseThrow().getId());
        assertEquals(saved.getId(), userService.authenticateUser("integration_customer@example.com", "password123")
                .orElseThrow().getId());
        assertTrue(userService.authenticateUser("integration_customer", "wrong-password").isEmpty());
    }

    @Test
    void inactiveUserCannotAuthenticate() {
        User customer = new User("inactive_customer", "inactive_customer@example.com",
                "password123", User.UserType.customer);
        customer.setIsActive(false);
        userService.saveUser(customer);

        assertTrue(userService.authenticateUser("inactive_customer", "password123").isEmpty());
    }

    @Test
    void savesAdminWithoutChangingItsRole() {
        User admin = new User("integration_admin", "integration_admin@example.com",
                "admin123", User.UserType.admin);
        User saved = userService.saveUser(admin);

        User authenticated = userService.authenticateUser("integration_admin", "admin123").orElseThrow();
        assertEquals(saved.getId(), authenticated.getId());
        assertEquals(User.UserType.admin, authenticated.getUserType());
    }
}
