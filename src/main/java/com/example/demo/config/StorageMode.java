package com.example.demo.config;

public enum StorageMode {
    FILE,
    MEMORY,
    MYSQL;

    public static StorageMode fromString(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "file" -> FILE;
            case "memory" -> MEMORY;
            case "mysql", "db" -> MYSQL;
            default -> null;
        };
    }
}