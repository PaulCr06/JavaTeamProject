package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "departments")
public class Department implements Identifiable<String>{

    @Id
    private String id;
    @NotBlank (message = "Department name must not be empty.")
    private String name;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Course> courses = new ArrayList<>();

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Teacher> teachers = new ArrayList<>();

    public Department() {}

    public Department(String name) {
        this(null, name, new ArrayList<>(), new ArrayList<>());
    }

    public Department(String id, String name, List<Course> courses, List<Teacher> teachers) {
        this.id = id;
        this.name = name;
        this.courses = courses != null ? courses : new ArrayList<>();
        this.teachers = teachers != null ? teachers : new ArrayList<>();
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public List<Course> getCourses(){
        return courses;
    }
    public void setCourses(List<Course> courses){
        this.courses = courses != null ? courses : new ArrayList<>();
    }
    public List<Teacher> getTeachers(){
        return teachers;
    }
    public void setTeachers(List<Teacher> teachers){
        this.teachers = teachers != null ? teachers : new ArrayList<>();
    }
}
