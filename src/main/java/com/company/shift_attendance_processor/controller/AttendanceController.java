package com.company.shift_attendance_processor.controller;

import com.company.shift_attendance_processor.model.AttendanceReport;
import com.company.shift_attendance_processor.service.AttendanceService;
import com.company.shift_attendance_processor.service.PunchParserService;
import com.company.shift_attendance_processor.service.ReportService;
import org.springframework.http.ResponseEntity;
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

    public AttendanceController(PunchParserService parserService,
                                AttendanceService attendanceService,
                                ReportService reportService) {
        this.parserService = parserService;
        this.attendanceService = attendanceService;
        this.reportService = reportService;
    }

    @PostMapping("/process")
    public ResponseEntity<?> process(@RequestParam("file") MultipartFile file) {
        try {
            var punches = parserService.parse(file.getInputStream());
            var results = attendanceService.process(punches);
            AttendanceReport report = reportService.build(results);
            return ResponseEntity.ok(report);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Could not read the file"));
        }
    }
}