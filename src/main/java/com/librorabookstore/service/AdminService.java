package com.librorabookstore.service;

import com.librorabookstore.model.Admin;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AdminService {

    Admin saveAdmin(Admin admin);

    Admin updateAdmin(Long id, Admin adminDetails);

    void deleteAdmin(Long id);

    Optional<Admin> getAdminById(Long id);

    List<Admin> getAllAdmins();

    Page<Admin> getAdminsPaginated(Pageable pageable);

    Optional<Admin> getAdminByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    boolean authenticate(String username, String password);
}
