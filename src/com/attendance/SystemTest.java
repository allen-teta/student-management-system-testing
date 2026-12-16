package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class SystemTest {

    private StudentService students;
    private AttendanceService attendance;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        students = new StudentService();
        attendance = new AttendanceService(students);
    }

    @Test
    @DisplayName("ST-001 Two students over 3 days, records for yesterday")
    void twoStudentsThreeDays() {
        students.createStudent(new Student("S001", "Teta", "Allen", "teta@auca.ac.rw"));
        students.createStudent(new Student("S002", "Eric", "Mugisha", "eric@auca.ac.rw"));
        for (int d = 0; d < 3; d++) {
            attendance.recordAttendance("S001", today.minusDays(d), "PRESENT");
            attendance.recordAttendance("S002", today.minusDays(d), "ABSENT");
        }
        assertEquals(6, attendance.getAll().size());
        assertEquals(2, attendance.getByDate(today.minusDays(1)).size());
    }

    @Test
    @DisplayName("ST-002 REQ-050 Student with no records has 0 percent")
    void noRecordsZeroPercent() {
        students.createStudent(new Student("S003", "Aline", "Uwase", "aline@auca.ac.rw"));
        assertEquals(0.0, attendance.attendancePercentage("S003"), 0.01);
        assertEquals(0, attendance.getByStudent("S003").size());
    }

    @Test
    @DisplayName("ST-003 REQ-039 Date range search is inclusive")
    void dateRangeSearch() {
        students.createStudent(new Student("S001", "Teta", "Allen", "teta@auca.ac.rw"));
        for (int d = 0; d < 4; d++) {
            attendance.recordAttendance("S001", today.minusDays(d), "PRESENT");
        }
        assertEquals(2, attendance.getByDateRange(today.minusDays(2), today.minusDays(1)).size());
    }
}
