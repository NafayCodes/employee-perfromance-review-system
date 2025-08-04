package com.abdulnafay.employeePerformanceReviewSystem.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import com.abdulnafay.employeePerformanceReviewSystem.services.AdminService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin Management", description = "Endpoint for creating an Admin")
public class AdminController {
    private final AdminService adminService;

    @Autowired
    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/create-admin")
    @Operation(summary = "Create a new admin", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Admin successfully created"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<HttpStatus> createAdmin(@RequestBody @Valid AdminDTO adminDTO) {
        adminService.createAdmin(adminDTO);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}
