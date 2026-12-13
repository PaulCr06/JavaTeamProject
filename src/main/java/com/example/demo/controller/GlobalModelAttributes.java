package com.example.demo.controller;

import com.example.demo.config.StorageModeManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    private final StorageModeManager storageModeManager;

    public GlobalModelAttributes(StorageModeManager storageModeManager) {
        this.storageModeManager = storageModeManager;
    }

    @ModelAttribute("activeStorageMode")
    public String activeStorageMode() {
        return storageModeManager.getCurrentMode().name().toLowerCase();
    }

    @ModelAttribute("mysqlAvailable")
    public boolean mysqlAvailable() {
        return storageModeManager.isMysqlAvailable();
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}