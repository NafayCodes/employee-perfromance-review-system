package com.abdulnafay.employeePerformanceReviewSystem.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.EmployeeDTO;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class EmployeeIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private EmployeeRepository employeeRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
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

    @Test
    void shouldCreateEmployeeSuccessfully() throws Exception {

        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Alex");
        employeeDTO.setLastName("Johnson");
        employeeDTO.setEmail("alex.johnson@example.com");
        employeeDTO.setDepartment("HR");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<String> request = new HttpEntity<>(objectMapper.writeValueAsString(employeeDTO), headers);

        ResponseEntity<Employee> response = restTemplate.postForEntity("http://localhost:" + port + "/employees", request,
                Employee.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Employee emp = response.getBody();
        assertEquals("alex.johnson@example.com", emp.getEmail());

        // Cleanup
        Employee saved = employeeRepository.findByEmail("alex.johnson@example.com");
        if (saved != null) {
            employeeRepository.deleteById(saved.getId());
        }
    }

    @Test
    void shouldFailToCreateEmployeeWithMissingFields() {
        EmployeeDTO invalidEmployee = new EmployeeDTO();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(invalidEmployee, headers);

        try {
            restTemplate.postForEntity("http://localhost:" + port + "/employees", request, String.class);
            fail("Expected HttpClientErrorException");
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("First name cannot be empty"));
            assertTrue(body.contains("Email is required"));
            assertTrue(body.contains("Last name cannot be empty"));
            assertTrue(body.contains("Department cannot be empty"));
        }
    }

    @Test
    void shouldFailToCreateEmployeeWithInvalidEmail() {
        EmployeeDTO invalidEmailEmployee = new EmployeeDTO();
        invalidEmailEmployee.setFirstName("Ali");
        invalidEmailEmployee.setLastName("Hassan");
        invalidEmailEmployee.setDepartment("HR");
        invalidEmailEmployee.setEmail("not-an-email");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(invalidEmailEmployee, headers);

        try {
            restTemplate.postForEntity("http://localhost:" + port + "/employees", request, String.class);
            fail("Expected HttpClientErrorException");
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("Invalid email format"));
        }
    }

    @Test
    void shouldFailToCreateEmployeeWithDuplicateEmail() {
        String duplicateEmail = "duplicate@example.com";

        Employee employee = new Employee();
        employee.setFirstName("Tim");
        employee.setLastName("Cheese");
        employee.setEmail(duplicateEmail);
        employee.setDepartment("IT");
        employee.setDateOfJoining(Date.from(Instant.now()));
        employee = employeeRepository.save(employee);

        EmployeeDTO second = new EmployeeDTO();
        second.setFirstName("Ali");
        second.setLastName("Hassan");
        second.setDepartment("HR");
        second.setEmail(duplicateEmail);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(second, headers);

        try {
            restTemplate.postForEntity("http://localhost:" + port + "/employees", request, String.class);
            fail("Expected HttpClientErrorException due to duplicate email");
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.CONFLICT, e.getStatusCode());
            String body = e.getResponseBodyAsString();
            assertTrue(body.contains("An employee with email " + duplicateEmail + " already exists."));
        }

        employeeRepository.deleteById(employee.getId());
    }

    @Test
    void shouldFetchEmployeeByIdSuccessfully() {
        // Step 1: Create an employee first
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        Employee saved = employeeRepository.save(employee);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/employees/" + saved.getId(), HttpMethod.GET, request, String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("alice.smith@example.com"));

        // Step 4: Clean up
        employeeRepository.deleteById(saved.getId());
    }

    @Test
    void shouldReturnBadRequestForInvalidEmployeeIdFormat() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/not-a-valid-id", HttpMethod.GET, request, String.class);
            fail("Expected HttpClientErrorException due to invalid id");
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        }
    }

    @Test
    void shouldReturn404ForNonExistentEmployeeId() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", getValidToken());

        HttpEntity<Void> request = new HttpEntity<>(headers);
        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/507f1f77bcf86cd799439011", HttpMethod.GET, request,
                    String.class);
            fail("Expected HttpClientErrorException due to invalid id");
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    @Test
    void shouldUpdateEmployeeSuccessfully() {
        // Step 1: Create an employee first
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        employee = employeeRepository.save(employee);

        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Alice");
        employeeDTO.setLastName("Smith");
        employeeDTO.setEmail("alice.smith@example.com");
        employeeDTO.setDepartment("IT");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeDTO, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/employees/" + employee.getId(), HttpMethod.PUT, request,
                String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        // Optional: Fetch the employee to verify update
        Employee updatedInDb = employeeRepository.findById(employee.getId()).orElse(null);
        assertNotNull(updatedInDb);
        assertEquals("IT", updatedInDb.getDepartment());

        // Step 4: Clean up
        employeeRepository.deleteById(employee.getId());
    }

    @Test
    void shouldReturnBadRequestForMalformedObjectIdOnUpdate() {
        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Alice");
        employeeDTO.setLastName("Smith");
        employeeDTO.setEmail("alice.smith@example.com");
        employeeDTO.setDepartment("IT");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/notAnObjectId", HttpMethod.PUT, request,
                    String.class);
            fail("Expected HttpClientErrorException");
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("Invalid ID passed."));
        }
    }

    @Test
    void shouldReturnBadRequestForUpdatingWithAnEmptyBody() {
        EmployeeDTO employeeDTO = new EmployeeDTO();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/68554678eeec8b2aab328a2b", HttpMethod.PUT, request,
                    String.class);
            fail("Expected HttpClientErrorException");
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("First name cannot be empty"));
            assertTrue(body.contains("Last name cannot be empty"));
            assertTrue(body.contains("Email is required"));
            assertTrue(body.contains("Department cannot be empty"));
        }
    }

    @Test
    void shouldReturn404ForUpdatingNonExistentEmployeeId() {
        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Alice");
        employeeDTO.setLastName("Smith");
        employeeDTO.setEmail("alice.smith@example.com");
        employeeDTO.setDepartment("IT");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/507f1f77bcf86cd799439011", HttpMethod.PUT, request,
                    String.class);
            fail("Expected HttpClientErrorException");
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("This employee does not exist"));
        }
    }

    @Test
    void shouldReturnConflictForUpdatingTheEmailOfAnEmployeeToAnAlreadyExistingEmail() {
        Employee first = new Employee();
        first.setFirstName("Alice");
        first.setLastName("Smith");
        first.setEmail("duplicate@example.com");
        first.setDepartment("IT");
        first.setDateOfJoining(Date.from(Instant.now()));

        first = employeeRepository.save(first);

        Employee second = new Employee();
        second.setFirstName("Jamal");
        second.setLastName("Musiala");
        second.setEmail("duplicate2@example.com");
        second.setDepartment("IT");
        second.setDateOfJoining(Date.from(Instant.now()));

        second = employeeRepository.save(second);

        EmployeeDTO employeeDTO = new EmployeeDTO();
        employeeDTO.setFirstName("Jamal");
        employeeDTO.setLastName("Musiala");
        employeeDTO.setEmail("duplicate@example.com");
        employeeDTO.setDepartment("IT");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeDTO, headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/" + second.getId(), HttpMethod.PUT, request,
                    String.class);
        } catch (HttpClientErrorException ex) {
            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            String body = ex.getResponseBodyAsString();
            assertTrue(body.contains("An employee with email duplicate@example.com already exists."));
        }

        employeeRepository.deleteById(first.getId());
        employeeRepository.deleteById(second.getId());
    }

    @Test
    void shouldDeleteEmployeeSuccessfully() {
        // Step 1: Create an employee first
        Employee employee = new Employee();
        employee.setFirstName("Alice");
        employee.setLastName("Smith");
        employee.setEmail("alice.smith@example.com");
        employee.setDepartment("HR");
        employee.setDateOfJoining(Date.from(Instant.now()));

        employee = employeeRepository.save(employee);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/employees/" + employee.getId(), HttpMethod.DELETE, request,
                String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());

        Employee updatedInDb = employeeRepository.findById(employee.getId()).orElse(null);
        assertNull(updatedInDb);
    }

    @Test
    void shouldReturn404ForDeletingNonExistentEmployeeId() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/507f1f77bcf86cd799439011", HttpMethod.DELETE, request,
                    String.class);
            fail("Expected HttpClientErrorException due to malformed ObjectId");
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
            String body = e.getResponseBodyAsString();
            assertTrue(body.contains("This employee does not exist"));
        }
    }

    @Test
    void shouldReturnBadRequestForMalformedObjectIdOnDelete() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", getValidToken());

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(headers);

        try {
            restTemplate.exchange(
                    "http://localhost:" + port + "/employees/not-a-valid-id", HttpMethod.DELETE, request,
                    String.class);
            fail("Expected HttpClientErrorException due to malformed ObjectId");
        } catch (HttpClientErrorException e) {
            assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
            String body = e.getResponseBodyAsString();
            assertTrue(body.contains("Invalid ID passed."));
        }
    }
}
