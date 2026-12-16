package com.attendance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

// Business rules for students (REQ-001 to REQ-008).
public class StudentService {
    private final Map<String, Student> students = new LinkedHashMap<>();
    private final List<Consumer<String>> deleteListeners = new ArrayList<>();

    // Lets other services react when a student is deleted (DEF-001 fix)
    public void addDeleteListener(Consumer<String> listener) {
        deleteListeners.add(listener);
    }

    // REQ-001, REQ-002
    public Student createStudent(Student student) {
        if (student == null || isBlank(student.getStudentId()) || isBlank(student.getFirstName())
                || isBlank(student.getLastName()) || isBlank(student.getEmail())) {
            throw new ValidationException("All student fields are required.");
        }
        if (!student.getEmail().contains("@")) {
            throw new ValidationException("Email is not valid.");
        }
        if (students.containsKey(student.getStudentId())) {
            throw new ValidationException("Student ID already exists: " + student.getStudentId());
        }
        students.put(student.getStudentId(), student);
        return student;
    }

    // REQ-003, REQ-008
    public Student getStudent(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            throw new NotFoundException("Student not found: " + studentId);
        }
        return student;
    }

    // REQ-004
    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    // REQ-005, REQ-006
    public Student updateStudent(String studentId, String firstName, String lastName, String email) {
        Student student = getStudent(studentId);
        if (isBlank(firstName) || isBlank(lastName) || isBlank(email) || !email.contains("@")) {
            throw new ValidationException("Updated student data is not valid.");
        }
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        return student;
    }

    // REQ-007
    public void deleteStudent(String studentId) {
        if (students.remove(studentId) == null) {
            throw new NotFoundException("Student not found: " + studentId);
        }
        for (Consumer<String> listener : deleteListeners) {
            listener.accept(studentId);
        }
    }

    public boolean exists(String studentId) {
        return students.containsKey(studentId);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
