package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;
@Entity
public class Enrollment implements Identifiable<String> {

    @Id
    private String id;
    private String studentId;
    private String courseId;
    private Grade grade;
    private LocalDate enrollmentDate;

    public Enrollment(){}

    public Enrollment(String studentId, String courseId, Grade grade, LocalDate enrollmentDate) {
        this(null, studentId, courseId, grade, enrollmentDate);
    }

    public Enrollment(String studentId, String courseId, String grade, LocalDate enrollmentDate) {
        this(null, studentId, courseId, parseGrade(grade), enrollmentDate);
    }

    public Enrollment(String id, String studentId, String courseId, Grade grade, LocalDate enrollmentDate){
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.grade = grade;
        this.enrollmentDate = enrollmentDate;
    }

    public Enrollment(String id, String studentId, String courseId, String grade, LocalDate enrollmentDate){
        this(id, studentId, courseId, parseGrade(grade), enrollmentDate);
    }

    private static Grade parseGrade(String grade) {
        if (grade == null || grade.isBlank()) {
            return Grade.NA;
        }

        try {
            return Grade.valueOf(grade.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return Grade.NA;
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public Grade getGrade() {
        return grade;
    }

    public void setGrade(Grade grade) {
        this.grade = grade;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }
}
