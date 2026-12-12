package com.example.demo.controller;

import com.example.demo.model.Assistant;
import com.example.demo.model.Roles;
import com.example.demo.service.AssistantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class AssistantController {
    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @GetMapping("/assistant")
    public String getAllAssistants(@RequestParam(defaultValue = "") String nameFilter,
                                   @RequestParam(defaultValue = "") String roleFilter,
                                   @RequestParam(defaultValue = "name") String sort,
                                   @RequestParam(defaultValue = "asc") String direction,
                                   Model model) {
        var result = assistantService.searchAssistants(nameFilter, roleFilter, sort, direction);
        model.addAttribute("assistants", result.items());
        model.addAttribute("nameFilter", nameFilter);
        model.addAttribute("roleFilter", roleFilter);
        model.addAttribute("roleTypes", Roles.values());
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "Assistant/index";
    }

    @GetMapping("/assistant/{id}")
    public String getAssistant(@PathVariable String id, Model model) {
        Assistant assistant = assistantService.getAssistantById(id);
        if (assistant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("assistant", assistant);
        return "Assistant/details";
    }

    @GetMapping("/assistant/new")
    public String showCreateForm(Model model) {
        model.addAttribute("assistant", new Assistant());
        model.addAttribute("roleTypes", Roles.values());
        model.addAttribute("isUpdate", false);
        return "Assistant/form";
    }

    @GetMapping("/assistant/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Assistant assistant = assistantService.getAssistantById(id);
        if (assistant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("assistant", assistant);
        model.addAttribute("roleTypes", Roles.values());
        model.addAttribute("isUpdate", true);
        return "Assistant/form";
    }

    @PostMapping("/assistant")
    public String saveAssistant(@Valid @ModelAttribute Assistant assistant, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        model.addAttribute("roleTypes", Roles.values());
        if (bindingResult.hasErrors()) {
            return "Assistant/form";
        }
        try {
            assistantService.saveAssistant(assistant);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Assistant/form";
        }
        return "redirect:/assistant";
    }

    @PostMapping("/assistant/{id}")
    public String updateAssistant(@PathVariable String id,@Valid @ModelAttribute Assistant assistant,BindingResult bindingResult, Model model) {
        assistant.setId(id);
        model.addAttribute("isUpdate", true);
        model.addAttribute("roleTypes", Roles.values());

        if (bindingResult.hasErrors()) {
            return "Assistant/form";
        }
        Assistant updatedAssistant;
        try {
            updatedAssistant = assistantService.updateAssistant(assistant);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Assistant/form";
        }
        if (updatedAssistant == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        
        return "redirect:/assistant";
    }

    @PostMapping("/assistant/{id}/delete")
    public String deleteAssistant(@PathVariable String id) {
        assistantService.deleteAssistant(id);
        return "redirect:/assistant";
    }
}
