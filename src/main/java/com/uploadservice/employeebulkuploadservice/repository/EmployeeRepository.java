package com.uploadservice.employeebulkuploadservice.repository;

import com.uploadservice.employeebulkuploadservice.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);
}

