package com.abdulnafay.employeePerformanceReviewSystem.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.PerformanceReviewDTO;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.DuplicateReviewPeriodException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmployeeNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.models.PerformanceReview;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.PerformanceReviewRepository;

@ExtendWith(MockitoExtension.class)
class PerformanceReviewServiceTest {
    @Mock
    private PerformanceReviewRepository performanceReviewRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private PerformanceReviewService performanceReviewService;

    private Employee sampleEmployee;
    PerformanceReview sampleReview;

    @BeforeEach
    void setup() {
        sampleEmployee = new Employee();
        sampleEmployee.setId(new ObjectId());
        sampleEmployee.setFirstName("John");
        sampleEmployee.setLastName("Doe");
        sampleEmployee.setEmail("john.doe@gmail.com");
        sampleEmployee.setDepartment("IT");
        sampleEmployee.setDateOfJoining(Date.from(Instant.now()));

        sampleReview = new PerformanceReview();
        sampleReview.setReviewPeriod("Q1 2025");
        sampleReview.setId(new ObjectId());
        sampleReview.setRating(2);
        sampleReview.setFeedback("Great!");
        sampleReview.setEmployee(sampleEmployee);
        sampleReview.setReviewDate(Date.from(Instant.now()));
    }

    @Test
    void shouldReturnPerformanceReviewOfAnEmployeeByEmployeeId() {
        List<PerformanceReview> mockReviews = List.of(new PerformanceReview(), new PerformanceReview());

        when(employeeRepository.findById(sampleEmployee.getId())).thenReturn(Optional.of(sampleEmployee));
        when(performanceReviewRepository.findByEmployee(sampleEmployee)).thenReturn(mockReviews);

        List<PerformanceReviewDTO> result = performanceReviewService
                .getPerformanceReviewsOfAnEmployee(sampleEmployee.getId());

        assertEquals(2, result.size());
        verify(performanceReviewRepository).findByEmployee(sampleEmployee);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFoundForReviews() {
        when(employeeRepository.findById(sampleEmployee.getId())).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> performanceReviewService.getPerformanceReviewsOfAnEmployee(sampleEmployee.getId()));
    }

    @Test
    void shouldSavePerformanceReviewWithDTO() {
        ObjectId employeeId = new ObjectId();
        Employee employee = new Employee();
        employee.setId(employeeId);
        PerformanceReviewDTO dto = new PerformanceReviewDTO();
        dto.setReviewPeriod("Q1-2025");
        dto.setRating(5);
        dto.setFeedback("Excellent");
        dto.setReviewDate(new Date());

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        performanceReviewService.savePerformanceReview(dto, employeeId);

        verify(performanceReviewRepository).save(any(PerformanceReview.class));
    }

    @Test
    void shouldThrowExceptionOnDuplicateReviewPeriod() {
        ObjectId employeeId = new ObjectId();
        Employee employee = new Employee();
        PerformanceReviewDTO dto = new PerformanceReviewDTO();
        dto.setReviewPeriod("Q2");
        dto.setRating(4);
        dto.setFeedback("Good");
        dto.setReviewDate(new Date());

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        doThrow(DataIntegrityViolationException.class)
                .when(performanceReviewRepository).save(any(PerformanceReview.class));

        assertThrows(DuplicateReviewPeriodException.class,
                () -> performanceReviewService.savePerformanceReview(dto, employeeId));
    }

    @Test
    void shouldReturnReviewById() {
        ObjectId reviewId = new ObjectId();
        PerformanceReview review = new PerformanceReview();
        when(performanceReviewRepository.findById(reviewId)).thenReturn(Optional.of(review));

        PerformanceReview result = performanceReviewService.getPerformanceReviewFromId(reviewId);

        assertNotNull(result);
    }

    @Test
    void shouldDeletePerformanceReviewById() {
        ObjectId reviewId = new ObjectId();
        performanceReviewService.deletePerformanceReview(reviewId);
        verify(performanceReviewRepository).deleteById(reviewId);
    }

}
