package com.example.employee.service;

import java.math.BigDecimal;
import java.util.List;

import com.example.employee.dto.EmployeeDTO;

public interface EmployeeService {
    EmployeeDTO createEmployee(EmployeeDTO dto);
    List<EmployeeDTO> getAllEmployees();
    EmployeeDTO getEmployeeById(Integer empNo);
    EmployeeDTO updateEmployee(Integer empNo, EmployeeDTO dto);
    void deleteEmployee(Integer empNo);
    List<EmployeeDTO> findByNamePrefix(String letter);
    List<EmployeeDTO> findByMinimumExperience(int years);
    List<EmployeeDTO> findByMinimumSalary(BigDecimal minSalary);
}
