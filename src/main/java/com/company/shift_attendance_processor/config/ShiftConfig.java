package com.company.shift_attendance_processor.config;

import com.company.shift_attendance_processor.model.Shift;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

@Component
public class ShiftConfig {

    private final List<Shift> shifts = List.of(
            new Shift("S1", LocalTime.of(6, 0), LocalTime.of(12, 30)),
            new Shift("S2", LocalTime.of(9, 0), LocalTime.of(15, 30)),
            new Shift("S3", LocalTime.of(12, 30), LocalTime.of(19, 0)),
            new Shift("S4", LocalTime.of(15, 30), LocalTime.of(22, 0))
    );

    public List<Shift> getShifts() {
        return shifts;
    }

    public int getGraceMinutes() {
        return 15;
    }
}