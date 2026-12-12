package com.example.demo.controller;

import com.example.demo.model.Student;
import com.example.demo.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class StudentController {
    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/student")
    public String getAllStudents(@RequestParam(defaultValue = "") String nameFilter,
                                 @RequestParam(defaultValue = "") String emailFilter,
                                 @RequestParam(defaultValue = "name") String sort,
                                 @RequestParam(defaultValue = "asc") String direction,
                                 Model model) {
        var result = studentService.searchStudents(nameFilter, emailFilter, sort, direction);
        model.addAttribute("students", result.items());
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("emailFilter", emailFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "student/index";
    }

    @GetMapping("/student/{id}")
    public String getStudent(@PathVariable String id, Model model) {
        Student student = studentService.findStudentById(id);
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("student", student);
        return "student/details";
    }

    @GetMapping("/student/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("isUpdate", false);
        return "student/form";
    }

    @GetMapping("/student/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Student student = studentService.findStudentById(id);
        if (student == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("student", student);
        model.addAttribute("isUpdate", true);
        return "student/form";
    }

    @PostMapping("/student")
    public String saveStudent(@Valid @ModelAttribute Student student, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "student/form";
        }
        try {
            studentService.saveStudent(student);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
           return "student/form";
        }

        return "redirect:/student";
    }

    @PostMapping("/student/{id}")
    public String updateStudent(@PathVariable String id, @Valid @ModelAttribute Student student,
                                BindingResult bindingResult, Model model) {
        student.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "student/form";
        }
        Student updatedStudent;
        try {
            updatedStudent = studentService.updateStudent(student);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "student/form";
        }
        if (updatedStudent == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/student";

    }

    @PostMapping("/student/{id}/delete")
    public String deleteStudent(@PathVariable String id) {
        studentService.deleteStudent(id);
        return "redirect:/student";
    }
}
