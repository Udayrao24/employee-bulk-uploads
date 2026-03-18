package com.uploadservice.employeebulkuploadservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParsedEmployeeRecord {

    private Integer rowNumber;
    private String name;
    private String email;
    private String department;
    private String salary;
}

