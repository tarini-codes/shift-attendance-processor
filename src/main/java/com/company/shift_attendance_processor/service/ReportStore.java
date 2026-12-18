package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.model.AttendanceReport;
import org.springframework.stereotype.Component;

@Component
public class ReportStore {

    private volatile AttendanceReport latest;

    public void save(AttendanceReport report) {
        this.latest = report;
    }

    public AttendanceReport get() {
        return latest;
    }
}