package com.attendance;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Business rules for attendance (REQ-027 to REQ-056, without classes).
public class AttendanceService {
    private static final Set<String> VALID_STATUSES = Set.of("PRESENT", "ABSENT", "LATE");

    private final StudentService studentService;
    private final Map<Integer, Attendance> records = new LinkedHashMap<>();
    private int nextId = 1;

    public AttendanceService(StudentService studentService) {
        this.studentService = studentService;
        // DEF-001 fix: remove a deleted student's attendance
        studentService.addDeleteListener(id -> records.values().removeIf(a -> a.getStudentId().equals(id)));
    }

    // REQ-027 to REQ-031, REQ-033, REQ-034, REQ-051 to REQ-054
    public Attendance recordAttendance(String studentId, LocalDate date, String status) {
        if (!studentService.exists(studentId)) {
            throw new NotFoundException("Student not found: " + studentId);
        }
        if (date == null) {
            throw new ValidationException("Date is required.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("Attendance date cannot be in the future.");
        }
        validateStatus(status);
        for (Attendance a : records.values()) {
            if (a.getStudentId().equals(studentId) && a.getDate().equals(date)) {
                throw new ValidationException("Attendance already recorded for " + studentId + " on " + date);
            }
        }
        Attendance attendance = new Attendance(nextId++, studentId, date, status);
        records.put(attendance.getId(), attendance);
        return attendance;
    }

    // REQ-032
    public Attendance getAttendance(int id) {
        Attendance attendance = records.get(id);
        if (attendance == null) {
            throw new NotFoundException("Attendance record not found: " + id);
        }
        return attendance;
    }

    // REQ-035
    public List<Attendance> getAll() {
        return new ArrayList<>(records.values());
    }

    // REQ-036, REQ-042
    public List<Attendance> getByStudent(String studentId) {
        List<Attendance> result = new ArrayList<>();
        for (Attendance a : records.values()) {
            if (a.getStudentId().equals(studentId)) result.add(a);
        }
        return result;
    }

    // REQ-038
    public List<Attendance> getByDate(LocalDate date) {
        List<Attendance> result = new ArrayList<>();
        for (Attendance a : records.values()) {
            if (a.getDate().equals(date)) result.add(a);
        }
        return result;
    }

    // REQ-039
    public List<Attendance> getByDateRange(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new ValidationException("Date range is not valid.");
        }
        List<Attendance> result = new ArrayList<>();
        for (Attendance a : records.values()) {
            if (!a.getDate().isBefore(from) && !a.getDate().isAfter(to)) result.add(a);
        }
        return result;
    }

    // REQ-040, REQ-041, REQ-043, REQ-055, REQ-056
    public Attendance updateStatus(int id, String newStatus) {
        Attendance attendance = getAttendance(id);
        validateStatus(newStatus);
        attendance.setStatus(newStatus);
        return attendance;
    }

    // REQ-044 to REQ-046, REQ-050
    public int countByStatus(String studentId, String status) {
        int count = 0;
        for (Attendance a : getByStudent(studentId)) {
            if (a.getStatus().equals(status)) count++;
        }
        return count;
    }

    // REQ-047, REQ-050: PRESENT and LATE both count as attended
    public double attendancePercentage(String studentId) {
        List<Attendance> list = getByStudent(studentId);
        if (list.isEmpty()) return 0.0;
        int attended = countByStatus(studentId, "PRESENT") + countByStatus(studentId, "LATE");
        return attended * 100.0 / list.size();
    }

    private void validateStatus(String status) {
        if (status == null || !VALID_STATUSES.contains(status)) {
            throw new ValidationException("Status must be PRESENT, ABSENT or LATE.");
        }
    }
}

