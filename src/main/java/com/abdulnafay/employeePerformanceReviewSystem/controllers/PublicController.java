package com.abdulnafay.employeePerformanceReviewSystem.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import com.abdulnafay.employeePerformanceReviewSystem.models.AuthenticationResponse;
import com.abdulnafay.employeePerformanceReviewSystem.services.AdminDetailsService;
import com.abdulnafay.employeePerformanceReviewSystem.util.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/public")
@Tag(name = "Login Management", description = "Endpoint for logging in")
public class PublicController {

    private final AuthenticationManager authenticationManager;

    private final AdminDetailsService adminDetailsService;

    private final JwtUtil jwtUtil;

    @Autowired
    public PublicController(AuthenticationManager authenticationManager, AdminDetailsService adminDetailsService,
            JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.adminDetailsService = adminDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    @Operation(summary = "Login to get a JWT Token", description = "Only accessible by after authenticated with an Admin account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "JWT Token successfully created and returned"),
            @ApiResponse(responseCode = "400", description = "Incorrect username or password")
    })
    public ResponseEntity<AuthenticationResponse> logIn(@RequestBody @Valid AdminDTO authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUserName(), authRequest.getPassword()));
            UserDetails userDetails = adminDetailsService.loadUserByUsername(authRequest.getUserName());

            return new ResponseEntity<>(jwtUtil.generateToken(userDetails.getUsername()), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Get a new access token", description = "When your access token expires, you can verify your refresh token and get a new access token. If your refresh token has also expires, then you need to login again")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Access Token successfully created and returned"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid Authorization header"),
            @ApiResponse(responseCode = "401", description = "Refresh token has expired. Login again"),
    })
    public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer "))
            return new ResponseEntity<>("Missing or invalid Authorization header", HttpStatus.BAD_REQUEST);

        String refreshToken = authHeader.substring(7);

        if (!jwtUtil.validateToken(refreshToken))
            return new ResponseEntity<>("Invalid refresh token", HttpStatus.UNAUTHORIZED);
        
        String userName = jwtUtil.extractUsername(refreshToken);
        UserDetails userDetails = adminDetailsService.loadUserByUsername(userName);

        return new ResponseEntity<>(new AuthenticationResponse(jwtUtil.generateAccessToken(userDetails.getUsername()), refreshToken), HttpStatus.OK);
    }
}
