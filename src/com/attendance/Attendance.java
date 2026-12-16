package com.attendance;

import java.time.LocalDate;

public class Attendance {
    private int id;
    private String studentId;
    private LocalDate date;
    private String status;

    public Attendance(int id, String studentId, LocalDate date, String status) {
        this.id = id;
        this.studentId = studentId;
        this.date = date;
        this.status = status;
    }

    public int getId() { return id; }
    public String getStudentId() { return studentId; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}
