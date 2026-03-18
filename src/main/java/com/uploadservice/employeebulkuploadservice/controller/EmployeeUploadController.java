package com.uploadservice.employeebulkuploadservice.controller;

import com.uploadservice.employeebulkuploadservice.dto.UploadResponseDto;
import com.uploadservice.employeebulkuploadservice.service.EmployeeUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeUploadController {

    private final EmployeeUploadService employeeUploadService;

    @PostMapping("/upload")
    public CompletableFuture<ResponseEntity<UploadResponseDto>> uploadEmployees(@RequestParam("file") MultipartFile file) {
        log.info("Received upload request for file: {}", file.getOriginalFilename());
        return employeeUploadService.processUpload(file)
                .thenApply(ResponseEntity::ok);
    }

    @GetMapping("/errors/download")
    public ResponseEntity<ByteArrayResource> downloadFailedEmployees() {
        log.info("Received request to download failed employee records");
        byte[] csvBytes = employeeUploadService.downloadFailedEmployeeCsv();
        ByteArrayResource resource = new ByteArrayResource(csvBytes);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=failed-employees.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .contentLength(csvBytes.length)
                .body(resource);
    }
}

