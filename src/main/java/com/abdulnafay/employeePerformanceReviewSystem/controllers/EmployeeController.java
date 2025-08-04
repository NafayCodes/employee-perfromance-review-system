package com.abdulnafay.employeePerformanceReviewSystem.controllers;

import java.time.Instant;
import java.util.Date;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.EmployeeDTO;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmployeeNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.InvalidIdException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.services.EmployeeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/employees")
@Tag(name = "Employee Management", description = "Endpoints for managing employees")
public class EmployeeController {

    public final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostMapping
    @Operation(summary = "Create a new employee", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Employee successfully created"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "400", description = "Insufficient or incorrect fields provided"),
            @ApiResponse(responseCode = "409", description = "An employee with this email already exists"),
    })
    public ResponseEntity<Employee> createEmployee(@RequestBody @Valid EmployeeDTO employeeDTO) {
        Employee employee = new Employee();
        employee.setFirstName(employeeDTO.getFirstName());
        employee.setLastName(employeeDTO.getLastName());
        employee.setEmail(employeeDTO.getEmail());
        employee.setDepartment(employeeDTO.getDepartment());
        employee.setDateOfJoining(Date.from(Instant.now()));
        employee.setRoles(employeeDTO.getRoles());

        return new ResponseEntity<>(employeeService.saveEmployee(employee), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch an employee by their ID", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Employee successfully fetched"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Employee does not exist"),
    })
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);

        } catch (Exception e) {
            throw new InvalidIdException();
        }
        Employee employee = employeeService.getEmployeeById(objectId);

        if (employee != null) {
            return new ResponseEntity<>(employee, HttpStatus.OK);
        } else {
            throw new EmployeeNotFoundException();
        }
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update the information of an employee", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee successfully updated"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Employee does not exist"),
    })
    public ResponseEntity<HttpStatus> updateEmployee(@PathVariable String id,
            @RequestBody @Valid EmployeeDTO employeeDTO) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        Employee employee = employeeService.getEmployeeById(objectId);
        if (employee != null) {
            employee.setFirstName(employeeDTO.getFirstName());
            employee.setLastName(employeeDTO.getLastName());
            employee.setEmail(employeeDTO.getEmail());
            employee.setDepartment(employeeDTO.getDepartment());
            employeeService.saveEmployee(employee);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        throw new EmployeeNotFoundException();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an employee", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Employee successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions")
    })
    public ResponseEntity<HttpStatus> deleteEmployee(@PathVariable String id) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(id);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        employeeService.deleteEmployee(objectId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
