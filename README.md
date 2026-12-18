# shift-attendance-processor

Spring Boot demo that processes employee punch data with shift and 15-minute grace rules.

This is a logic demo, not a production system. Data is kept in memory and there is no database.

## What it does

1. Upload a CSV of punch records.
2. Punches are grouped by employee and date. The first punch is IN and the last punch is OUT.
3. The shift is detected from the IN time (nearest shift start).
4. Rules are applied and employees are split into three lists:
    - **Compliant**: both punches present, no flags
    - **Non-Compliant**: Late, Early or Half Day
    - **Pending**: only one punch (IN or OUT is missing)
5. The report is shown on a web page and can be downloaded as an Excel file with three sheets.

## Rules

| Check | Condition |
|---|---|
| Late | IN is later than shift start + 15 minutes (09:15:01 is late, 09:15:00 is fine) |
| Early | OUT is earlier than shift end - 15 minutes (15:14:59 is early, 15:15:00 is fine) |
| Half Day | Every Early case is also marked Half Day (Half Day is listed first) |
| Pending | Only one punch in the day. Near a shift start means OUT is missing, near a shift end means IN is missing |

Default shifts (configurable in `ShiftConfig`): S1 06:00-12:30, S2 09:00-15:30, S3 12:30-19:00, S4 15:30-22:00.

## CSV format

```csv
punch_id,employee_name,punch_datetime
P001,Ravi Kumar,2026-12-18 09:00:00
P001,Ravi Kumar,2026-12-18 15:30:00
```

A sample file is in `src/main/resources/sample-punches.csv`.

## Run it

Requirements: Java 21 and Maven (or the included `mvnw`).

```bash
git clone https://github.com/tarini-codes/shift-attendance-processor.git
cd shift-attendance-processor
./mvnw spring-boot:run
```

Open http://localhost:8080, choose the sample CSV and click **Process**. Use **Download Excel** to get the report.

For the sample file the result is 5 Compliant, 5 Non-Compliant and 2 Pending.

## Tests

```bash
./mvnw test
```

Unit tests cover on-time, grace limits (to the second), Half Day, first-IN/last-OUT and both Pending cases.

## Screenshots

![Web page](docs/web-page.png)
![Excel report](docs/excel-report.png)

## Tech stack

Java 21, Spring Boot, Apache POI, HTML with Bootstrap.

## Future work

- Email the report (Spring Mail is already in the project)
- Overnight shifts that cross midnight
- Shift timings and punch id format loaded from a config file
- React frontend calling the same API