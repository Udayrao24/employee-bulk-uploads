package com.uploadservice.employeebulkuploadservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class EmployeeBulkUploadServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(EmployeeBulkUploadServiceApplication.class, args);
    }

}
