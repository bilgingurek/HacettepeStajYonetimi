package com.pluribus.iwms.coordinator.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StudentImportErrorItem {

    private int rowNumber;
    private String field;
    private String message;
}
