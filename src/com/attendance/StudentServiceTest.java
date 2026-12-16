package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StudentServiceTest {

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService();
    }

    @Test
    @DisplayName("UT-001 REQ-001 Create a student with valid data")
    void createStudentWithValidData() {
        Student s = new Student("S001", "Teta", "Allen", "teta@auca.ac.rw");
        service.createStudent(s);
        assertEquals("Teta", service.getStudent("S001").getFirstName());
    }

    @Test
    @DisplayName("UT-002 REQ-002 Reject duplicate student ID")
    void rejectDuplicateStudentId() {
        service.createStudent(new Student("S001", "Teta", "Allen", "teta@auca.ac.rw"));
        Student duplicate = new Student("S001", "Eric", "Mugisha", "eric@auca.ac.rw");
        assertThrows(ValidationException.class, () -> service.createStudent(duplicate));
    }

    @Test
    @DisplayName("UT-003 Get a student that does not exist")
    void getMissingStudent() {
        assertThrows(NotFoundException.class, () -> service.getStudent("S999"));
    }

    @Test
    @DisplayName("UT-004 Reject empty first name")
    void rejectEmptyFirstName() {
        Student s = new Student("S002", "", "Allen", "teta@auca.ac.rw");
        assertThrows(ValidationException.class, () -> service.createStudent(s));
    }

    @Test
    @DisplayName("UT-005 Reject email without @")
    void rejectEmailWithoutAt() {
        Student s = new Student("S003", "Teta", "Allen", "tetagmail.com");
        assertThrows(ValidationException.class, () -> service.createStudent(s));
    }

    @Test
    @DisplayName("UT-006 Deleted student can no longer be found")
    void deletedStudentNotFound() {
        service.createStudent(new Student("S001", "Teta", "Allen", "teta@auca.ac.rw"));
        service.deleteStudent("S001");
        assertThrows(NotFoundException.class, () -> service.getStudent("S001"));
    }

    @Test
    @DisplayName("UT-007 Update a student that does not exist")
    void updateMissingStudent() {
        assertThrows(NotFoundException.class,
            () -> service.updateStudent("S999", "Teta", "Allen", "new@auca.ac.rw"));
    }
}
