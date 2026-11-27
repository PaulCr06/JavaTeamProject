package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class TeachingAssignment implements Identifiable<String> {

    @Id
    private String id;
    private String courseId;
    private String staffId;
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
