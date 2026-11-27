package com.example.demo.model;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public enum Roles {
    @Enumerated(EnumType.STRING)
    Lab,TA,Grader
}
