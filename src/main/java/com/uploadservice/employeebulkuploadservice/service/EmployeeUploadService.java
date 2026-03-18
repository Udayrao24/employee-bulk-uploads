package com.uploadservice.employeebulkuploadservice.service;

import com.uploadservice.employeebulkuploadservice.dto.UploadResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

public interface EmployeeUploadService {

    CompletableFuture<UploadResponseDto> processUpload(MultipartFile file);

    byte[] downloadFailedEmployeeCsv();
}

