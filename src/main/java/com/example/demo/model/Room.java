package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "rooms")
public class Room implements Identifiable<String>{

    @Id
    private String id;
    
    @NotBlank (message = "Room capacity must not be empty.")
    @Positive (message = "Room capacity must be a positive number.")
    private double capacity;

    @NotBlank (message = "Room number must not be empty.")
    private String number;

    @OneToMany(mappedBy = "room", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Course> courses = new ArrayList<>();

    public Room() {}

    public Room(double capacity, String number) {
        this(null, capacity, number, new ArrayList<>());
    }

    public Room(String id, double capacity, String number, List<Course> courses) {
        this.id = id;
        this.capacity = capacity;
        this.number = number;
        this.courses = courses != null ? courses : new ArrayList<>();
    }

    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public double getCapacity() {
        return capacity;
    }
    public void setCapacity(double capacity) {
        this.capacity = capacity;
    }
    public String getNumber() {
        return number;
    }
    public void setNumber(String number) {
        this.number = number;
    }
    public List<Course> getCourses() {
        return courses;
    }
    public void setCourses(List<Course> courses) {
        this.courses = courses != null ? courses : new ArrayList<>();
    }
}
