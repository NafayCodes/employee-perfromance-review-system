package com.abdulnafay.employeePerformanceReviewSystem.services;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmailAlreadyExistsException;
import com.abdulnafay.employeePerformanceReviewSystem.exceptions.EmployeeNotFoundException;
import com.abdulnafay.employeePerformanceReviewSystem.models.Employee;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.EmployeeRepository;
import com.abdulnafay.employeePerformanceReviewSystem.repositories.PerformanceReviewRepository;

@Service
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final PerformanceReviewRepository performanceReviewRepository;

    @Autowired
    public EmployeeService(EmployeeRepository employeeRepository, PerformanceReviewRepository performanceReviewRepository) {
        this.employeeRepository = employeeRepository;
        this.performanceReviewRepository = performanceReviewRepository;
    }

    public Employee saveEmployee(Employee employee) {
        try {
            return employeeRepository.save(employee);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyExistsException(employee.getEmail());
        }
    }

    public Employee getEmployeeById(ObjectId id) {
        return employeeRepository.findById(id).orElse(null);
    }

    public void deleteEmployee(ObjectId id) {
        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee == null) throw new EmployeeNotFoundException();
        performanceReviewRepository.deleteByEmployee(employee);   
        employeeRepository.deleteById(id);
    }
}
