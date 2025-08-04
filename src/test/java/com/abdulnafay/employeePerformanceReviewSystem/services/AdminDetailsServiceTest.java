package com.abdulnafay.employeePerformanceReviewSystem.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.abdulnafay.employeePerformanceReviewSystem.models.Admin;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.AdminRepository;

@ExtendWith(MockitoExtension.class)
class AdminDetailsServiceTest {
    
    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private AdminDetailsService adminDetailsService;

    @Test
    void shouldLoadAdminByUsernameSuccessfully() {
        Admin admin = new Admin();
        admin.setUserName("adminUser");
        admin.setPassword("encodedPassword");
        admin.setRoles(List.of("ADMIN"));

        when(adminRepository.findByUserName("adminUser")).thenReturn(admin);

        UserDetails userDetails = adminDetailsService.loadUserByUsername("adminUser");

        assertNotNull(userDetails);
        assertEquals("adminUser", userDetails.getUsername());
        assertEquals("encodedPassword", userDetails.getPassword());

        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void shouldThrowExceptionWhenAdminNotFound() {
        when(adminRepository.findByUserName("nonexistent")).thenReturn(null);

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class, () -> adminDetailsService.loadUserByUsername("nonexistent"));

        assertEquals("Admin not found", ex.getMessage());
    }
}
