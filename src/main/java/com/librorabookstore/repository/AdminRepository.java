package com.librorabookstore.repository;

import com.librorabookstore.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByUsername(String username);
    Boolean existsByUsername(String username);
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Admin a WHERE a.username = :username AND a.id != :id")
    Boolean existsByUsernameAndIdNot(@Param("username") String username, @Param("id") Long id);

    // ✅ REQUIRED FOR SAFE SUPER_ADMIN DELETION
    long countByRole(Admin.Role role);
}
