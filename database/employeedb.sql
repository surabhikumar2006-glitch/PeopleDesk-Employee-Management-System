CREATE DATABASE IF NOT EXISTS employeedb;
USE employeedb;

CREATE TABLE IF NOT EXISTS Employee (
    Empno INT PRIMARY KEY AUTO_INCREMENT,
    EmpName VARCHAR(100) NOT NULL,
    Doj DATE NOT NULL,
    Gender VARCHAR(10) NOT NULL,
    Bsalary DECIMAL(10,2) NOT NULL
);

-- Optional sample records for testing the dashboard and report filters.
INSERT INTO Employee (EmpName, Doj, Gender, Bsalary) VALUES
('Aarav Sharma', '2021-06-14', 'Male', 48000.00),
('Ananya Rao', '2022-02-10', 'Female', 52000.00),
('Rahul Kumar', '2020-11-01', 'Male', 61000.00),
('Priya Nair', '2023-08-21', 'Female', 38500.00),
('Kiran Shetty', '2019-04-05', 'Other', 72000.00);
