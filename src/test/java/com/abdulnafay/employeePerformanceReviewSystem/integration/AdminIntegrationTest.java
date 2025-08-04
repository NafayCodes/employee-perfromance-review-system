package com.abdulnafay.employeePerformanceReviewSystem.integration;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.AdminRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AdminIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AdminRepository adminRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getBaseUrl() {
        return "http://localhost:" + port + "/admin/create-admin";
    }

    private String getValidToken() {
        // Create a login request
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("userName", "Nafay");
        loginRequest.put("password", "Nafay");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> request = new HttpEntity<>(loginRequest, headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                "http://localhost:" + port + "/public/login",
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {});

        return "Bearer " + response.getBody().get("token");
    }

    private HttpHeaders getAuthHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        return headers;
    }

    @Test
    void shouldCreateAdminSuccessfully() {
        AdminDTO adminDTO = new AdminDTO();
        adminDTO.setUserName("testadmin" + UUID.randomUUID().toString().substring(0, 5));
        adminDTO.setPassword("password123");

        HttpEntity<AdminDTO> request = new HttpEntity<>(adminDTO, getAuthHeaders());

        ResponseEntity<Void> response = restTemplate.postForEntity(getBaseUrl(), request, Void.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(adminRepository.findByUserName(adminDTO.getUserName()));
    }

    @Test
    void shouldFailToCreateAdminWithoutAuth() {
        AdminDTO adminDTO = new AdminDTO();
        adminDTO.setUserName("unauthAdmin");
        adminDTO.setPassword("password123");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<AdminDTO> request = new HttpEntity<>(adminDTO, headers);

        try {
            restTemplate.postForEntity(getBaseUrl(), request, String.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        }

    }
}
