package com.uploadservice.employeebulkuploadservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadResponseDto {

    private int totalRecords;
    private int successfulRecords;
    private int failedRecords;
    private List<ErrorDto> errors;
}

