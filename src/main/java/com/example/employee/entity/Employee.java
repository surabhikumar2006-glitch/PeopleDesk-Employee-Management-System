package com.example.employee.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "Employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Empno")
    private Integer empno;

    @NotBlank(message = "Employee name is required")
    @Pattern(regexp = "^[\\p{L}][\\p{L}\\p{M} .'-]*$", message = "Employee name must contain letters only (spaces, dots, apostrophes and hyphens are allowed)")
    @Size(max = 100, message = "Employee name cannot exceed 100 characters")
    @Column(name = "EmpName", nullable = false, length = 100)
    private String empName;

    @NotNull(message = "Date of joining is required")
    @PastOrPresent(message = "Date of joining cannot be in the future")
    @Column(name = "Doj", nullable = false)
    private LocalDate doj;

    @NotBlank(message = "Gender is required")
    @Size(max = 10, message = "Gender cannot exceed 10 characters")
    @Column(name = "Gender", nullable = false, length = 10)
    private String gender;

    @NotNull(message = "Basic salary is required")
    @DecimalMin(value = "0.01", message = "Salary must be greater than zero")
    @Digits(integer = 8, fraction = 2, message = "Salary must have up to 8 integer digits and 2 decimal places")
    @Column(name = "Bsalary", nullable = false, precision = 10, scale = 2)
    private BigDecimal bsalary;

    public Employee() {}

    public Integer getEmpno() { return empno; }
    public void setEmpno(Integer empno) { this.empno = empno; }
    public String getEmpName() { return empName; }
    public void setEmpName(String empName) { this.empName = empName; }
    public LocalDate getDoj() { return doj; }
    public void setDoj(LocalDate doj) { this.doj = doj; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public BigDecimal getBsalary() { return bsalary; }
    public void setBsalary(BigDecimal bsalary) { this.bsalary = bsalary; }
}
