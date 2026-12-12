package com.example.demo.controller;

import com.example.demo.model.University;
import com.example.demo.service.UniversityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class UniversityController {
    private final UniversityService universityService;

    public UniversityController(UniversityService universityService) {
        this.universityService = universityService;
    }

    @GetMapping("/university")
    public String getAllUniversities(@RequestParam(defaultValue = "") String nameFilter,
                                    @RequestParam(defaultValue = "") String cityFilter,
                                    @RequestParam(defaultValue = "name") String sort,
                                    @RequestParam(defaultValue = "asc") String direction,
                                    Model model) {
        var result = universityService.searchUniversities(nameFilter, cityFilter, sort, direction);
        model.addAttribute("universities", result.items());
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("cityFilter", cityFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "University/index";
    }

    @GetMapping("/university/{id}")
    public String getUniversity(@PathVariable String id, Model model) {
        University university = universityService.getUniversityById(id);
        if (university == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("university", university);
        return "University/details";
    }

    @GetMapping("/university/new")
    public String showCreateForm(Model model) {
        model.addAttribute("university", new University());
        model.addAttribute("isUpdate", false);
        return "University/form";
    }

    @GetMapping("/university/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        University university = universityService.getUniversityById(id);
        if (university == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("university", university);
        model.addAttribute("isUpdate", true);
        return "University/form";
    }

    @PostMapping("/university")
    public String saveUniversity(@Valid @ModelAttribute University university, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "University/form";
        }
        try {
            universityService.saveUniversity(university);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "University/form";
        }
        return "redirect:/university";
    }

    @PostMapping("/university/{id}")
    public String updateUniversity(@PathVariable String id, @Valid @ModelAttribute University university,
                                   BindingResult bindingResult, Model model) {
        university.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "University/form";
        }
        University updatedUniversity;
        try {
            updatedUniversity = universityService.updateUniversity(university);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "University/form";
        }
        if (updatedUniversity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/university";
    }

    @PostMapping("/university/{id}/delete")
    public String deleteUniversity(@PathVariable String id) {
        universityService.deleteUniversity(id);
        return "redirect:/university";
    }
}
