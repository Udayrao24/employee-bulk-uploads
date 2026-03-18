package com.uploadservice.employeebulkuploadservice.service;

import com.uploadservice.employeebulkuploadservice.dto.ErrorDto;
import com.uploadservice.employeebulkuploadservice.dto.ParsedEmployeeRecord;
import com.uploadservice.employeebulkuploadservice.dto.UploadResponseDto;
import com.uploadservice.employeebulkuploadservice.entity.Employee;
import com.uploadservice.employeebulkuploadservice.entity.FailedEmployee;
import com.uploadservice.employeebulkuploadservice.exception.InvalidFileException;
import com.uploadservice.employeebulkuploadservice.repository.EmployeeRepository;
import com.uploadservice.employeebulkuploadservice.repository.FailedEmployeeRepository;
import com.uploadservice.employeebulkuploadservice.util.EmployeeFileParser;
import com.uploadservice.employeebulkuploadservice.util.FailedEmployeeCsvUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeUploadServiceImpl implements EmployeeUploadService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private final EmployeeRepository employeeRepository;
    private final FailedEmployeeRepository failedEmployeeRepository;
    private final EmployeeFileParser employeeFileParser;
    private final FailedEmployeeCsvUtil failedEmployeeCsvUtil;

    @Async("uploadTaskExecutor")
    @Override
    public CompletableFuture<UploadResponseDto> processUpload(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        log.info("Started employee bulk upload for file: {}", fileName);

        if (file.isEmpty()) {
            throw new InvalidFileException("Uploaded file is empty.");
        }

        List<ParsedEmployeeRecord> parsedRecords = employeeFileParser.parse(file);
        List<Employee> validEmployees = new ArrayList<>();
        List<FailedEmployee> failedEmployees = new ArrayList<>();
        List<ErrorDto> errors = new ArrayList<>();
        Set<String> uploadedEmails = new HashSet<>();

        for (ParsedEmployeeRecord parsedRecord : parsedRecords) {
            List<String> validationErrors = validate(parsedRecord);
            BigDecimal salary = parseSalary(parsedRecord.getSalary());

            if (salary == null && parsedRecord.getSalary() != null && !parsedRecord.getSalary().trim().isEmpty()) {
                validationErrors.add("salary must be a valid number greater than 0");
            }

            if (validationErrors.isEmpty()) {
                String normalizedEmail = parsedRecord.getEmail().trim().toLowerCase();
                if (employeeRepository.existsByEmail(parsedRecord.getEmail().trim()) || uploadedEmails.contains(normalizedEmail)) {
                    validationErrors.add("email already exists");
                } else {
                    uploadedEmails.add(normalizedEmail);
                }
            }

            if (!validationErrors.isEmpty()) {
                String errorMessage = String.join("; ", validationErrors);
                log.warn("Validation failed at row {}: {}", parsedRecord.getRowNumber(), errorMessage);

                FailedEmployee failedEmployee = FailedEmployee.builder()
                        .rowNumber(parsedRecord.getRowNumber())
                        .errorMessage(errorMessage)
                        .name(parsedRecord.getName())
                        .email(parsedRecord.getEmail())
                        .department(parsedRecord.getDepartment())
                        .salary(salary)
                        .build();
                failedEmployees.add(failedEmployee);

                errors.add(ErrorDto.builder()
                        .rowNumber(parsedRecord.getRowNumber())
                        .message(errorMessage)
                        .name(parsedRecord.getName())
                        .email(parsedRecord.getEmail())
                        .department(parsedRecord.getDepartment())
                        .salary(salary)
                        .build());
                continue;
            }

            validEmployees.add(Employee.builder()
                    .name(parsedRecord.getName().trim())
                    .email(parsedRecord.getEmail().trim())
                    .department(parsedRecord.getDepartment().trim())
                    .salary(salary)
                    .build());
        }

        if (!validEmployees.isEmpty()) {
            employeeRepository.saveAll(validEmployees);
        }
        if (!failedEmployees.isEmpty()) {
            failedEmployeeRepository.saveAll(failedEmployees);
        }

        UploadResponseDto response = UploadResponseDto.builder()
                .totalRecords(parsedRecords.size())
                .successfulRecords(validEmployees.size())
                .failedRecords(failedEmployees.size())
                .errors(errors)
                .build();

        log.info("Completed employee bulk upload for file: {}. total={}, success={}, failed={}",
                fileName,
                response.getTotalRecords(),
                response.getSuccessfulRecords(),
                response.getFailedRecords());

        return CompletableFuture.completedFuture(response);
    }

    @Override
    public byte[] downloadFailedEmployeeCsv() {
        log.info("Started failed employee CSV generation");
        List<FailedEmployee> failedEmployees = failedEmployeeRepository.findAllByOrderByRowNumberAsc();
        byte[] csvBytes = failedEmployeeCsvUtil.toCsv(failedEmployees);
        log.info("Completed failed employee CSV generation with {} records", failedEmployees.size());
        return csvBytes;
    }

    private List<String> validate(ParsedEmployeeRecord parsedRecord) {
        List<String> errors = new ArrayList<>();

        if (parsedRecord.getName() == null || parsedRecord.getName().trim().isEmpty()) {
            errors.add("name must not be empty");
        }

        if (parsedRecord.getEmail() == null || parsedRecord.getEmail().trim().isEmpty()) {
            errors.add("email must not be empty");
        } else if (!EMAIL_PATTERN.matcher(parsedRecord.getEmail().trim()).matches()) {
            errors.add("email format is invalid");
        }

        if (parsedRecord.getDepartment() == null || parsedRecord.getDepartment().trim().isEmpty()) {
            errors.add("department must not be empty");
        }

        if (parsedRecord.getSalary() == null || parsedRecord.getSalary().trim().isEmpty()) {
            errors.add("salary must not be empty");
        }

        return errors;
    }

    private BigDecimal parseSalary(String salaryValue) {
        if (salaryValue == null || salaryValue.trim().isEmpty()) {
            return null;
        }

        try {
            BigDecimal salary = new BigDecimal(salaryValue.trim());
            return salary.compareTo(BigDecimal.ZERO) > 0 ? salary : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}


