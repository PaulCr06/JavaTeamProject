package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "courses")
public class Course implements Identifiable<String> {

    @Id
    private String id;

    @NotBlank(message = "Course title must not be empty.")
    private String title;

    @Positive(message = "Credits must be a positive integer.")
    private int credits;

    @NotBlank(message = "Department ID must not be empty.")
    @Column(name = "department_id")
    private String departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnore
    private Department department;

    @NotBlank(message = "Room ID must not be empty.")
    @Column(name = "room_id")
    private String roomId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", insertable = false, updatable = false)
    @JsonIgnore
    private Room room;

    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "course", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TeachingAssignment> assignments = new ArrayList<>();

    public Course(){}

    public Course(String title, int credits, String departmentId, String roomId) {
        this(null, title, credits, departmentId, roomId, new ArrayList<>(), new ArrayList<>());
    }

    public Course(String id, String title, int credits, String departmentId, String roomId, List<Enrollment> enrollments, List<TeachingAssignment> assignments) {
        this.id = id;
        this.title = title;
        this.credits = credits;
        this.departmentId = departmentId;
        this.roomId = roomId;
        this.enrollments = enrollments != null ? enrollments : new ArrayList<>();
        this.assignments = assignments != null ? assignments : new ArrayList<>();
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public int getCredits() {
        return credits;
    }
    public void setCredits(int credits) {
        this.credits = credits;
    }
    public String getDepartmentId() {
        return departmentId;
    }
    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }
    public String getRoomId() {
        return roomId;
    }
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    public List<Enrollment> getEnrollments() {
        return enrollments;
    }
    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments != null ? enrollments : new ArrayList<>();
    }
    public List<TeachingAssignment> getAssignments() {
        return assignments;
    }
    public void setAssignments(List<TeachingAssignment> assignments) {
        this.assignments = assignments != null ? assignments : new ArrayList<>();
    }
}
