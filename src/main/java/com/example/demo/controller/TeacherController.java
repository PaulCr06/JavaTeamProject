package com.example.demo.controller;

import com.example.demo.model.Teacher;
import com.example.demo.service.TeacherService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class TeacherController {
    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping("/teacher")
    public String getAllTeachers(@RequestParam(defaultValue = "") String nameFilter,
                                 @RequestParam(defaultValue = "") String emailFilter,
                                 @RequestParam(defaultValue = "name") String sort,
                                 @RequestParam(defaultValue = "asc") String direction,
                                 Model model) {
        var result = teacherService.searchTeachers(nameFilter, emailFilter, sort, direction);
        model.addAttribute("teachers", result.items());
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("emailFilter", emailFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "teacher/index";
    }

    @GetMapping("/teacher/{id}")
    public String getTeacher(@PathVariable String id, Model model) {
        Teacher teacher = teacherService.getTeacherById(id);
        if (teacher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("teacher", teacher);
        return "teacher/details";
    }

    @GetMapping("/teacher/new")
    public String showCreateForm(Model model) {
        model.addAttribute("teacher", new Teacher());
        model.addAttribute("isUpdate", false);
        return "teacher/form";
    }

    @GetMapping("/teacher/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Teacher teacher = teacherService.getTeacherById(id);
        if (teacher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("teacher", teacher);
        model.addAttribute("isUpdate", true);
        return "teacher/form";
    }

    @PostMapping("/teacher")
    public String saveTeacher(@Valid @ModelAttribute Teacher teacher, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "teacher/form";
        }
        try {
            teacherService.saveTeacher(teacher);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "teacher/form";
        }

        return "redirect:/teacher";
    }

    @PostMapping("/teacher/{id}")
    public String updateTeacher(@PathVariable String id, @Valid @ModelAttribute Teacher teacher,
                                BindingResult bindingResult, Model model) {
        teacher.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "teacher/form";
        }
        Teacher updatedTeacher;
        try {
            updatedTeacher = teacherService.updateTeacher(teacher);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "teacher/form";
        }
        if (updatedTeacher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/teacher";
    }

    @PostMapping("/teacher/{id}/delete")
    public String deleteTeacher(@PathVariable String id) {
        teacherService.deleteTeacher(id);
        return "redirect:/teacher";
    }
}
