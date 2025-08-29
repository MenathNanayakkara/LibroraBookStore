// com.librorabookstore.service.impl.CustomerServiceImpl

package com.librorabookstore.service.impl;

import com.librorabookstore.model.AuditLog;
import com.librorabookstore.model.Customer;
import com.librorabookstore.model.User;
import com.librorabookstore.repository.CustomerRepository;
import com.librorabookstore.service.AuditService;
import com.librorabookstore.service.CustomerService;
import com.librorabookstore.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final AuditService auditService;
    private final UserService userService;

    // ✅ Constructor injection (preferred over @Autowired field)
    public CustomerServiceImpl(CustomerRepository customerRepository, AuditService auditService, UserService userService) {
        this.customerRepository = customerRepository;
        this.auditService = auditService;
        this.userService = userService;
    }

    @Override
    public Customer saveCustomer(Customer customer) {
        User savedUser;

        // Check if customer already has a linked user
        if (customer.getUser() != null) {
            // User already exists, use it
            savedUser = customer.getUser();
        } else {
            // Check if email already exists in User table before creating new user
            if (userService.existsByEmail(customer.getEmail())) {
                throw new RuntimeException("Email address is already registered. Please use a different email address.");
            }

            // Check if email already exists in Customer table
            if (customerRepository.existsByEmail(customer.getEmail())) {
                throw new RuntimeException("Email address is already registered. Please use a different email address.");
            }

            // Create a new user account for the customer
            User user = new User();
            user.setUsername(customer.getEmail()); // Use email as username for customers
            user.setEmail(customer.getEmail());
            user.setPassword(customer.getPassword());
            user.setUserType(User.UserType.customer);
            user.setIsActive(true);

            savedUser = userService.saveUser(user);
            // Link the customer to the user
            customer.setUser(savedUser);
        }

        Customer savedCustomer = customerRepository.save(customer);

        // Log the customer creation action
        auditService.logCustomerAction(AuditLog.ActionType.CREATE, "customer", savedCustomer.getId(),
                                      savedCustomer.getName(),
                                      "Customer created: " + savedCustomer.getName() + " (" + savedCustomer.getEmail() + ") with user account",
                                      savedCustomer.getId(), savedCustomer.getName());

        return savedCustomer;
    }

    @Override
    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        // Store old values for audit log
        Customer oldCustomer = new Customer();
        oldCustomer.setId(customer.getId());
        oldCustomer.setName(customer.getName());
        oldCustomer.setEmail(customer.getEmail());
        oldCustomer.setAddress(customer.getAddress());
        oldCustomer.setPhone(customer.getPhone());

        // Only update non-null fields with uniqueness checks
        if (customerDetails.getName() != null && !customerDetails.getName().trim().isEmpty()) {
            customer.setName(customerDetails.getName());
        }
        if (customerDetails.getEmail() != null && !customerDetails.getEmail().trim().isEmpty()) {
            String newEmail = customerDetails.getEmail().trim();
            // Check if email already exists for a different customer
            if (!newEmail.equals(customer.getEmail()) && customerRepository.existsByEmail(newEmail)) {
                throw new RuntimeException("Email address is already registered. Please use a different email address.");
            }
            customer.setEmail(newEmail);
        }
        if (customerDetails.getPassword() != null && !customerDetails.getPassword().trim().isEmpty()) {
            customer.setPassword(customerDetails.getPassword()); // ⚠️ Should be encoded in controller
        }
        if (customerDetails.getAddress() != null && !customerDetails.getAddress().trim().isEmpty()) {
            customer.setAddress(customerDetails.getAddress());
        }
        if (customerDetails.getPhone() != null && !customerDetails.getPhone().trim().isEmpty()) {
            String newPhone = customerDetails.getPhone().trim();
            // Check if phone already exists for a different customer
            if (!newPhone.equals(customer.getPhone()) && customerRepository.existsByPhone(newPhone)) {
                throw new RuntimeException("Phone number already exists: " + newPhone);
            }
            customer.setPhone(newPhone);
        }

        Customer updatedCustomer = customerRepository.save(customer);

        // Log the customer update action
        try {
            auditService.logCustomerActionWithValues(AuditLog.ActionType.UPDATE, "customer", updatedCustomer.getId(),
                                                    updatedCustomer.getName(), oldCustomer, updatedCustomer,
                                                    "Customer updated: " + updatedCustomer.getName(),
                                                    updatedCustomer.getId(), updatedCustomer.getName());
        } catch (Exception e) {
            // Don't let audit logging failure affect customer update
            System.err.println("Failed to log customer update: " + e.getMessage());
        }

        return updatedCustomer;
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer customerToDelete = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        // Log the customer deletion action before deleting
        auditService.logCustomerAction(AuditLog.ActionType.DELETE, "customer", customerToDelete.getId(),
                                      customerToDelete.getName(),
                                      "Customer deleted: " + customerToDelete.getName() + " (" + customerToDelete.getEmail() + ")",
                                      customerToDelete.getId(), customerToDelete.getName());

        customerRepository.deleteById(id);
    }

    @Override
    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Page<Customer> getCustomersPaginated(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    // ✅ NEW: Paginated search
    @Override
    public Page<Customer> searchCustomers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerRepository.findAll(pageable);
        }
        return customerRepository.searchCustomers(keyword.trim(), pageable);
    }

    // Keep old method (optional)
    @Override
    public List<Customer> searchCustomers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerRepository.findAll();
        }
        return customerRepository.searchCustomers(keyword.trim());
    }

    @Override
    public boolean existsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return customerRepository.existsByPhone(phone);
    }

    // Additional methods for REST API
    @Override
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email).orElse(null);
    }

    @Override
    public Optional<Customer> getCustomerByUserId(Long userId) {
        return customerRepository.findByUserId(userId);
    }

    @Override
    public long getCustomerCount() {
        return customerRepository.count();
    }
}
