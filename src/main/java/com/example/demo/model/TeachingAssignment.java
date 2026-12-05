package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "teaching_assignments")
public class TeachingAssignment implements Identifiable<String> {

    @Id
    private String id;

    @Column(name = "course_id")
    @NotBlank (message = "Course ID must not be empty.")
    private String courseId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", insertable = false, updatable = false)
    @JsonIgnore
    private Course course;

    @Column(name = "staff_id")
    @NotBlank (message = "Staff ID must not be empty.")
    private String staffId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", insertable = false, updatable = false)
    @JsonIgnore
    private Staff staff;

    @Enumerated(EnumType.STRING)
    @NotNull(message = "Managing role must be selected.")
    private ManagingType managing;

    public TeachingAssignment(){}

    public TeachingAssignment(String courseId, String staffId, ManagingType managing) {
        this(null, courseId, staffId, managing);
    }

    public TeachingAssignment(String id, String courseId, String staffId, ManagingType managing){
        this.id = id;
        this.courseId = courseId;
        this.staffId = staffId;
        this.managing = managing;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ManagingType getManaging() {
        return managing;
    }

    public void setManaging(ManagingType managing) {
        this.managing = managing;
    }

    public String getStaffId() {
        return staffId;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }
}
