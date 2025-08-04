package com.abdulnafay.employeePerformanceReviewSystem.repositories;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.abdulnafay.employeePerformanceReviewSystem.models.Admin;

public interface AdminRepository extends MongoRepository<Admin, ObjectId>{
    Admin findByUserName(String userName);
}
