package com.example.demo.model;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;


public enum Grade{
    @Enumerated(EnumType.STRING)
    A,B,C,D,F,NA
}
