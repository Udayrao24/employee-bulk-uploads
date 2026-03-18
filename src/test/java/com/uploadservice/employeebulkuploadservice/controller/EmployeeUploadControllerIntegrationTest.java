package com.uploadservice.employeebulkuploadservice.controller;

import com.uploadservice.employeebulkuploadservice.entity.Employee;
import com.uploadservice.employeebulkuploadservice.repository.EmployeeRepository;
import com.uploadservice.employeebulkuploadservice.repository.FailedEmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeUploadControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private FailedEmployeeRepository failedEmployeeRepository;

    @BeforeEach
    void setUp() {
        failedEmployeeRepository.deleteAll();
        employeeRepository.deleteAll();
    }

    @Test
    void shouldUploadCsvAndReturnProcessedStats() throws Exception {
        employeeRepository.save(Employee.builder()
                .name("Existing User")
                .email("existing@company.com")
                .department("Finance")
                .salary(new BigDecimal("90000"))
                .build());

        String csvContent = "name,email,department,salary\n"
                + "John Doe,john@company.com,Engineering,70000\n"
                + "Invalid Email,wrong-email,Engineering,50000\n"
                + "Negative Salary,jane@company.com,HR,-10\n"
                + "Duplicate User,existing@company.com,Finance,80000\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "employees.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        MvcResult asyncResult = mockMvc.perform(multipart("/api/employees/upload").file(file))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(asyncResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(4))
                .andExpect(jsonPath("$.successfulRecords").value(1))
                .andExpect(jsonPath("$.failedRecords").value(3));

        assertThat(employeeRepository.count()).isEqualTo(2);
        assertThat(failedEmployeeRepository.count()).isEqualTo(3);
    }

    @Test
    void shouldDownloadFailedEmployeesAsCsv() throws Exception {
        String csvContent = "name,email,department,salary\n"
                + ",missing.name@company.com,Engineering,50000\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "employees.csv",
                "text/csv",
                csvContent.getBytes(StandardCharsets.UTF_8)
        );

        MvcResult uploadResult = mockMvc.perform(multipart("/api/employees/upload").file(file))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(uploadResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.failedRecords").value(1));

        mockMvc.perform(get("/api/employees/errors/download"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=failed-employees.csv"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.valueOf("text/csv")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("rowNumber,errorMessage,name,email,department,salary")));
    }
}

