package com.uploadservice.employeebulkuploadservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDto {

    private Integer rowNumber;
    private String message;
    private String name;
    private String email;
    private String department;
    private BigDecimal salary;
}

