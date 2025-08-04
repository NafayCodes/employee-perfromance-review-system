package com.abdulnafay.employeePerformanceReviewSystem.services;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.PerformanceReviewDTO;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.DuplicateReviewPeriodException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmployeeNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.models.PerformanceReview;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.PerformanceReviewRepository;

@Service
public class PerformanceReviewService {

    private final PerformanceReviewRepository performanceReviewRepository;
    private final EmployeeRepository employeeRepository;

    @Autowired
    public PerformanceReviewService(PerformanceReviewRepository performanceReviewRepository,
            EmployeeRepository employeeRepository) {
        this.performanceReviewRepository = performanceReviewRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<PerformanceReviewDTO> getPerformanceReviewsOfAnEmployee(ObjectId employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee != null) {
            return performanceReviewRepository.findByEmployee(employee).stream().map(this::mapToDTO).toList();
        }
        throw new EmployeeNotFoundException();
    }

    public PerformanceReview savePerformanceReview(PerformanceReviewDTO pReviewDTO, ObjectId employeeId) {
        Employee employee = employeeRepository.findById(employeeId).orElse(null);
        if (employee != null) {
            PerformanceReview performanceReview = new PerformanceReview();
            performanceReview.setReviewPeriod(pReviewDTO.getReviewPeriod());
            performanceReview.setRating(pReviewDTO.getRating());
            performanceReview.setFeedback(pReviewDTO.getFeedback());
            performanceReview.setReviewDate(pReviewDTO.getReviewDate());
            performanceReview.setEmployee(employee);
            try {
                return performanceReviewRepository.save(performanceReview);
            } catch (DataIntegrityViolationException e) {
                throw new DuplicateReviewPeriodException();
            }
        } else {
            throw new EmployeeNotFoundException();
        }
    }

    public PerformanceReviewDTO savePerformanceReview(PerformanceReview performanceReview) {
        try {
            PerformanceReview save = performanceReviewRepository.save(performanceReview);
            return mapToDTO(save);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateReviewPeriodException();
        }
    }

    public PerformanceReview getPerformanceReviewFromId(ObjectId pReviewId) {
        return performanceReviewRepository.findById(pReviewId).orElse(null);
    }

    public void deletePerformanceReview(ObjectId reviewId) {
        performanceReviewRepository.deleteById(reviewId);
    }

    private PerformanceReviewDTO mapToDTO(PerformanceReview review) {
        PerformanceReviewDTO dto = new PerformanceReviewDTO();
        dto.setReviewId(review.getId().toString()); // ObjectId -> String
        dto.setReviewPeriod(review.getReviewPeriod());
        dto.setRating(review.getRating());
        dto.setFeedback(review.getFeedback());
        dto.setReviewDate(review.getReviewDate());
        dto.setEmployeeId(review.getEmployee().getId().toString()); // Assuming employee also uses ObjectId
        return dto;
    }
}
