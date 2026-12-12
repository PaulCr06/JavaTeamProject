package com.example.demo.controller;

import com.example.demo.model.Department;
import com.example.demo.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping("/department")
    public String getAllDepartments(@RequestParam(defaultValue = "") String nameFilter,
                                    @RequestParam(defaultValue = "") String idFilter,
                                    @RequestParam(defaultValue = "name") String sort,
                                    @RequestParam(defaultValue = "asc") String direction,
                                    Model model) {
        var result = departmentService.searchDepartments(nameFilter, idFilter, sort, direction);
        model.addAttribute("departments", result.items());
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("idFilter", idFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "Department/index";
    }

    @GetMapping("/department/{id}")
    public String getDepartment(@PathVariable String id, Model model) {
        Department department = departmentService.getDepartmentById(id);
        if (department == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("department", department);
        return "Department/details";
    }

    @GetMapping("/department/new")
    public String showCreateForm(Model model) {
        model.addAttribute("department", new Department());
        model.addAttribute("isUpdate", false);
        return "Department/form";
    }

    @GetMapping("/department/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Department department = departmentService.getDepartmentById(id);
        if (department == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("department", department);
        model.addAttribute("isUpdate", true);
        return "Department/form";
    }

    @PostMapping("/department")
    public String saveDepartment(@Valid @ModelAttribute Department department, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "Department/form";
        }

        try {
            departmentService.saveDepartment(department);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Department/form";
        }

        return "redirect:/department";
    }

    @PostMapping("/department/{id}")
    public String updateDepartment(@PathVariable String id, @Valid @ModelAttribute Department department, BindingResult bindingResult, Model model) {
        department.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "Department/form";
        }
        Department updateDepartment;
        try {
            updateDepartment = departmentService.updateDepartment(department);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Department/form";
        }
        if (updateDepartment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/department";

    }

    @PostMapping("/department/{id}/delete")
    public String deleteDepartment(@PathVariable String id) {
        departmentService.deleteDepartment(id);
        return "redirect:/department";
    }
}
