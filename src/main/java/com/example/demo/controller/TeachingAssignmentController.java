package com.example.demo.controller;

import com.example.demo.model.ManagingType;
import com.example.demo.model.TeachingAssignment;
import com.example.demo.service.TeachingAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class TeachingAssignmentController {
    private final TeachingAssignmentService teachingAssignmentService;

    public TeachingAssignmentController(TeachingAssignmentService teachingAssignmentService) {
        this.teachingAssignmentService = teachingAssignmentService;
    }

    @GetMapping("/teachingassignment")
    public String getAllAssignments(@RequestParam(defaultValue = "") String courseFilter,
                                    @RequestParam(defaultValue = "") String staffFilter,
                                    @RequestParam(defaultValue = "courseId") String sort,
                                    @RequestParam(defaultValue = "asc") String direction,
                                    Model model) {
        var result = teachingAssignmentService.searchAssignments(courseFilter, staffFilter, sort, direction);
        model.addAttribute("assignments", result.items());
        model.addAttribute("courseFilter", courseFilter);
        model.addAttribute("staffFilter", staffFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "TeachingAssignment/index";
    }

    @GetMapping("/teachingassignment/{id}")
    public String getAssignment(@PathVariable String id, Model model) {
        TeachingAssignment assignment = teachingAssignmentService.getAssignmentById(id);
        if (assignment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("assignment", assignment);
        return "TeachingAssignment/details";
    }

    @GetMapping("/teachingassignment/new")
    public String showCreateForm(Model model) {
        model.addAttribute("teachingAssignment", new TeachingAssignment());
        model.addAttribute("managingTypes", ManagingType.values());
        model.addAttribute("isUpdate", false);
        return "TeachingAssignment/form";
    }

    @GetMapping("/teachingassignment/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        TeachingAssignment assignment = teachingAssignmentService.getAssignmentById(id);
        if (assignment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("teachingAssignment", assignment);
        model.addAttribute("managingTypes", ManagingType.values());
        model.addAttribute("isUpdate", true);
        return "TeachingAssignment/form";
    }

    @PostMapping("/teachingassignment")
    public String saveAssignment(@Valid @ModelAttribute TeachingAssignment teachingAssignment,
                                 BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        model.addAttribute("managingTypes", ManagingType.values());
        if (bindingResult.hasErrors()) {
            return "TeachingAssignment/form";
        }
        try {
            teachingAssignmentService.saveAssignment(teachingAssignment);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "TeachingAssignment/form";
        }
        return "redirect:/teachingassignment";
    }

    @PostMapping("/teachingassignment/{id}")
    public String updateAssignment(@PathVariable String id, @Valid @ModelAttribute TeachingAssignment teachingAssignment,
                                   BindingResult bindingResult, Model model) {
        teachingAssignment.setId(id);
        model.addAttribute("isUpdate", true);
        model.addAttribute("managingTypes", ManagingType.values());
        if (bindingResult.hasErrors()) {
            return "TeachingAssignment/form";
        }
        TeachingAssignment updatedAssignment;
        try {
            updatedAssignment = teachingAssignmentService.updateAssignment(teachingAssignment);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "TeachingAssignment/form";
        }
        if (updatedAssignment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/teachingassignment";
    }

    @PostMapping("/teachingassignment/{id}/delete")
    public String deleteAssignment(@PathVariable String id) {
        teachingAssignmentService.deleteAssignment(id);
        return "redirect:/teachingassignment";
    }
}
