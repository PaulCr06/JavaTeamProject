package com.example.demo.config;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Component
public class StorageModeManager {

    private final boolean mysqlAvailable;
    private final AtomicReference<StorageMode> currentMode;

    public StorageModeManager(Environment environment) {
        Set<String> activeProfiles = Arrays.stream(environment.getActiveProfiles())
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        this.mysqlAvailable = activeProfiles.contains("mysql");

        StorageMode initialMode;
        if (this.mysqlAvailable) {
            initialMode = StorageMode.MYSQL;
        } else if (activeProfiles.contains("memory")) {
            initialMode = StorageMode.MEMORY;
        } else {
            initialMode = StorageMode.FILE;
        }
        this.currentMode = new AtomicReference<>(initialMode);
    }

    public StorageMode getCurrentMode() {
        return currentMode.get();
    }

    public boolean isMysqlAvailable() {
        return mysqlAvailable;
    }

    public boolean setCurrentMode(StorageMode mode) {
        if (mode == null) {
            return false;
        }
        if (mode == StorageMode.MYSQL && !mysqlAvailable) {
            return false;
        }
        currentMode.set(mode);
        return true;
    }
}