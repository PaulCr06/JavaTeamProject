package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.*;

@Entity
@Table(name = "assistants")
public class Assistant extends Staff {

    @Enumerated(EnumType.STRING)
    @NotBlank(message = "Role is mandatory")
    private Roles role;



    public Assistant() {
        super();
    }

    public Assistant(String name, Roles role) {
        super(name);
        this.role = role;
    }

    public Assistant(String id, String name, Roles role) {
        super(id, name);
        this.role = role;
    }

    public Roles getRole() { return role; }
    public void setRole(Roles role) { this.role = role; }
}
