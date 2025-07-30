// com.librorabookstore.repository.CustomerRepository

package com.librorabookstore.repository;

import com.librorabookstore.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);  // ✅ Use 'boolean' (primitive)

    boolean existsByPhone(String phone);  // ✅ Use 'boolean'

    // ❌ Old: non-paginated
    @Query("SELECT c FROM Customer c WHERE " +
            "c.name LIKE %:keyword% OR " +
            "c.email LIKE %:keyword% OR " +
            "c.phone LIKE %:keyword%")
    List<Customer> searchCustomers(@Param("keyword") String keyword);

    // ✅ NEW: Paginated version — same query, adds Pageable
    @Query("SELECT c FROM Customer c WHERE " +
            "c.name LIKE %:keyword% OR " +
            "c.email LIKE %:keyword% OR " +
            "c.phone LIKE %:keyword%")
    Page<Customer> searchCustomers(@Param("keyword") String keyword, Pageable pageable);

    // Find customer by user ID
    Optional<Customer> findByUserId(Long userId);
}
