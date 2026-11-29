package com.example.employee.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.employee.dto.EmployeeDTO;
import com.example.employee.service.EmployeeService;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EmployeeDTO> createEmployee(@Valid @RequestBody EmployeeDTO dto) {
        EmployeeDTO created = service.createEmployee(dto);
        return ResponseEntity.created(URI.create("/api/v1/employees/" + created.getEmpno())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<EmployeeDTO>> getAllEmployees() {
        return ResponseEntity.ok(service.getAllEmployees());
    }

    @GetMapping("/{empNo}")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Integer empNo) {
        return ResponseEntity.ok(service.getEmployeeById(empNo));
    }

    @PutMapping("/{empNo}")
    public ResponseEntity<EmployeeDTO> updateEmployee(
            @PathVariable Integer empNo, @Valid @RequestBody EmployeeDTO dto) {
        return ResponseEntity.ok(service.updateEmployee(empNo, dto));
    }

    @DeleteMapping("/{empNo}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Integer empNo) {
        service.deleteEmployee(empNo);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports/prefix")
    public ResponseEntity<List<EmployeeDTO>> prefixReport(@RequestParam String letter) {
        return ResponseEntity.ok(service.findByNamePrefix(letter));
    }

    @GetMapping("/reports/experience")
    public ResponseEntity<List<EmployeeDTO>> experienceReport(@RequestParam int years) {
        return ResponseEntity.ok(service.findByMinimumExperience(years));
    }

    @GetMapping("/reports/salary")
    public ResponseEntity<List<EmployeeDTO>> salaryReport(@RequestParam BigDecimal minSalary) {
        return ResponseEntity.ok(service.findByMinimumSalary(minSalary));
    }
}
