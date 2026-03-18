package com.uploadservice.employeebulkuploadservice.util;

import com.uploadservice.employeebulkuploadservice.entity.FailedEmployee;
import com.uploadservice.employeebulkuploadservice.exception.FileProcessingException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class    FailedEmployeeCsvUtil {

    public byte[] toCsv(List<FailedEmployee> failedEmployees) {
        try (StringWriter writer = new StringWriter();
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT.builder()
                     .setHeader("rowNumber", "errorMessage", "name", "email", "department", "salary")
                     .build())) {

            for (FailedEmployee failedEmployee : failedEmployees) {
                csvPrinter.printRecord(
                        failedEmployee.getRowNumber(),
                        failedEmployee.getErrorMessage(),
                        failedEmployee.getName(),
                        failedEmployee.getEmail(),
                        failedEmployee.getDepartment(),
                        failedEmployee.getSalary()
                );
            }
            csvPrinter.flush();
            return writer.toString().getBytes(StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new FileProcessingException("Unable to generate failed employee CSV.", ex);
        }
    }
}


