package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.config.ShiftConfig;
import com.company.shift_attendance_processor.model.DailyAttendance;
import com.company.shift_attendance_processor.model.DailyAttendance.Status;
import com.company.shift_attendance_processor.model.PunchRecord;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttendanceServiceTest {

    private final AttendanceService service = new AttendanceService(new ShiftConfig());

    private DailyAttendance run(String... times) {
        List<PunchRecord> punches = new ArrayList<>();
        for (String time : times) {
            punches.add(new PunchRecord("X1", "Test Employee", LocalDateTime.parse("2026-12-18T" + time)));
        }
        return service.process(punches).get(0);
    }

    @Test
    void t1_onTimeIsCompliant() {
        assertEquals(Status.COMPLIANT, run("09:00:00", "15:30:00").status());
    }

    @Test
    void t2_insideGraceIsCompliant() {
        assertEquals(Status.COMPLIANT, run("09:15:00", "15:15:00").status());
    }

    @Test
    void t3_oneSecondAfterGraceIsLate() {
        DailyAttendance result = run("09:15:01", "15:30:00");
        assertTrue(result.late());
        assertEquals(Status.NON_COMPLIANT, result.status());
    }

    @Test
    void t4_oneSecondBeforeGraceIsEarly() {
        DailyAttendance result = run("09:00:00", "15:14:59");
        assertTrue(result.early());
        assertTrue(result.halfDay());
    }

    @Test
    void t5_leavingAtNoonIsHalfDay() {
        DailyAttendance result = run("09:00:00", "12:00:00");
        assertTrue(result.halfDay());
        assertFalse(result.late());
    }

    @Test
    void t6_firstInAndLastOutAreUsed() {
        DailyAttendance result = run("09:02:10", "09:05:20", "09:10:05", "15:31:00", "15:35:40");
        assertEquals(Status.COMPLIANT, result.status());
        assertEquals(LocalDateTime.parse("2026-12-18T09:02:10"), result.inTime());
        assertEquals(LocalDateTime.parse("2026-12-18T15:35:40"), result.outTime());
    }

    @Test
    void t7_onlyPunchNearShiftStartMeansOutMissing() {
        DailyAttendance result = run("09:00:00");
        assertEquals(Status.PENDING, result.status());
        assertEquals("OUT missing", result.pendingReason());
    }

    @Test
    void t8_onlyPunchNearShiftEndMeansInMissing() {
        DailyAttendance result = run("19:00:00");
        assertEquals(Status.PENDING, result.status());
        assertEquals("IN missing", result.pendingReason());
    }

    @Test
    void sampleFileGivesExpectedCounts() throws Exception {
        PunchParserService parser = new PunchParserService();
        List<DailyAttendance> results;
        try (InputStream in = getClass().getResourceAsStream("/sample-punches.csv")) {
            results = service.process(parser.parse(in));
        }
        assertEquals(12, results.size());
        assertEquals(5, results.stream().filter(r -> r.status() == Status.COMPLIANT).count());
        assertEquals(5, results.stream().filter(r -> r.status() == Status.NON_COMPLIANT).count());
        assertEquals(2, results.stream().filter(r -> r.status() == Status.PENDING).count());
    }
}