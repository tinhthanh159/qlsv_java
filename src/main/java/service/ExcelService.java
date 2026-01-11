package service;

import model.CourseClass;
import model.Grade;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExcelService {

    public byte[] exportGrades(CourseClass courseClass, List<Map<String, Object>> studentGrades) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Grades");

            // Header
            Row headerRow = sheet.createRow(0);
            String[] columns = { "Mã SV", "Họ Tên", "Chuyên Cần (10%)", "Giữa Kỳ (30%)", "Cuối Kỳ (60%)", "Tổng Kết",
                    "GPA", "Điểm Chữ", "Trạng Thái" };

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data
            int rowIdx = 1;
            for (Map<String, Object> data : studentGrades) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue((String) data.get("studentCode"));
                row.createCell(1).setCellValue((String) data.get("studentName"));

                setNumericCell(row, 2, data.get("attendanceScore"));
                setNumericCell(row, 3, data.get("midtermScore"));
                setNumericCell(row, 4, data.get("finalScore"));
                setNumericCell(row, 5, data.get("totalScore"));
                setNumericCell(row, 6, data.get("gpa"));

                row.createCell(7).setCellValue((String) data.getOrDefault("letterGrade", ""));
                row.createCell(8).setCellValue((String) data.getOrDefault("status", ""));
            }

            // Auto size columns
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void setNumericCell(Row row, int colIndex, Object value) {
        Cell cell = row.createCell(colIndex);
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        }
    }

    public List<Grade> parseGrades(InputStream inputStream, long classId, Map<String, Long> studentCodeToIdMap)
            throws IOException {
        List<Grade> grades = new ArrayList<>();

        try (Workbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getSheetAt(0);

            // Skip header
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null)
                    continue;

                String studentCode = getCellValueAsString(row.getCell(0));
                if (studentCode == null || studentCode.trim().isEmpty())
                    continue;

                Long studentId = studentCodeToIdMap.get(studentCode);
                if (studentId == null)
                    continue; // Skip unknown students

                Grade grade = new Grade();
                grade.setCourseClassId(classId);
                grade.setStudentId(studentId);

                grade.setAttendanceScore(getCellValueAsDouble(row.getCell(2)));
                grade.setMidtermScore(getCellValueAsDouble(row.getCell(3)));
                grade.setFinalScore(getCellValueAsDouble(row.getCell(4)));

                // Note: We only read raw inputs.
                // Total, GPA, Status will be recalculated by the Controller/Service logic upon
                // saving.

                grades.add(grade);
            }
        }
        return grades;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null)
            return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            default:
                return "";
        }
    }

    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null)
            return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        try {
            String val = cell.getStringCellValue();
            if (val == null || val.trim().isEmpty())
                return null;
            return Double.parseDouble(val);
        } catch (Exception e) {
            return null;
        }
    }
}
