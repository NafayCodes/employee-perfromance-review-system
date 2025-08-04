package com.abdulnafay.employeePerformanceReviewSystem.repositories;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.models.PerformanceReview;

public interface PerformanceReviewRepository extends MongoRepository<PerformanceReview, ObjectId> {
    List<PerformanceReview> findByEmployee(Employee employee);

    void deleteByEmployee(Employee employee);
}
