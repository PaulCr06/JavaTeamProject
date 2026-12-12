package com.example.demo.controller;

import com.example.demo.model.Enrollment;
import com.example.demo.model.Grade;
import com.example.demo.service.EnrollmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/enrollment")
    public String getAllEnrollments(@RequestParam(defaultValue = "") String studentFilter,
                                    @RequestParam(defaultValue = "") String courseFilter,
                                    @RequestParam(defaultValue = "enrollmentDate") String sort,
                                    @RequestParam(defaultValue = "asc") String direction,
                                    Model model) {
        var result = enrollmentService.searchEnrollments(studentFilter, courseFilter, sort, direction);
        model.addAttribute("enrollments", result.items());
        model.addAttribute("studentFilter", studentFilter);
        model.addAttribute("courseFilter", courseFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "enrollment/index";
    }

    @GetMapping("/enrollment/{id}")
    public String getEnrollment(@PathVariable String id, Model model) {
        Enrollment enrollment = enrollmentService.getEnrollmentById(id);
        if (enrollment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("enrollment", enrollment);
        return "enrollment/details";
    }

    @GetMapping("/enrollment/new")
    public String showCreateForm(Model model) {
        model.addAttribute("enrollment", new Enrollment());
        model.addAttribute("gradeTypes", Grade.values());
        model.addAttribute("isUpdate", false);
        return "enrollment/form";
    }

    @GetMapping("/enrollment/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Enrollment enrollment = enrollmentService.getEnrollmentById(id);
        if (enrollment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("enrollment", enrollment);
        model.addAttribute("gradeTypes", Grade.values());
        model.addAttribute("isUpdate", true);
        return "enrollment/form";
    }

    @PostMapping("/enrollment")
    public String saveEnrollment(@Valid @ModelAttribute Enrollment enrollment, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        model.addAttribute("gradeTypes", Grade.values());
        if (bindingResult.hasErrors()) {
            return "enrollment/form";
        }
        try {
            enrollmentService.saveEnrollment(enrollment);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "enrollment/form";
        }

        return "redirect:/enrollment";
    }

    @PostMapping("/enrollment/{id}")
    public String updateEnrollment(@PathVariable String id, @Valid @ModelAttribute Enrollment enrollment,
                                   BindingResult bindingResult, Model model) {
        enrollment.setId(id);
        model.addAttribute("isUpdate", true);
        model.addAttribute("gradeTypes", Grade.values());
        if (bindingResult.hasErrors()) {
            return "enrollment/form";
        }
        Enrollment updatedEnrollment;
        try {
            updatedEnrollment = enrollmentService.updateEnrollment(enrollment);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "enrollment/form";
        }
        if (updatedEnrollment == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/enrollment";
    }

    @PostMapping("/enrollment/{id}/delete")
    public String deleteEnrollment(@PathVariable String id) {
        enrollmentService.deleteEnrollment(id);
        return "redirect:/enrollment";
    }
}
