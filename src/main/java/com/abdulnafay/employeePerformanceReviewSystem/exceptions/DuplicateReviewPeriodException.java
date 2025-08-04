package com.abdulnafay.employeePerformanceReviewSystem.exceptions;

public class DuplicateReviewPeriodException extends RuntimeException {
    public DuplicateReviewPeriodException() {
        super("Duplicate Review Periods Detected! Not allowed");
    }
}
