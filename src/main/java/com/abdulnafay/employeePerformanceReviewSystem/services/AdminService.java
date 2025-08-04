package com.abdulnafay.employeePerformanceReviewSystem.services;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import com.abdulnafay.employeePerformanceReviewSystem.models.Admin;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.AdminRepository;

@Service
public class AdminService {

    private final AdminRepository adminRepository;

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public void createAdmin(AdminDTO adminDTO) {
        Admin admin = new Admin();
        admin.setUserName(adminDTO.getUserName());
        admin.setPassword(passwordEncoder.encode(adminDTO.getPassword()));
        admin.setRoles(Arrays.asList("ADMIN"));
        adminRepository.save(admin);
    }
}
