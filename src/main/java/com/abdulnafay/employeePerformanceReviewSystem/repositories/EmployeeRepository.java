package com.abdulnafay.employeePerformanceReviewSystem.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;

public interface EmployeeRepository extends MongoRepository<Employee, ObjectId> {
    Employee findByEmail(String email);
}
