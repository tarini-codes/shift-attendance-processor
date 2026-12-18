package com.company.shift_attendance_processor.model;

import java.time.LocalTime;

public record Shift(String name, LocalTime start, LocalTime end) {
}