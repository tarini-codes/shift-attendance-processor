package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.model.AttendanceReport;
import com.company.shift_attendance_processor.model.DailyAttendance;
import com.company.shift_attendance_processor.model.DailyAttendance.Status;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportService {

    public AttendanceReport build(List<DailyAttendance> results) {
        return new AttendanceReport(
                filter(results, Status.COMPLIANT),
                filter(results, Status.NON_COMPLIANT),
                filter(results, Status.PENDING));
    }

    private List<DailyAttendance> filter(List<DailyAttendance> results, Status status) {
        return results.stream().filter(r -> r.status() == status).toList();
    }
}