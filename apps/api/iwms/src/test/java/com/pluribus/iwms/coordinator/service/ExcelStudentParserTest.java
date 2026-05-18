package com.pluribus.iwms.coordinator.service;

import com.pluribus.iwms.coordinator.dto.StudentImportRow;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.FormulaError;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class ExcelStudentParserTest {

    private static final String XLSX_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final String[] REQUIRED_HEADERS = {
            "student_number",
            "first_name",
            "last_name",
            "email",
            "department",
            "class_year",
            "program_type",
            "mandatory_internship_eligibility_status"
    };

    private final ExcelStudentParser parser = new ExcelStudentParser();

    @Test
    void parse_whenWorkbookIsValid_mapsRowsAndSkipsBlankRows() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("students");
            createRequiredHeaders(sheet);

            Row firstDataRow = sheet.createRow(1);
            firstDataRow.createCell(0).setCellValue(220001001D);
            firstDataRow.createCell(1).setCellValue("  Ali  ");
            firstDataRow.createCell(2).setCellValue(true);

            Cell stringFormulaCell = firstDataRow.createCell(3);
            stringFormulaCell.setCellFormula("\"ali@example.com\"");

            firstDataRow.createCell(4).setCellValue(2.5D);
            firstDataRow.createCell(5).setCellValue(3D);
            firstDataRow.createCell(6).setCellValue(false);

            Cell numericFormulaCell = firstDataRow.createCell(7);
            numericFormulaCell.setCellFormula("1+2");

            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            evaluator.evaluateFormulaCell(stringFormulaCell);
            evaluator.evaluateFormulaCell(numericFormulaCell);

            // Row index 2 intentionally missing: covers row == null skip branch.

            Row blankRow = sheet.createRow(3);
            blankRow.createCell(0, CellType.BLANK);
            blankRow.createCell(1).setCellValue("   ");

            Row rowWithBlankNullAndErrorCells = sheet.createRow(4);
            rowWithBlankNullAndErrorCells.createCell(0, CellType.BLANK);
            // first_name cell intentionally missing: covers null cell branch.
            rowWithBlankNullAndErrorCells.createCell(2).setCellValue("Yilmaz");
            rowWithBlankNullAndErrorCells
                    .createCell(3, CellType.ERROR)
                    .setCellErrorValue(FormulaError.DIV0.getCode());

            MockMultipartFile file = toMultipartFile(workbook, "students.XLSX");

            var rows = parser.parse(file);

            assertThat(rows).hasSize(2);

            StudentImportRow first = rows.get(0);
            assertThat(first.getRowNumber()).isEqualTo(2);
            assertThat(first.getStudentNumber()).isEqualTo("220001001");
            assertThat(first.getFirstName()).isEqualTo("Ali");
            assertThat(first.getLastName()).isEqualTo("true");
            assertThat(first.getEmail()).isEqualTo("ali@example.com");
            assertThat(first.getDepartment()).isEqualTo("2.5");
            assertThat(first.getClassYear()).isEqualTo("3");
            assertThat(first.getProgramType()).isEqualTo("false");
            assertThat(first.getMandatoryInternshipEligibilityStatus()).isEqualTo("3");

            StudentImportRow second = rows.get(1);
            assertThat(second.getRowNumber()).isEqualTo(5);
            assertThat(second.getStudentNumber()).isEmpty();
            assertThat(second.getFirstName()).isEmpty();
            assertThat(second.getLastName()).isEqualTo("Yilmaz");
            assertThat(second.getEmail()).isEmpty();
        }
    }

    @Test
    void parse_whenWorkbookOnlyHasHeaders_returnsEmptyList() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("students");
            createRequiredHeaders(sheet);

            MockMultipartFile file = toMultipartFile(workbook, "students.xlsx");

            assertThat(parser.parse(file)).isEmpty();
        }
    }

    @Test
    void parse_whenFileIsNull_throwsException() {
        assertThatThrownBy(() -> parser.parse(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Uploaded file is empty");
    }

    @Test
    void parse_whenFileIsEmpty_throwsException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.xlsx",
                XLSX_CONTENT_TYPE,
                new byte[0]
        );

        assertThatThrownBy(() -> parser.parse(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Uploaded file is empty");
    }

    @Test
    void parse_whenOriginalFilenameIsNull_throwsException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                null,
                XLSX_CONTENT_TYPE,
                new byte[]{1}
        );

        assertThatThrownBy(() -> parser.parse(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only .xlsx files are supported");
    }

    @Test
    void parse_whenFileExtensionIsNotXlsx_throwsException() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "students.xls",
                XLSX_CONTENT_TYPE,
                new byte[]{1}
        );

        assertThatThrownBy(() -> parser.parse(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Only .xlsx files are supported");
    }

    @Test
    void parse_whenInputStreamCannotBeRead_wrapsIOException() throws Exception {
        MultipartFile file = mock(MultipartFile.class);

        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("students.xlsx");
        when(file.getInputStream()).thenThrow(new IOException("boom"));

        assertThatThrownBy(() -> parser.parse(file))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Could not read uploaded Excel file: boom");
    }

    @Test
    void parse_whenWorkbookFactoryReturnsNullSheet_throwsException() throws Exception {
        MultipartFile file = new MockMultipartFile(
                "file",
                "students.xlsx",
                XLSX_CONTENT_TYPE,
                new byte[]{1}
        );

        Workbook workbook = mock(Workbook.class);
        when(workbook.getSheetAt(0)).thenReturn(null);

        try (MockedStatic<WorkbookFactory> mockedFactory = mockStatic(WorkbookFactory.class)) {
            mockedFactory
                    .when(() -> WorkbookFactory.create(any(InputStream.class)))
                    .thenReturn(workbook);

            assertThatThrownBy(() -> parser.parse(file))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Excel file contains no sheets");
        }
    }

    @Test
    void parse_whenHeaderRowIsMissing_throwsException() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            workbook.createSheet("students");

            MockMultipartFile file = toMultipartFile(workbook, "students.xlsx");

            assertThatThrownBy(() -> parser.parse(file))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Excel file has no header row");
        }
    }

    @Test
    void parse_whenRequiredHeaderIsMissing_throwsException() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("students");
            Row header = sheet.createRow(0);

            for (int i = 0; i < REQUIRED_HEADERS.length - 1; i++) {
                header.createCell(i).setCellValue(REQUIRED_HEADERS[i]);
            }

            MockMultipartFile file = toMultipartFile(workbook, "students.xlsx");

            assertThatThrownBy(() -> parser.parse(file))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Missing required header column: 'mandatory_internship_eligibility_status'");
        }
    }

    @Test
    void privateDefensiveBranches_areCoveredForStrictCoverage() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Row row = workbook.createSheet("students").createRow(0);

            assertThat(invokeGetStringAt(row, Map.of(), "unknown_header")).isEmpty();
        }

        Cell infiniteNumericCell = mock(Cell.class);
        when(infiniteNumericCell.getCellType()).thenReturn(CellType.NUMERIC);
        when(infiniteNumericCell.getNumericCellValue()).thenReturn(Double.POSITIVE_INFINITY);

        assertThat(invokeGetCellValue(infiniteNumericCell)).isEqualTo("Infinity");

        Cell noneCell = mock(Cell.class);
        when(noneCell.getCellType()).thenReturn(CellType._NONE);

        assertThat(invokeGetCellValue(noneCell)).isEmpty();

        Row rowReturningNullCell = mock(Row.class);
        when(rowReturningNullCell.iterator())
                .thenReturn(Collections.singletonList((Cell) null).iterator());

        assertThat(invokeIsRowBlank(rowReturningNullCell)).isTrue();
    }

    private static void createRequiredHeaders(Sheet sheet) {
        Row header = sheet.createRow(0);

        for (int i = 0; i < REQUIRED_HEADERS.length; i++) {
            // Uppercase first header covers case-insensitive header parsing.
            String value = i == 0 ? REQUIRED_HEADERS[i].toUpperCase() : REQUIRED_HEADERS[i];
            header.createCell(i).setCellValue(value);
        }

        // Blank extra header covers ignored blank header branch.
        header.createCell(REQUIRED_HEADERS.length).setCellValue("   ");
    }

    private static MockMultipartFile toMultipartFile(Workbook workbook, String originalFilename)
            throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);

        return new MockMultipartFile(
                "file",
                originalFilename,
                XLSX_CONTENT_TYPE,
                outputStream.toByteArray()
        );
    }

    private String invokeGetStringAt(Row row, Map<String, Integer> headers, String header)
            throws Exception {
        Method method = ExcelStudentParser.class.getDeclaredMethod(
                "getStringAt",
                Row.class,
                Map.class,
                String.class
        );
        method.setAccessible(true);

        return (String) method.invoke(parser, row, headers, header);
    }

    private String invokeGetCellValue(Cell cell) throws Exception {
        Method method = ExcelStudentParser.class.getDeclaredMethod("getCellValue", Cell.class);
        method.setAccessible(true);

        return (String) method.invoke(parser, cell);
    }

    private boolean invokeIsRowBlank(Row row) throws Exception {
        Method method = ExcelStudentParser.class.getDeclaredMethod("isRowBlank", Row.class);
        method.setAccessible(true);

        return (boolean) method.invoke(parser, row);
    }
}