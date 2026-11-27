package com.example.demo.model;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

public enum ManagingType {
    @Enumerated(EnumType.STRING)
    Lab,Seminary,Course
}

