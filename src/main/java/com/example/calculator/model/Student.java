package com.example.calculator.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "students")
public class Student {

    // ── Lifecycle statuses ──────────────────────────────
    public enum Status {
        ADMISSION, ACTIVE, GRADUATED, DROPPED
    }

    @Id
    private String id;

    // Basic info
    private String name;
    private String email;
    private String course;

    // Lifecycle fields
    private Status status = Status.ADMISSION;
    private String department;
    private LocalDate enrollmentDate;

    // Assigned Subjects
    private List<CourseSubject> assignedSubjects = new ArrayList<>();

    // Full academic history
    private List<AcademicEvent> academicHistory = new ArrayList<>();

    // ── Constructors ────────────────────────────────────
    public Student() {}

    public Student(String name, String email, String course,
                   String department, LocalDate enrollmentDate) {
        this.name = name;
        this.email = email;
        this.course = course;
        this.department = department;
        this.enrollmentDate = enrollmentDate;
        this.status = Status.ADMISSION;
        this.academicHistory.add(
            new AcademicEvent("ADMISSION",
                "Student admitted to " + department + " – " + course,
                "System"));
    }

    // ── Getters & Setters ───────────────────────────────
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public List<CourseSubject> getAssignedSubjects() { return assignedSubjects; }
    public void setAssignedSubjects(List<CourseSubject> assignedSubjects) {
        this.assignedSubjects = assignedSubjects;
    }

    public List<AcademicEvent> getAcademicHistory() { return academicHistory; }
    public void setAcademicHistory(List<AcademicEvent> academicHistory) {
        this.academicHistory = academicHistory;
    }

    // ── Helper: add a history event ─────────────────────
    public void addHistoryEvent(AcademicEvent event) {
        if (this.academicHistory == null) this.academicHistory = new ArrayList<>();
        this.academicHistory.add(event);
    }

    // ── Helper: status badge CSS class ─────────────────
    public String getStatusBadgeClass() {
        if (status == null) return "secondary";
        return switch (status) {
            case ADMISSION -> "info";
            case ACTIVE    -> "success";
            case GRADUATED -> "primary";
            case DROPPED   -> "danger";
        };
    }
}
