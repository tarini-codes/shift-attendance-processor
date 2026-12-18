package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.config.ShiftConfig;
import com.company.shift_attendance_processor.model.DailyAttendance;
import com.company.shift_attendance_processor.model.PunchRecord;
import com.company.shift_attendance_processor.model.Shift;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private final ShiftConfig shiftConfig;

    public AttendanceService(ShiftConfig shiftConfig) {
        this.shiftConfig = shiftConfig;
    }

    public List<DailyAttendance> process(List<PunchRecord> punches) {
        Map<String, List<PunchRecord>> grouped = new LinkedHashMap<>();
        for (PunchRecord punch : punches) {
            String key = punch.punchId() + "|" + punch.timestamp().toLocalDate();
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(punch);
        }

        List<DailyAttendance> results = new ArrayList<>();
        for (List<PunchRecord> group : grouped.values()) {
            group.sort(Comparator.comparing(PunchRecord::timestamp));
            results.add(evaluate(group));
        }
        return results;
    }

    private DailyAttendance evaluate(List<PunchRecord> group) {
        PunchRecord first = group.get(0);
        PunchRecord last = group.get(group.size() - 1);

        if (group.size() == 1) {
            return evaluateSinglePunch(first);
        }

        LocalTime inTime = first.timestamp().toLocalTime();
        LocalTime outTime = last.timestamp().toLocalTime();
        Shift shift = nearestByStart(inTime);
        int grace = shiftConfig.getGraceMinutes();

        boolean late = inTime.isAfter(shift.start().plusMinutes(grace));
        boolean early = outTime.isBefore(shift.end().minusMinutes(grace));
        boolean halfDay = early;

        return new DailyAttendance(first.punchId(), first.employeeName(),
                first.timestamp().toLocalDate(), shift.name(),
                first.timestamp(), last.timestamp(),
                late, early, halfDay, null);
    }

    private DailyAttendance evaluateSinglePunch(PunchRecord punch) {
        LocalTime time = punch.timestamp().toLocalTime();
        Shift startShift = nearestByStart(time);
        Shift endShift = nearestByEnd(time);

        long startGap = Math.abs(ChronoUnit.SECONDS.between(time, startShift.start()));
        long endGap = Math.abs(ChronoUnit.SECONDS.between(time, endShift.end()));

        if (startGap <= endGap) {
            return new DailyAttendance(punch.punchId(), punch.employeeName(),
                    punch.timestamp().toLocalDate(), startShift.name(),
                    punch.timestamp(), null,
                    false, false, false, "OUT missing");
        }
        return new DailyAttendance(punch.punchId(), punch.employeeName(),
                punch.timestamp().toLocalDate(), endShift.name(),
                null, punch.timestamp(),
                false, false, false, "IN missing");
    }

    private Shift nearestByStart(LocalTime time) {
        return shiftConfig.getShifts().stream()
                .min(Comparator.comparingLong((Shift s) -> Math.abs(ChronoUnit.SECONDS.between(time, s.start()))))
                .orElseThrow();
    }

    private Shift nearestByEnd(LocalTime time) {
        return shiftConfig.getShifts().stream()
                .min(Comparator.comparingLong((Shift s) -> Math.abs(ChronoUnit.SECONDS.between(time, s.end()))))
                .orElseThrow();
    }
}