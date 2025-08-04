package com.abdulnafay.employeePerformanceReviewSystem.DTO;

import java.util.Date;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PerformanceReviewDTO {
    private String reviewId;
    @NotBlank(message = "Review Period cannot be null")
    private String reviewPeriod;
    @Min(1)
    @Max(5)
    // @NotBlank(message = "Rating cannot be null and must be between 1 and 5")
    private int rating;
    @NotBlank(message = "Feedback cannot be null")
    private String feedback;
    private Date reviewDate;
    private String employeeId;
}
