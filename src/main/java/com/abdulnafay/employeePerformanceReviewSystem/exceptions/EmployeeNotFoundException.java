package com.abdulnafay.employeePerformanceReviewSystem.exceptions;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException() {
        super("This employee does not exist");
    }
}
