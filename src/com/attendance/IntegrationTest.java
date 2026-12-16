package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class IntegrationTest {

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
    @DisplayName("IT-001 Cannot record attendance after the student is deleted")
    void recordAfterStudentDeleted() {
        attendance.recordAttendance("S001", today.minusDays(1), "PRESENT");
        students.deleteStudent("S001");
        assertThrows(NotFoundException.class,
            () -> attendance.recordAttendance("S001", today, "PRESENT"));
    }

    @Test
    @DisplayName("IT-002 REQ-034 Rejected attendance is not saved")
    void rejectedRecordNotSaved() {
        assertThrows(ValidationException.class,
            () -> attendance.recordAttendance("S001", today, "SLEEPING"));
        assertEquals(0, attendance.getAll().size());
    }

    @Test
    @DisplayName("IT-003 REQ-043 Failed update keeps the old status")
    void failedUpdateKeepsOldStatus() {
        Attendance a = attendance.recordAttendance("S001", today, "PRESENT");
        assertThrows(ValidationException.class,
            () -> attendance.updateStatus(a.getId(), "SLEEPING"));
        assertEquals("PRESENT", attendance.getAttendance(a.getId()).getStatus());
    }

    @Test
    @DisplayName("IT-004 Deleting a student also deletes their attendance")
    void deleteStudentRemovesAttendance() {
        attendance.recordAttendance("S001", today.minusDays(1), "PRESENT");
        attendance.recordAttendance("S001", today, "LATE");
        students.deleteStudent("S001");
        assertEquals(0, attendance.getByStudent("S001").size());
    }
}
