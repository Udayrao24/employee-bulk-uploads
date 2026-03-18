package com.uploadservice.employeebulkuploadservice.util;

import com.uploadservice.employeebulkuploadservice.dto.ParsedEmployeeRecord;
import com.uploadservice.employeebulkuploadservice.exception.FileProcessingException;
import com.uploadservice.employeebulkuploadservice.exception.InvalidFileException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Slf4j
@Component
public class EmployeeFileParser {

    private static final Set<String> EXPECTED_HEADERS = Set.of("name", "email", "department", "salary");

    public List<ParsedEmployeeRecord> parse(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new InvalidFileException("Uploaded file name is missing.");
        }

        String lowerFileName = filename.toLowerCase(Locale.ROOT);
        if (lowerFileName.endsWith(".csv")) {
            return parseCsv(file);
        }
        if (lowerFileName.endsWith(".xlsx")) {
            return parseExcel(file);
        }

        throw new InvalidFileException("Unsupported file type. Only .csv and .xlsx are supported.");
    }

    private List<ParsedEmployeeRecord> parseCsv(MultipartFile file) {
        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreEmptyLines(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            validateHeaders(parser.getHeaderMap().keySet());
            List<ParsedEmployeeRecord> records = new ArrayList<>();
            for (CSVRecord record : parser) {
                records.add(ParsedEmployeeRecord.builder()
                        .rowNumber((int) record.getRecordNumber() + 1)
                        .name(record.get("name"))
                        .email(record.get("email"))
                        .department(record.get("department"))
                        .salary(record.get("salary"))
                        .build());
            }
            return records;
        } catch (IOException ex) {
            throw new FileProcessingException("Unable to parse CSV file.", ex);
        } catch (IllegalArgumentException ex) {
            throw new InvalidFileException("CSV file must contain headers: name,email,department,salary");
        }
    }

    private List<ParsedEmployeeRecord> parseExcel(MultipartFile file) {
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new InvalidFileException("Excel file is empty.");
            }

            validateExcelHeaders(headerRow);
            DataFormatter formatter = new DataFormatter();
            List<ParsedEmployeeRecord> records = new ArrayList<>();

            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row dataRow = sheet.getRow(rowIndex);
                if (dataRow == null || isBlankRow(dataRow)) {
                    continue;
                }

                records.add(ParsedEmployeeRecord.builder()
                        .rowNumber(rowIndex + 1)
                        .name(formatter.formatCellValue(dataRow.getCell(0)))
                        .email(formatter.formatCellValue(dataRow.getCell(1)))
                        .department(formatter.formatCellValue(dataRow.getCell(2)))
                        .salary(formatter.formatCellValue(dataRow.getCell(3)))
                        .build());
            }
            return records;
        } catch (IOException ex) {
            throw new FileProcessingException("Unable to parse Excel file.", ex);
        }
    }

    private void validateHeaders(Set<String> headers) {
        Set<String> normalizedHeaders = headers.stream()
                .map(h -> h == null ? "" : h.trim().toLowerCase(Locale.ROOT))
                .collect(java.util.stream.Collectors.toSet());

        if (!normalizedHeaders.containsAll(EXPECTED_HEADERS)) {
            throw new InvalidFileException("CSV file must contain headers: name,email,department,salary");
        }
    }

    private void validateExcelHeaders(Row headerRow) {
        DataFormatter formatter = new DataFormatter();
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            headers.add(formatter.formatCellValue(headerRow.getCell(i)).trim().toLowerCase(Locale.ROOT));
        }
        if (!headers.containsAll(EXPECTED_HEADERS)) {
            throw new InvalidFileException("Excel file must contain headers: name,email,department,salary");
        }
    }

    private boolean isBlankRow(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != org.apache.poi.ss.usermodel.CellType.BLANK
                    && !new DataFormatter().formatCellValue(cell).isBlank()) {
                return false;
            }
        }
        return true;
    }
}

