package com.company.shift_attendance_processor.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public record DailyAttendance(
        String punchId,
        String employeeName,
        LocalDate date,
        String shiftName,
        LocalDateTime inTime,
        LocalDateTime outTime,
        boolean late,
        boolean early,
        boolean halfDay,
        String pendingReason) {

    public enum Status {
        COMPLIANT, NON_COMPLIANT, PENDING
    }

    public Status status() {
        if (pendingReason != null) {
            return Status.PENDING;
        }
        if (late || early || halfDay) {
            return Status.NON_COMPLIANT;
        }
        return Status.COMPLIANT;
    }

    public List<String> reasons() {
        List<String> reasons = new ArrayList<>();
        if (late) {
            reasons.add("Late");
        }
        if (halfDay) {
            reasons.add("Half Day");
        }
        if (early) {
            reasons.add("Early");
        }
        return reasons;
    }
}