// com.librorabookstore.service.CustomerService

package com.librorabookstore.service;

import com.librorabookstore.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    Customer saveCustomer(Customer customer);

    Customer updateCustomer(Long id, Customer customerDetails);

    void deleteCustomer(Long id);

    Optional<Customer> getCustomerById(Long id);

    List<Customer> getAllCustomers();

    Page<Customer> getCustomersPaginated(Pageable pageable);

    // ✅ NEW: Paginated search
    Page<Customer> searchCustomers(String keyword, Pageable pageable);

    // Keep old for compatibility (optional)
    List<Customer> searchCustomers(String keyword);

    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    // Additional methods for REST API
    Customer getCustomerByEmail(String email);

    Optional<Customer> getCustomerByUserId(Long userId);

    long getCustomerCount();
}
