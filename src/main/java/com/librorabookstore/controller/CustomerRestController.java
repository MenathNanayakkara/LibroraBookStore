package com.librorabookstore.controller;

import com.librorabookstore.model.Customer;
import com.librorabookstore.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"}, allowCredentials = "true")
public class CustomerRestController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<Customer>> getCustomersPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String keyword) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Customer> result;

        keyword = keyword.trim();

        if (!keyword.isEmpty()) {
            result = customerService.searchCustomers(keyword, pageable);
        } else {
            result = customerService.getCustomersPaginated(pageable);
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        Optional<Customer> customerOpt = customerService.getCustomerById(id);
        if (customerOpt.isPresent()) {
            Customer customer = customerOpt.get();
            // Don't return password in API response
            customer.setPassword(null);
            return ResponseEntity.ok(customer);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<Customer> getCustomerByEmail(@PathVariable String email) {
        Customer customer = customerService.getCustomerByEmail(email);
        if (customer != null) {
            // Don't return password in API response
            customer.setPassword(null);
            return ResponseEntity.ok(customer);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> createCustomer(@Valid @RequestBody Customer customer) {
        try {
            Customer created = customerService.saveCustomer(customer);
            // Don't return password in API response
            created.setPassword(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable Long id, @Valid @RequestBody Customer customer) {
        try {
            Customer updated = customerService.updateCustomer(id, customer);
            // Don't return password in API response
            updated.setPassword(null);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> getCustomerCount() {
        long count = customerService.getCustomerCount();
        return ResponseEntity.ok(Map.of("count", count));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getCustomerByUserId(@PathVariable Long userId) {
        try {
            Optional<Customer> customerOpt = customerService.getCustomerByUserId(userId);
            if (customerOpt.isPresent()) {
                Customer customer = customerOpt.get();
                // Don't return password in API response
                customer.setPassword(null);
                return ResponseEntity.ok(customer);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch customer profile"));
        }
    }

    @PutMapping("/user/{userId}")
    public ResponseEntity<?> updateCustomerProfile(@PathVariable Long userId, @RequestBody Map<String, String> profileData) {
        try {
            Optional<Customer> customerOpt = customerService.getCustomerByUserId(userId);
            if (customerOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Customer existingCustomer = customerOpt.get();
            Customer updatedCustomer = new Customer();

            // Update only provided fields with validation
            if (profileData.containsKey("name") && profileData.get("name") != null && !profileData.get("name").trim().isEmpty()) {
                String name = profileData.get("name").trim();
                if (name.length() > 100) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Name must be less than 100 characters"));
                }
                updatedCustomer.setName(name);
            }
            if (profileData.containsKey("email") && profileData.get("email") != null && !profileData.get("email").trim().isEmpty()) {
                String email = profileData.get("email").trim();
                if (email.length() > 100 || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Invalid email format or too long"));
                }
                updatedCustomer.setEmail(email);
            }
            if (profileData.containsKey("phone") && profileData.get("phone") != null && !profileData.get("phone").trim().isEmpty()) {
                String phone = profileData.get("phone").trim();
                if (phone.length() != 10 || !phone.matches("^\\d{10}$")) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Phone number must be exactly 10 digits"));
                }
                updatedCustomer.setPhone(phone);
            }
            if (profileData.containsKey("address") && profileData.get("address") != null && !profileData.get("address").trim().isEmpty()) {
                String address = profileData.get("address").trim();
                if (address.length() > 255) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Address must be less than 255 characters"));
                }
                updatedCustomer.setAddress(address);
            }

            Customer result = customerService.updateCustomer(existingCustomer.getId(), updatedCustomer);
            result.setPassword(null); // Don't return password

            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update customer profile"));
        }
    }
}
