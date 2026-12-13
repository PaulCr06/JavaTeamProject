package com.example.demo.controller;

import com.example.demo.config.StorageMode;
import com.example.demo.config.StorageModeManager;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StorageModeController {

    private final StorageModeManager storageModeManager;

    public StorageModeController(StorageModeManager storageModeManager) {
        this.storageModeManager = storageModeManager;
    }

    @PostMapping("/storage-mode")
    public String switchStorageMode(@RequestParam String mode,
                                    @RequestParam(defaultValue = "/") String returnUrl) {
        StorageMode parsed = StorageMode.fromString(mode);
        if (parsed != null) {
            storageModeManager.setCurrentMode(parsed);
        }
        return "redirect:" + safeRedirectPath(returnUrl);
    }

    private String safeRedirectPath(String returnUrl) {
        if (returnUrl == null || returnUrl.isBlank() || !returnUrl.startsWith("/") || returnUrl.startsWith("//")) {
            return "/";
        }
        String pathOnly = returnUrl.split("\\?")[0];
        String[] parts = pathOnly.split("/");
        if (parts.length > 1 && !parts[1].isBlank()) {
            return "/" + parts[1];
        }
        return "/";
    }
}