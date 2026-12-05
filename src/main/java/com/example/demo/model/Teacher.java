package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDate;


@Entity
@Table(name = "teachers")
public class Teacher extends Staff {

    private String title;

    @Column(name = "department_id")
    @NotBlank(message = "Department ID must not be empty.")
    private String departmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", insertable = false, updatable = false)
    @JsonIgnore
    private Department department;

    @NotBlank (message = "Email must not be empty.")
    @Email (message = "Email should be valid.")
    private String email;

    @NotNull (message = "Hire date must not be null.")
    @PastOrPresent (message = "Hire date must be in the past or present.")
    private LocalDate hireDate;

    public Teacher(){
        super();
    }

    public Teacher(String name, String title, String departmentId, String email, LocalDate hireDate){
        this(null, name, title, departmentId, email, hireDate);
    }

    public Teacher(String id, String name, String title, String departmentId, String email, LocalDate hireDate){
        super(id, name);
        this.title = title;
        this.departmentId = departmentId;
        this.email = email;
        this.hireDate = hireDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }
}
