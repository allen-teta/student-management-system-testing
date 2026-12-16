package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class AttendanceServiceTest {

    private StudentService students;
    private AttendanceService attendance;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() {
        students = new StudentService();
        attendance = new AttendanceService(students);
        students.createStudent(new Student("S001", "Teta", "Allen", "teta@auca.ac.rw"));
    }

    @Test
    @DisplayName("UT-008 Record PRESENT for an existing student today")
    void recordValidAttendance() {
        Attendance a = attendance.recordAttendance("S001", today, "PRESENT");
        assertEquals("PRESENT", attendance.getAttendance(a.getId()).getStatus());
    }

    @Test
    @DisplayName("UT-009 Reject attendance for a student that does not exist")
    void recordForMissingStudent() {
        assertThrows(NotFoundException.class,
            () -> attendance.recordAttendance("S999", today, "PRESENT"));
    }

    @Test
    @DisplayName("UT-010 Reject an invalid status")
    void rejectInvalidStatus() {
        assertThrows(ValidationException.class,
            () -> attendance.recordAttendance("S001", today, "SLEEPING"));
    }

    @Test
    @DisplayName("UT-011 Reject a future date")
    void rejectFutureDate() {
        assertThrows(ValidationException.class,
            () -> attendance.recordAttendance("S001", today.plusDays(1), "PRESENT"));
    }

    @Test
    @DisplayName("UT-012 Reject a second record for the same student and day")
    void rejectDuplicateSameDay() {
        attendance.recordAttendance("S001", today, "PRESENT");
        assertThrows(ValidationException.class,
            () -> attendance.recordAttendance("S001", today, "LATE"));
    }

    @Test
    @DisplayName("UT-013 Attendance percentage counts PRESENT and LATE")
    void attendancePercentage() {
        attendance.recordAttendance("S001", today.minusDays(3), "PRESENT");
        attendance.recordAttendance("S001", today.minusDays(2), "PRESENT");
        attendance.recordAttendance("S001", today.minusDays(1), "LATE");
        attendance.recordAttendance("S001", today, "ABSENT");
        assertEquals(75.0, attendance.attendancePercentage("S001"), 0.01);
    }

    @Test
    @DisplayName("UT-014 Update status of a record that does not exist")
    void updateMissingRecord() {
        assertThrows(NotFoundException.class,
            () -> attendance.updateStatus(99, "PRESENT"));
    }
}
