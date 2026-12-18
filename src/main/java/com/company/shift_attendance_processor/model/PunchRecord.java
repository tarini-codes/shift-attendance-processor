package com.company.shift_attendance_processor.model;

import java.time.LocalDateTime;

public record PunchRecord(String punchId, String employeeName, LocalDateTime timestamp) {
}