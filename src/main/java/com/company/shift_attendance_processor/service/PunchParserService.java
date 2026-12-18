package com.company.shift_attendance_processor.service;

import com.company.shift_attendance_processor.model.PunchRecord;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class PunchParserService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<PunchRecord> parse(InputStream inputStream) throws IOException {
        List<PunchRecord> records = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

        String line = reader.readLine();
        if (line == null) {
            throw new IllegalArgumentException("The file is empty");
        }

        int lineNumber = 1;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Line " + lineNumber + ": expected 3 columns");
            }

            try {
                LocalDateTime time = LocalDateTime.parse(parts[2].trim(), FORMAT);
                records.add(new PunchRecord(parts[0].trim(), parts[1].trim(), time));
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Line " + lineNumber + ": wrong date-time format");
            }
        }
        return records;
    }
}