package com.abdulnafay.employeePerformanceReviewSystem.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.abdulnafay.employeePerformanceReviewSystem.models.Admin;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.AdminRepository;

@Service
public class AdminDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;

    @Autowired
    public AdminDetailsService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Admin admin = adminRepository.findByUserName(username);
        if (admin != null) {
            return User.builder().username(admin.getUserName()).password(admin.getPassword()).roles(admin.getRoles().toArray(new String[0])).build();
        }
        throw new UsernameNotFoundException("Admin not found");
    }

}
