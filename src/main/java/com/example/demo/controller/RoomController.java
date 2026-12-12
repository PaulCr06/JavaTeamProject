package com.example.demo.controller;

import com.example.demo.model.Room;
import com.example.demo.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class RoomController {
    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/room")
    public String getAllRooms(@RequestParam(defaultValue = "") String numberFilter,
                              @RequestParam(required = false) Double capacityFilter,
                              @RequestParam(defaultValue = "number") String sort,
                              @RequestParam(defaultValue = "asc") String direction,
                              Model model) {
        var result = roomService.searchRooms(numberFilter, capacityFilter, sort, direction);
        model.addAttribute("rooms", result.items());
        model.addAttribute("numberFilter", numberFilter);
        model.addAttribute("capacityFilter", capacityFilter);
        model.addAttribute("sort", result.sort());
        model.addAttribute("direction", result.direction());
        return "Room/index";
    }

    @GetMapping("/room/{id}")
    public String getRoom(@PathVariable String id, Model model) {
        Room room = roomService.getRoom(id);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("room", room);
        return "Room/details";
    }

    @GetMapping("/room/new")
    public String showCreateForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("isUpdate", false);
        return "Room/form";
    }

    @GetMapping("/room/{id}/edit")
    public String showUpdateForm(@PathVariable String id, Model model) {
        Room room = roomService.getRoom(id);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("room", room);
        model.addAttribute("isUpdate", true);
        return "Room/form";
    }

    @PostMapping("/room")
    public String saveRoom(@Valid @ModelAttribute Room room, BindingResult bindingResult, Model model) {
        model.addAttribute("isUpdate", false);
        if (bindingResult.hasErrors()) {
            return "Room/form";
        }
        try {
            roomService.saveRoom(room);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Room/form";
        }
        return "redirect:/room";
    }

    @PostMapping("/room/{id}")
    public String updateRoom(@PathVariable String id, @Valid @ModelAttribute Room room,
                             BindingResult bindingResult, Model model) {
        room.setId(id);
        model.addAttribute("isUpdate", true);
        if (bindingResult.hasErrors()) {
            return "Room/form";
        }
        Room updateRoom = null;
        try{
            updateRoom = roomService.updateRoom(room);
        } catch (ResponseStatusException e) {
            model.addAttribute("formError", e.getReason());
            return "Room/form";
        }
        if (updateRoom == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return "redirect:/room";
    }

    @PostMapping("/room/{id}/delete")
    public String deleteRoom(@PathVariable String id) {
        roomService.deleteRoom(id);
        return "redirect:/room";
    }
}
