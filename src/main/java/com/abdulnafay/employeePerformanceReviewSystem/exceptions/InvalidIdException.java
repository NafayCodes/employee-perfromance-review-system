package com.abdulnafay.employeePerformanceReviewSystem.exceptions;

public class InvalidIdException extends RuntimeException {
    public InvalidIdException() {
        super("Invalid ID passed.");
    }
}
