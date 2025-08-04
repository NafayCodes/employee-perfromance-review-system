package com.abdulnafay.employeePerformanceReviewSystem.services;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import com.abdulnafay.employeePerformanceReviewSystem.models.Admin;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.AdminRepository;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private AdminRepository adminRepository;

    @InjectMocks
    private AdminService adminService;
    
    @Test
    void shouldCreateAdmin() {
        AdminDTO dto = new AdminDTO();
        dto.setUserName("adminUser");
        dto.setPassword("plainPassword");

         adminService.createAdmin(dto);

        // Assert
        ArgumentCaptor<Admin> adminCaptor = ArgumentCaptor.forClass(Admin.class);
        verify(adminRepository).save(adminCaptor.capture());

        Admin savedAdmin = adminCaptor.getValue();
        assertNotNull(savedAdmin);
        assertNotNull(savedAdmin.getPassword());
        assertNotNull(savedAdmin.getRoles());

        // Check role and password encoding (very basic check for encoded string)
        assertTrue(savedAdmin.getRoles().contains("ADMIN"));
        assertNotEquals("plainPassword", savedAdmin.getPassword());
        assertTrue(savedAdmin.getPassword().startsWith("$2a$"));
    }
}
