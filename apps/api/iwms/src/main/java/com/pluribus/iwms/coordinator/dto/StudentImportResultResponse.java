package com.pluribus.iwms.coordinator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentImportResultResponse {

    private boolean success;
    private int totalRows;
    private int insertedCount;
    private int updatedCount;
    private int failedCount;
    private List<StudentImportErrorItem> errors;

    public static StudentImportResultResponse success(int total, int inserted, int updated) {
        return StudentImportResultResponse.builder()
                .success(true)
                .totalRows(total)
                .insertedCount(inserted)
                .updatedCount(updated)
                .failedCount(0)
                .errors(Collections.emptyList())
                .build();
    }

    public static StudentImportResultResponse failure(int total, List<StudentImportErrorItem> errors) {
        return StudentImportResultResponse.builder()
                .success(false)
                .totalRows(total)
                .insertedCount(0)
                .updatedCount(0)
                .failedCount(errors.size())
                .errors(errors)
                .build();
    }
}
