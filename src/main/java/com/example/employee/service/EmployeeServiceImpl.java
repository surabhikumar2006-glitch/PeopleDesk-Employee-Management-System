package com.example.employee.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO dto) {
        Employee employee = toEntity(dto);
        employee.setEmpno(null);
        return toDTO(repository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Integer empNo) {
        return toDTO(getEntity(empNo));
    }

    @Override
    public EmployeeDTO updateEmployee(Integer empNo, EmployeeDTO dto) {
        Employee employee = getEntity(empNo);
        employee.setEmpName(dto.getEmpName().trim());
        employee.setDoj(dto.getDoj());
        employee.setGender(dto.getGender());
        employee.setBsalary(dto.getBsalary());
        return toDTO(repository.save(employee));
    }

    @Override
    public void deleteEmployee(Integer empNo) {
        Employee employee = getEntity(empNo);
        repository.delete(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> findByNamePrefix(String letter) {
        if (letter == null || letter.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please provide a name prefix");
        }
        return repository.findByEmpNameStartingWithIgnoreCase(letter.trim())
                .stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> findByMinimumExperience(int years) {
        if (years < 0 || years > 60) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Years must be between 0 and 60");
        }
        LocalDate cutoffDate = LocalDate.now().minusYears(years);
        return repository.findByDojBefore(cutoffDate).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> findByMinimumSalary(BigDecimal minSalary) {
        if (minSalary == null || minSalary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum salary must be greater than zero");
        }
        return repository.findByBsalaryGreaterThanEqual(minSalary).stream().map(this::toDTO).toList();
    }

    private Employee getEntity(Integer empNo) {
        return repository.findById(empNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Employee with ID " + empNo + " was not found"));
    }

    private Employee toEntity(EmployeeDTO dto) {
        Employee employee = new Employee();
        employee.setEmpName(dto.getEmpName().trim());
        employee.setDoj(dto.getDoj());
        employee.setGender(dto.getGender());
        employee.setBsalary(dto.getBsalary());
        return employee;
    }

    private EmployeeDTO toDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmpno(employee.getEmpno());
        dto.setEmpName(employee.getEmpName());
        dto.setDoj(employee.getDoj());
        dto.setGender(employee.getGender());
        dto.setBsalary(employee.getBsalary());
        return dto;
    }
}
