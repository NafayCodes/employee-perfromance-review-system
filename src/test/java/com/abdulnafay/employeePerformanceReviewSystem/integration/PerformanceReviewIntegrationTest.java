package com.abdulnafay.employeePerformanceReviewSystem.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.PerformanceReviewDTO;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.models.PerformanceReview;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.PerformanceReviewRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PerformanceReviewIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private PerformanceReviewRepository performanceReviewRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    private final RestTemplate restTemplate = new RestTemplate();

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
                new ParameterizedTypeReference<Map<String, Object>>() {
                });

        return "Bearer " + response.getBody().get("token");
    }

    // POST Tests
    @Test
    void shouldCreateAPerformanceReviewSuccessfully() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee saved = employeeRepository.save(employee);

        PerformanceReviewDTO pDto = new PerformanceReviewDTO();
        pDto.setReviewPeriod("Q10 2023");
        pDto.setRating(3);
        pDto.setFeedback("Pretty great.");
        pDto.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(pDto, headers);

        ResponseEntity<PerformanceReviewDTO> response = restTemplate.postForEntity(
                "http://localhost:" + port + "/reviews/" + saved.getId(), request, PerformanceReviewDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        PerformanceReviewDTO createdReview = response.getBody();
        assertNotNull(createdReview);
        assertNotNull(performanceReviewRepository.findById(new ObjectId(createdReview.getReviewId())));

        performanceReviewRepository.deleteById(new ObjectId(createdReview.getReviewId()));
        employeeRepository.deleteById(saved.getId());
    }

    @Test
    void shouldFailToCreatePerformanceReviewWithDuplicateReviewPeriod() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee saved = employeeRepository.save(employee);

        PerformanceReviewDTO pDto = new PerformanceReviewDTO();
        pDto.setReviewPeriod("Q2 2023");
        pDto.setRating(3);
        pDto.setFeedback("Pretty great.");
        pDto.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(pDto, headers);

        try {
            restTemplate.postForEntity(
                    "http://localhost:" + port + "/reviews/" + saved.getId(), request, PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Duplicate Review Periods Detected! Not allowed"));
        }
        employeeRepository.deleteById(saved.getId());
    }

    @Test
    void shouldFailToCreatePerformanceReviewForANonExistentEmployee() {
        ObjectId falseid = new ObjectId();

        PerformanceReviewDTO pDto = new PerformanceReviewDTO();
        pDto.setReviewPeriod("Q11 2023");
        pDto.setRating(3);
        pDto.setFeedback("Pretty great.");
        pDto.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(pDto, headers);

        try {
            restTemplate.postForEntity(
                    "http://localhost:" + port + "/reviews/" + falseid, request, PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("This employee does not exist"));
        }
    }

    @Test
    void shouldFailToCreatePerformanceReviewForAnInvalidId() {
        PerformanceReviewDTO pDto = new PerformanceReviewDTO();
        pDto.setReviewPeriod("Q11 2023");
        pDto.setRating(3);
        pDto.setFeedback("Pretty great.");
        pDto.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(pDto, headers);

        try {
            restTemplate.postForEntity(
                    "http://localhost:" + port + "/reviews/not-a-valid-id", request, PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Invalid ID passed."));
        }
    }

    @Test
    void shouldFailToCreatePerformanceReviewWithMissingFields() {
        PerformanceReviewDTO pDto = new PerformanceReviewDTO();
        ObjectId falseid = new ObjectId();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());
        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(pDto, headers);

        try {
            restTemplate.postForEntity(
                    "http://localhost:" + port + "/reviews/" + falseid, request, PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Review Period cannot be null"));
            assertTrue(e.getResponseBodyAsString().contains("Feedback cannot be null"));
            assertTrue(e.getResponseBodyAsString().contains("must be greater than or equal to 1"));
        }
    }

    // GET Tests
    @Test
    void shouldGetAllThePerformanceReviewsOfAnEmployeeByTheirID() {
        // 6853ef949594beb8c12144fd
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<List<PerformanceReviewDTO>> response = restTemplate.exchange(
                "http://localhost:" + port + "/reviews/6853ef949594beb8c12144fd", HttpMethod.GET, request,
                new ParameterizedTypeReference<List<PerformanceReviewDTO>>() {
                });
        assertEquals(HttpStatus.OK, response.getStatusCode());
        List<PerformanceReviewDTO> list = response.getBody();
        assertNotNull(list);
        assertEquals(3, list.size());
    }

    @Test
    void shouldFailToGetPerformanceReviewsDueToNonexistentEmployeeID() {
        ObjectId falseId = new ObjectId();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/" + falseId, HttpMethod.GET, request,
                    new ParameterizedTypeReference<List<PerformanceReviewDTO>>() {
                    });
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("This employee does not exist"));
        }
    }

    @Test
    void shouldFailToGetPerformanceReviewsDueToInvalidID() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/notavalidid", HttpMethod.GET, request,
                    new ParameterizedTypeReference<List<PerformanceReviewDTO>>() {
                    });
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Invalid ID passed."));
        }
    }

    // PUT Tests
    @Test
    void shouldUpdateThePerformanceReviewDetailsSuccessfully() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee savedEmployee = employeeRepository.save(employee);

        PerformanceReview performanceReview = new PerformanceReview();
        performanceReview.setReviewPeriod("Q10 2023");
        performanceReview.setRating(3);
        performanceReview.setFeedback("Pretty great.");
        performanceReview.setReviewDate(Date.from(Instant.now()));
        performanceReview.setEmployee(employee);

        PerformanceReview savedReview = performanceReviewRepository.save(performanceReview);

        PerformanceReviewDTO performanceReviewDTO = new PerformanceReviewDTO();
        performanceReviewDTO.setReviewPeriod("Q10 2023");
        performanceReviewDTO.setRating(1);
        performanceReviewDTO.setFeedback("Fell off.");
        performanceReviewDTO.setReviewDate(Date.from(Instant.now()));
        performanceReviewDTO.setEmployeeId(employee.getId().toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(performanceReviewDTO, headers);
        ResponseEntity<PerformanceReviewDTO> response = restTemplate.exchange(
                "http://localhost:" + port + "/reviews/" + savedReview.getId(), HttpMethod.PUT, request,
                PerformanceReviewDTO.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        PerformanceReviewDTO pDto = response.getBody();
        assertNotNull(pDto);
        assertEquals("Q10 2023", pDto.getReviewPeriod());
        assertEquals("Fell off.", pDto.getFeedback());
        assertEquals(1, pDto.getRating());

        performanceReviewRepository.deleteById(savedReview.getId());
        employeeRepository.deleteById(savedEmployee.getId());
    }

    @Test
    void shouldFailToUpdateThePerformanceReviewDetailsDueToNonexistentID() {
        ObjectId falseId = new ObjectId();

        PerformanceReviewDTO performanceReviewDTO = new PerformanceReviewDTO();
        performanceReviewDTO.setReviewPeriod("Q10 2023");
        performanceReviewDTO.setRating(1);
        performanceReviewDTO.setFeedback("Fell off.");
        performanceReviewDTO.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(performanceReviewDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/" + falseId, HttpMethod.PUT, request,
                    PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Performance review does not exist"));
        }

    }

    @Test
    void shouldFailToUpdateThePerformanceReviewDetailsDueToInvalidID() {
        PerformanceReviewDTO performanceReviewDTO = new PerformanceReviewDTO();
        performanceReviewDTO.setReviewPeriod("Q10 2023");
        performanceReviewDTO.setRating(1);
        performanceReviewDTO.setFeedback("Fell off.");
        performanceReviewDTO.setReviewDate(Date.from(Instant.now()));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(performanceReviewDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/notavalidid", HttpMethod.PUT, request,
                    PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Invalid ID passed."));
        }
    }

    @Test
    void shouldFailToUpdateTheReviewPeriodToAnAlreadyExistingOne() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee savedEmployee = employeeRepository.save(employee);

        PerformanceReview performanceReview = new PerformanceReview();
        performanceReview.setReviewPeriod("Q10 2023");
        performanceReview.setRating(3);
        performanceReview.setFeedback("Pretty great.");
        performanceReview.setReviewDate(Date.from(Instant.now()));
        performanceReview.setEmployee(employee);

        PerformanceReview savedReview = performanceReviewRepository.save(performanceReview);

        PerformanceReviewDTO performanceReviewDTO = new PerformanceReviewDTO();
        performanceReviewDTO.setReviewPeriod("Q2 2023");
        performanceReviewDTO.setRating(1);
        performanceReviewDTO.setFeedback("Fell off.");
        performanceReviewDTO.setReviewDate(Date.from(Instant.now()));
        performanceReviewDTO.setEmployeeId(employee.getId().toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(performanceReviewDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/" + savedReview.getId(), HttpMethod.PUT, request,
                    PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Duplicate Review Periods Detected! Not allowed"));
        }
        performanceReviewRepository.deleteById(savedReview.getId());
        employeeRepository.deleteById(savedEmployee.getId());
    }

    @Test
    void shouldFailToUpdateTheEmployeeOfAPerformanceReviewToANonexistentOne() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee savedEmployee = employeeRepository.save(employee);

        PerformanceReview performanceReview = new PerformanceReview();
        performanceReview.setReviewPeriod("Q10 2023");
        performanceReview.setRating(3);
        performanceReview.setFeedback("Pretty great.");
        performanceReview.setReviewDate(Date.from(Instant.now()));
        performanceReview.setEmployee(employee);

        PerformanceReview savedReview = performanceReviewRepository.save(performanceReview);

        PerformanceReviewDTO performanceReviewDTO = new PerformanceReviewDTO();
        performanceReviewDTO.setReviewPeriod("Q2 2023");
        performanceReviewDTO.setRating(1);
        performanceReviewDTO.setFeedback("Fell off.");
        performanceReviewDTO.setReviewDate(Date.from(Instant.now()));
        performanceReviewDTO.setEmployeeId(new ObjectId().toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<PerformanceReviewDTO> request = new HttpEntity<>(performanceReviewDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/" + savedReview.getId(), HttpMethod.PUT, request,
                    PerformanceReviewDTO.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("This employee does not exist"));
        }
        performanceReviewRepository.deleteById(savedReview.getId());
        employeeRepository.deleteById(savedEmployee.getId());
    }

    // DELETE Tests
    @Test
    void shouldDeletePerformanceReviewByReviewID() {
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee savedEmployee = employeeRepository.save(employee);

        PerformanceReview performanceReview = new PerformanceReview();
        performanceReview.setReviewPeriod("Q10 2023");
        performanceReview.setRating(3);
        performanceReview.setFeedback("Pretty great.");
        performanceReview.setReviewDate(Date.from(Instant.now()));
        performanceReview.setEmployee(employee);

        PerformanceReview savedReview = performanceReviewRepository.save(performanceReview);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/reviews/" + savedReview.getId(), HttpMethod.DELETE, request,
                String.class);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        employeeRepository.deleteById(savedEmployee.getId());
    }

    @Test
    void shouldFailToDeletePerformanceReviewDueToInvalidReviewID() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/reviews/notavalidid", HttpMethod.DELETE, request,
                    String.class);
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            assertTrue(e.getResponseBodyAsString().contains("Invalid ID passed."));
        }
    }

}
