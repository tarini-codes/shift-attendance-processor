package com.company.shift_attendance_processor.controller;

import com.company.shift_attendance_processor.model.AttendanceReport;
import com.company.shift_attendance_processor.service.AttendanceService;
import com.company.shift_attendance_processor.service.ExcelReportService;
import com.company.shift_attendance_processor.service.PunchParserService;
import com.company.shift_attendance_processor.service.ReportService;
import com.company.shift_attendance_processor.service.ReportStore;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AttendanceController {

    private final PunchParserService parserService;
    private final AttendanceService attendanceService;
    private final ReportService reportService;
    private final ReportStore reportStore;
    private final ExcelReportService excelReportService;

    public AttendanceController(PunchParserService parserService,
                                AttendanceService attendanceService,
                                ReportService reportService,
                                ReportStore reportStore,
                                ExcelReportService excelReportService) {
        this.parserService = parserService;
        this.attendanceService = attendanceService;
        this.reportService = reportService;
        this.reportStore = reportStore;
        this.excelReportService = excelReportService;
    }

    @PostMapping("/process")
    public ResponseEntity<?> process(@RequestParam("file") MultipartFile file) {
        try {
            var punches = parserService.parse(file.getInputStream());
            var results = attendanceService.process(punches);
            AttendanceReport report = reportService.build(results);
            reportStore.save(report);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Could not read the file"));
        }
    }

    @GetMapping("/download")
    public ResponseEntity<?> download() {
        AttendanceReport report = reportStore.get();
        if (report == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Please process a file first"));
        }
        try {
            byte[] bytes = excelReportService.build(report);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance-report.xlsx")
                    .contentType(MediaType.parseMediaType(
                            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(bytes);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Could not create the Excel file"));
        }
    }
}