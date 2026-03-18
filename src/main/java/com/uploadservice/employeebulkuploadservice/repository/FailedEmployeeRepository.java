package com.uploadservice.employeebulkuploadservice.repository;

import com.uploadservice.employeebulkuploadservice.entity.FailedEmployee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FailedEmployeeRepository extends JpaRepository<FailedEmployee, Long> {

    List<FailedEmployee> findAllByOrderByRowNumberAsc();
}

