package com.example.demo.controller;

import com.example.demo.model.Course;
import com.example.demo.service.CourseService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/courses")
    public String getAllCourses(@RequestParam(defaultValue = "") String titleFilter,
                                @RequestParam(defaultValue = "") String departmentFilter,
                                @RequestParam(defaultValue = "title") String sort,
                                @RequestParam(defaultValue = "asc") String direction,
                                Model model) {
        var result = courseService.searchCourses(titleFilter, departmentFilter, sort, direction);
        model.addAttribute("courses", result.items());
        model.addAttribute("titleFilter", titleFilter);
        model.addAttribute("departmentFilter", departmentFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "Course/index";
    }

    @GetMapping("/courses/{id}")
    public String getCourse(@PathVariable String id, Model model) {
        Course course = courseService.getCourse(id);
        if (course == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("course", course);
        return "Course/details";
    }

    @GetMapping("/courses/new")
    public String showCreateForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("isUpdate", false);
        return "Course/form";
    }

    @GetMapping("/courses/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Course course = courseService.getCourse(id);
        if (course == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("course", course);
        model.addAttribute("isUpdate", true);
        return "Course/form";
    }

    @PostMapping("/courses")
    public String saveCourse(@Valid @ModelAttribute Course course, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "Course/form";
        }

        try {
            courseService.saveCourse(course);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Course/form";
        }
        return "redirect:/courses";
    }

    @PostMapping("/courses/{id}")
    public String updateCourse(@PathVariable String id, @Valid @ModelAttribute Course course,
                               BindingResult bindingResult, Model model) {
        course.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "Course/form";
        }

        Course updatedCourse;
        try {
            updatedCourse = courseService.updateCourse(course);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Course/form";
        }
        if (updatedCourse == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable String id) {
        courseService.deleteCourse(id);
        return "redirect:/courses";
    }
}
