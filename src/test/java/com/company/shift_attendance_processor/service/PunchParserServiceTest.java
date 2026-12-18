package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.model.PunchRecord;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PunchParserServiceTest {

    @Test
    void parsesSampleFile() throws Exception {
        PunchParserService service = new PunchParserService();
        try (InputStream in = getClass().getResourceAsStream("/sample-punches.csv")) {
            List<PunchRecord> records = service.parse(in);
            assertEquals(25, records.size());
            assertEquals("P001", records.get(0).punchId());
        }
    }
}