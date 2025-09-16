package com.example.employeemanagement.repository;

import com.example.employeemanagement.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // Custom query methods can be added here if needed
    // For example:
    // List<Employee> findByDepartment(String department);
    // List<Employee> findByNameContaining(String name);
}
