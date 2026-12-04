package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "universities")
public class University implements Identifiable<String> {
    @Id
    private String id;
    @NotBlank (message = "University name must not be empty.")
    private String name;
    @NotBlank (message = "University city must not be empty.")
    
    private String city;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private List<Department> departments = new ArrayList<>();

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "university_id")
    private List<Room> rooms = new ArrayList<>();

    public University(){}

    public University(String name, String city) {
        this(null, name, city, new ArrayList<>(), new ArrayList<>());
    }

    public University(String id, String name, String city, List<Department> departments, List<Room> rooms){
        this.id = id;
        this.name = name;
        this.city = city;
        this.departments = departments != null ? departments : new ArrayList<>();
        this.rooms = rooms != null ? rooms : new ArrayList<>();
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
    public String getCity() {
        return city;
    }
    public void setCity(String city) {
        this.city = city;
    }
    public List<Department> getDepartments() {
        return departments;
    }
    public void setDepartments(List<Department> departments) {
        this.departments = departments != null ? departments : new ArrayList<>();
    }
    public List<Room> getRooms() {
        return rooms;
    }
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }
}
