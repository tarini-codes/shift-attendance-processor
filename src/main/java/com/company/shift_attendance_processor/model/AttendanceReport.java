package com.company.shift_attendance_processor.model;

import java.util.List;

public record AttendanceReport(
        List<DailyAttendance> compliant,
        List<DailyAttendance> nonCompliant,
        List<DailyAttendance> pending) {
}