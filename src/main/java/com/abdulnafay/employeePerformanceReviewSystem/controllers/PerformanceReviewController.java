package com.abdulnafay.employeePerformanceReviewSystem.controllers;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.abdulnafay.employeePerformanceReviewSystem.DTO.PerformanceReviewDTO;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmployeeNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.InvalidIdException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.PerformanceReviewNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.models.PerformanceReview;
import com.abdulnafay.employeePerformanceReviewSystem.services.EmployeeService;
import com.abdulnafay.employeePerformanceReviewSystem.services.PerformanceReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/reviews")
@Tag(name = "Performance Review Management", description = "Endpoints for managing Performance Reviews")
public class PerformanceReviewController {

    private final PerformanceReviewService performanceReviewService;
    private final EmployeeService employeeService;

    @Autowired
    public PerformanceReviewController(PerformanceReviewService performanceReviewService,
            EmployeeService employeeService) {
        this.performanceReviewService = performanceReviewService;
        this.employeeService = employeeService;
    }

    @GetMapping("/{employeeId}")
    @Operation(summary = "Fetch the Performance Reviews of an employee by their ID", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Performance Reviews successfully fetched"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "No Performance Reviews found"),
    })
    public ResponseEntity<List<PerformanceReviewDTO>> getPerformanceReviewsOfAnEmployee(
            @PathVariable String employeeId) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(employeeId);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        return new ResponseEntity<>(performanceReviewService.getPerformanceReviewsOfAnEmployee(objectId),
                HttpStatus.OK);
    }

    @PostMapping("/{employeeId}")
    @Operation(summary = "Create a new Performance Review for an employee", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Performance Review successfully created"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "409", description = "Tried creating a Performance Review for a review period that already exists"),
            @ApiResponse(responseCode = "404", description = "Could not create a Performance Review as the employee does not exist"),
    })
    public ResponseEntity<PerformanceReviewDTO> addPerformanceReview(
            @RequestBody @Valid PerformanceReviewDTO pReviewDTO, @PathVariable String employeeId) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(employeeId);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        pReviewDTO.setReviewDate(Date.from(Instant.now()));
        PerformanceReview savePerformanceReview = performanceReviewService.savePerformanceReview(pReviewDTO, objectId);
        pReviewDTO.setReviewId(savePerformanceReview.getId().toString());
        pReviewDTO.setEmployeeId(savePerformanceReview.getEmployee().getId().toString());
        return new ResponseEntity<>(pReviewDTO, HttpStatus.CREATED);
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "Update a Performance Review", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Performance Review successfully updated"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
            @ApiResponse(responseCode = "404", description = "Performance Review does not exist"),
            @ApiResponse(responseCode = "209", description = "The review period was updated to an already existing one"),
    })
    public ResponseEntity<PerformanceReviewDTO> updatePerformanceReview(@PathVariable String reviewId,
            @RequestBody @Valid PerformanceReviewDTO pDto) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(reviewId);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        PerformanceReview pReview = performanceReviewService.getPerformanceReviewFromId(objectId);
        if (pReview == null)
            throw new PerformanceReviewNotFoundException();
        if (pDto.getEmployeeId() != null) {
            Employee emp = employeeService.getEmployeeById(new ObjectId(pDto.getEmployeeId()));
            if (emp == null) throw new EmployeeNotFoundException();
            pReview.setEmployee(emp);
        }
        pReview.setReviewPeriod(pDto.getReviewPeriod());
        pReview.setRating(pDto.getRating());
        pReview.setFeedback(pDto.getFeedback());
        
        PerformanceReviewDTO pdto = performanceReviewService.savePerformanceReview(pReview);
        return new ResponseEntity<>(pdto, HttpStatus.OK);
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "Delete a Performance Review", description = "Only accessible by ADMIN users")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Performance Review successfully deleted"),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions"),
    })
    public ResponseEntity<HttpStatus> deletePerformanceReview(@PathVariable String reviewId) {
        ObjectId objectId;
        try {
            objectId = new ObjectId(reviewId);
        } catch (Exception e) {
            throw new InvalidIdException();
        }
        performanceReviewService.deletePerformanceReview(objectId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
