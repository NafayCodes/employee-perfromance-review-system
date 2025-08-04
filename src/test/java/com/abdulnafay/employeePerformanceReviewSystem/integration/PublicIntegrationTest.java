package com.abdulnafay.employeePerformanceReviewSystem.integration;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.AdminDTO;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PublicIntegrationTest {

    @LocalServerPort
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    private String getBaseUrl() {
        return "http://localhost:" + port + "/public/login";
    }

    @Test
    void shouldReturnJwtTokenOnValidCredentials() {
        AdminDTO validAdmin = new AdminDTO();
        validAdmin.setUserName("Nafay");
        validAdmin.setPassword("Nafay");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AdminDTO> request = new HttpEntity<>(validAdmin, headers);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                getBaseUrl(),
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().containsKey("token"));
    }

    @Test
    void shouldFailLoginWithInvalidPassword() {
        AdminDTO invalidAdmin = new AdminDTO();
        invalidAdmin.setUserName("Nafay");
        invalidAdmin.setPassword("wrongpassword");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<AdminDTO> request = new HttpEntity<>(invalidAdmin, headers);

        try {
            restTemplate.postForEntity(getBaseUrl(), request, Map.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Error"));
        }
    }

}
