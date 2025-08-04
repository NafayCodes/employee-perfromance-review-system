package com.abdulnafay.employeePerformanceReviewSystem.models;

import java.util.Date;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "performance_reviews")
@Data
@NoArgsConstructor
@CompoundIndex(name = "unique_employee_reviewPeriod", def = "{'employee': 1, 'reviewPeriod': 1}", unique = true)
public class PerformanceReview {
    @Id
    private ObjectId id;
    private String reviewPeriod;
    @Min(1)
    @Max(5)
    private int rating;
    private String feedback;
    private Date reviewDate;
    @DBRef
    private Employee employee;
}
