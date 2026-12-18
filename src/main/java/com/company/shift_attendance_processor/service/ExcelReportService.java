package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.model.AttendanceReport;
import com.company.shift_attendance_processor.model.DailyAttendance;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

@Service
public class ExcelReportService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    public byte[] build(AttendanceReport report) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle header = workbook.createCellStyle();
            Font bold = workbook.createFont();
            bold.setBold(true);
            header.setFont(bold);

            writeSheet(workbook, header, "Compliant",
                    List.of("Name", "Punch ID", "Date", "Shift"),
                    report.compliant(),
                    r -> List.of(r.employeeName(), r.punchId(), r.date().toString(), r.shiftName()));

            writeSheet(workbook, header, "Non-Compliant",
                    List.of("Name", "Punch ID", "Date", "IN", "OUT", "Reason"),
                    report.nonCompliant(),
                    r -> List.of(r.employeeName(), r.punchId(), r.date().toString(),
                            time(r.inTime()), time(r.outTime()), String.join(", ", r.reasons())));

            writeSheet(workbook, header, "Pending",
                    List.of("Name", "Punch ID", "Date", "IN", "OUT", "Pending"),
                    report.pending(),
                    r -> List.of(r.employeeName(), r.punchId(), r.date().toString(),
                            time(r.inTime()), time(r.outTime()), r.pendingReason()));

            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void writeSheet(Workbook workbook, CellStyle header, String name, List<String> columns,
                            List<DailyAttendance> rows, Function<DailyAttendance, List<String>> mapper) {
        Sheet sheet = workbook.createSheet(name);

        Row head = sheet.createRow(0);
        for (int i = 0; i < columns.size(); i++) {
            head.createCell(i).setCellValue(columns.get(i));
            head.getCell(i).setCellStyle(header);
        }

        int rowIndex = 1;
        for (DailyAttendance record : rows) {
            Row row = sheet.createRow(rowIndex++);
            List<String> values = mapper.apply(record);
            for (int i = 0; i < values.size(); i++) {
                row.createCell(i).setCellValue(values.get(i));
            }
        }

        for (int i = 0; i < columns.size(); i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private String time(LocalDateTime value) {
        return value == null ? "-" : value.format(TIME);
    }
}