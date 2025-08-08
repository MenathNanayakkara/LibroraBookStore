package com.librorabookstore.service.impl;

import com.librorabookstore.model.Admin;
import com.librorabookstore.repository.AdminRepository;
import com.librorabookstore.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Admin saveAdmin(Admin admin) {
        if (admin.getPassword() == null || admin.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        admin.setPassword(passwordEncoder.encode(admin.getPassword().trim()));
        return adminRepository.save(admin);
    }

    @Override
    public Admin updateAdmin(Long id, Admin adminDetails) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found with id: " + id));

        // Update username and role
        admin.setUsername(adminDetails.getUsername() != null ? adminDetails.getUsername().trim() : admin.getUsername());
        admin.setRole(adminDetails.getRole() != null ? adminDetails.getRole() : admin.getRole());

        // Only update password if a new non-empty password is provided
        if (adminDetails.getPassword() != null && !adminDetails.getPassword().trim().isEmpty()) {
            admin.setPassword(passwordEncoder.encode(adminDetails.getPassword().trim()));
        }

        return adminRepository.save(admin);
    }

    @Override
    public void deleteAdmin(Long id) {
        Admin adminToDelete = adminRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Admin not found with id: " + id));

        if (adminToDelete.getRole() == Admin.Role.SUPER_ADMIN) {
            long superAdminCount = adminRepository.countByRole(Admin.Role.SUPER_ADMIN);
            if (superAdminCount <= 1) {
                throw new RuntimeException("Cannot delete the last SUPER_ADMIN account");
            }
        }

        adminRepository.delete(adminToDelete);
    }

    @Override
    public Optional<Admin> getAdminById(Long id) {
        return adminRepository.findById(id);
    }

    @Override
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    @Override
    public Page<Admin> getAdminsPaginated(Pageable pageable) {
        return adminRepository.findAll(pageable);
    }

    @Override
    public Optional<Admin> getAdminByUsername(String username) {
        return adminRepository.findByUsername(username);
    }

    @Override
    public boolean existsByUsername(String username) {
        return adminRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByUsernameAndIdNot(String username, Long id) {
        return adminRepository.existsByUsernameAndIdNot(username, id);
    }

    @Override
    public boolean authenticate(String username, String password) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            return passwordEncoder.matches(password, admin.getPassword());
        }
        return false;
    }
}
