
package com.example.employee.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.employee.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    // Find administrator using username
    Optional<Admin> findByUsername(String username);

    // Check whether username already exists
    boolean existsByUsername(String username);

    // Check whether email already exists
    boolean existsByEmail(String email);
}
