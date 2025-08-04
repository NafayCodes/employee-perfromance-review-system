package com.abdulnafay.employeePerformanceReviewSystem.exceptions;

public class PerformanceReviewNotFoundException extends RuntimeException {
    public PerformanceReviewNotFoundException() {
        super("Performance review does not exist");
    }
}
