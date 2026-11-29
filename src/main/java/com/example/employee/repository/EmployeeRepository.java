package com.example.employee.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.employee.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    List<Employee> findByEmpNameStartingWithIgnoreCase(String letter);
    List<Employee> findByDojBefore(LocalDate cutoffDate);
    List<Employee> findByBsalaryGreaterThanEqual(BigDecimal salary);
}
