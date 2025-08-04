Feature: Employee Management

    Scenario: HR creates a new employee with valid details
        Given the HR has access to the employee management system
        When the HR submits the employee form with firstName "Lionel", lastName "Messi", email "lm10@example.com", department "HR"
        Then the system should respond with status 201
        And the response should contain the employee email "lm10@example.com"