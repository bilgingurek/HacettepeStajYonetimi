package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Responsible only for reading an .xlsx file and mapping rows into StudentImportRow DTOs.
 * No validation logic, no DB access.
 */
@Service
public class ExcelStudentParser {

    private static final List<String> REQUIRED_HEADERS = List.of(
            "student_number",
            "first_name",
            "last_name",
            "email",
            "department",
            "class_year",
            "program_type",
            "mandatory_internship_eligibility_status"
    );

    public List<StudentImportRow> parse(MultipartFile file) {
        validateFile(file);

        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);

            if (sheet == null) {
                throw new IllegalArgumentException("Excel file contains no sheets");
            }

            Map<String, Integer> headerIndex = parseHeaders(sheet.getRow(0));

            List<StudentImportRow> rows = new ArrayList<>();
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isRowBlank(row)) {
                    continue;
                }
                rows.add(mapRow(row, headerIndex, i + 1));
            }

            return rows;

        } catch (IOException e) {
            throw new IllegalArgumentException("Could not read uploaded Excel file: " + e.getMessage());
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".xlsx")) {
            throw new IllegalArgumentException("Only .xlsx files are supported");
        }
    }

    private Map<String, Integer> parseHeaders(Row headerRow) {
        if (headerRow == null) {
            throw new IllegalArgumentException("Excel file has no header row");
        }

        Map<String, Integer> index = new HashMap<>();
        for (Cell cell : headerRow) {
            String header = getCellValue(cell).toLowerCase();
            if (!header.isBlank()) {
                index.put(header, cell.getColumnIndex());
            }
        }

        for (String required : REQUIRED_HEADERS) {
            if (!index.containsKey(required)) {
                throw new IllegalArgumentException("Missing required header column: '" + required + "'");
            }
        }

        return index;
    }

    private StudentImportRow mapRow(Row row, Map<String, Integer> headers, int rowNumber) {
        return StudentImportRow.builder()
                .rowNumber(rowNumber)
                .studentNumber(getStringAt(row, headers, "student_number"))
                .firstName(getStringAt(row, headers, "first_name"))
                .lastName(getStringAt(row, headers, "last_name"))
                .email(getStringAt(row, headers, "email"))
                .department(getStringAt(row, headers, "department"))
                .classYear(getStringAt(row, headers, "class_year"))
                .programType(getStringAt(row, headers, "program_type"))
                .mandatoryInternshipEligibilityStatus(
                        getStringAt(row, headers, "mandatory_internship_eligibility_status"))
                .build();
    }

    private String getStringAt(Row row, Map<String, Integer> headers, String header) {
        Integer colIndex = headers.get(header);
        if (colIndex == null) {
            return "";
        }
        Cell cell = row.getCell(colIndex);
        return getCellValue(cell);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double val = cell.getNumericCellValue();
                if (val == Math.floor(val) && !Double.isInfinite(val)) {
                    yield String.valueOf((long) val);
                }
                yield String.valueOf(val);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception ignored) {
                    yield String.valueOf((long) cell.getNumericCellValue());
                }
            }
            case BLANK, _NONE, ERROR -> "";
        };
    }

    private boolean isRowBlank(Row row) {
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                if (!getCellValue(cell).isBlank()) {
                    return false;
                }
            }
        }
        return true;
    }
}
