package com.abdulnafay.employeePerformanceReviewSystem.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.EmployeeDTO;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class EmployeeStepDefs {

    @Autowired
    private RestTemplateBuilder restTemplateBuilder;

    private RestTemplate restTemplate;

    @LocalServerPort
    private int port;

    private ResponseEntity<String> response;
    private EmployeeDTO employeeRequest;

    @Given("the HR has access to the employee management system")
    public void hr_has_access() {
        // Setup or mock security if needed
        this.restTemplate = restTemplateBuilder.build();
        System.out.println("Running test on port: " + port);
    }

    @When("the HR submits the employee form with firstName {string}, lastName {string}, email {string}, department {string}")
    public void submit_form(String firstName, String lastName, String email, String department) {
        employeeRequest = new EmployeeDTO();
        employeeRequest.setFirstName(firstName);
        employeeRequest.setLastName(lastName);
        employeeRequest.setEmail(email);
        employeeRequest.setDepartment(department);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization",
                "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJOYWZheSIsImlhdCI6MTc1MDMzMTIzNiwiZXhwIjoxNzUwMzMyMTM2fQ.pGp8EjUrulG_laWCEzPLpwSCuBLP0WKiolcsyEvVYS4");

        HttpEntity<EmployeeDTO> request = new HttpEntity<>(employeeRequest, headers);
        String baseUrl = "http://localhost:" + port + "/employees";
        response = restTemplate.postForEntity(baseUrl, request, String.class);
    }

    @Then("the system should respond with status {int}")
    public void response_status(int status) {
        assertEquals(HttpStatus.valueOf(status), response.getStatusCode());
    }

    @And("the response should contain the employee email {string}")
    public void response_should_contain_email(String email) {
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains(email));
    }
}
