package com.abdulnafay.employeePerformanceReviewSystem.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmailAlreadyExistsException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.PerformanceReviewRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private PerformanceReviewRepository performanceReviewRepository;
    @InjectMocks
    private EmployeeService employeeService;
    private Employee sampleEmployee;

    @BeforeEach
    void setup() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(new ObjectId());
        sampleEmployee.setFirstName("John");
        sampleEmployee.setLastName("Doe");
        sampleEmployee.setEmail("john.doe@gmail.com");
        sampleEmployee.setDepartment("IT");
        sampleEmployee.setDateOfJoining(Date.from(Instant.now()));
    }

    @Test
    void shouldCreateEmployeeWithValidDetails() {

        when(employeeRepository.save(any(Employee.class))).thenReturn(sampleEmployee);

        Employee savedEmployee = employeeService.saveEmployee(sampleEmployee);

        assertNotNull(savedEmployee);
        assertEquals("John", savedEmployee.getFirstName());
        verify(employeeRepository, times(1)).save(sampleEmployee);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(employeeRepository.save(any(Employee.class))).thenThrow(new EmailAlreadyExistsException("john.doe@gmail.com"));
        
        EmailAlreadyExistsException thrown = assertThrows(EmailAlreadyExistsException.class, () -> employeeService.saveEmployee(sampleEmployee));

        assertEquals("An employee with email john.doe@gmail.com already exists.", thrown.getMessage());
    }

    @Test
    void shouldReturnEmployeeById() {
        when(employeeRepository.findById(sampleEmployee.getId())).thenReturn(Optional.of(sampleEmployee));

        Employee found = employeeService.getEmployeeById(sampleEmployee.getId());

        assertNotNull(found);
        assertEquals("John", found.getFirstName());
        verify(employeeRepository, times(1)).findById(sampleEmployee.getId());
    }

    @Test
    void shouldReturnNullWhenEmployeeNotFound() {
        ObjectId random = new ObjectId();
        when(employeeRepository.findById(random)).thenReturn(Optional.empty());

        Employee notFound = employeeService.getEmployeeById(random);
        assertNull(notFound);
    }

    @Test
    void shouldDeleteEmployeeAndTheirReviews() {
        when(employeeRepository.findById(sampleEmployee.getId())).thenReturn(Optional.of(sampleEmployee));

        employeeService.deleteEmployee(sampleEmployee.getId());

        verify(performanceReviewRepository, times(1)).deleteByEmployee(sampleEmployee);
        verify(employeeRepository, times(1)).deleteById(sampleEmployee.getId());
    }
    
    @Test
    void shouldNotDeleteIfEmployeeNotFound() {
        ObjectId randomId = new ObjectId();
        when(employeeRepository.findById(randomId)).thenReturn(Optional.empty());
    
        employeeService.deleteEmployee(randomId);
    
        verify(performanceReviewRepository, times(0)).deleteByEmployee(any());
        verify(employeeRepository, times(0)).deleteById(randomId);

    }
}
