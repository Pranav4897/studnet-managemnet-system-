package com.example.calculator.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "subjects")
public class CourseSubject {
    @Id
    private String id;
    private String code;     // e.g. CS101
    private String name;     // e.g. Data Structures
    private int credits;     // e.g. 4
    private String course;   // Which course programme it belongs to, e.g. B.Tech CSE
    
    // Faculty mapping
    private String facultyId;
    private String facultyName;

    public CourseSubject() {}

    public CourseSubject(String code, String name, int credits, String course, String facultyId, String facultyName) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.course = course;
        this.facultyId = facultyId;
        this.facultyName = facultyName;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getFacultyId() { return facultyId; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }
}
