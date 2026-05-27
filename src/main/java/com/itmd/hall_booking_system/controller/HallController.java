package com.itmd.hall_booking_system.controller;

import com.itmd.hall_booking_system.service.ApiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/halls")
public class HallController {

    @Autowired
    private ApiService apiService;

    @GetMapping
    public String listHalls(
            HttpSession session,
            Model model,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer capacity
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Object halls;

            if (search != null && !search.isBlank()) {

                halls =
                        apiService.searchHallByName(
                                search,
                                token
                        );

            } else if (capacity != null) {

                halls =
                        apiService.searchHallByCapacity(
                                capacity,
                                token
                        );

            } else {

                halls =
                        apiService.getAllActiveHalls(
                                token
                        );
            }

            model.addAttribute("halls", halls);

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "hall/list";
    }

    @GetMapping("/new")
    public String createHallForm(
            HttpSession session
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        return "hall/form";
    }

    @PostMapping("/new")
    public String saveHall(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam int capacity,
            @RequestParam(defaultValue = "false")
            boolean hasProjector,
            @RequestParam(defaultValue = "false")
            boolean hasAc,
            @RequestParam(defaultValue = "false")
            boolean hasWhiteboard,
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Map<String, Object> body =
                    new LinkedHashMap<>();

            body.put("name", name);
            body.put("description", description);
            body.put("location", location);
            body.put("capacity", capacity);
            body.put("hasProjector", hasProjector);
            body.put("hasAc", hasAc);
            body.put("hasWhiteboard", hasWhiteboard);

            apiService.saveHall(body, token);

            return "redirect:/halls?success=Hall saved";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            return "hall/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editHallForm(
            @PathVariable String id,
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Object hall =
                    apiService.getHallById(id, token);

            model.addAttribute("hall", hall);
            model.addAttribute("editMode", true);

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "hall/form";
    }

    @PostMapping("/edit")
    public String updateHall(
            @RequestParam String id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam int capacity,
            @RequestParam(defaultValue = "false")
            boolean hasProjector,
            @RequestParam(defaultValue = "false")
            boolean hasAc,
            @RequestParam(defaultValue = "false")
            boolean hasWhiteboard,
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Map<String, Object> body =
                    new LinkedHashMap<>();

            body.put("id", id);
            body.put("name", name);
            body.put("description", description);
            body.put("location", location);
            body.put("capacity", capacity);
            body.put("hasProjector", hasProjector);
            body.put("hasAc", hasAc);
            body.put("hasWhiteboard", hasWhiteboard);
            body.put("status", true);

            apiService.updateHall(body, token);

            return "redirect:/halls?success=Hall updated";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            model.addAttribute(
                    "editMode",
                    true
            );

            return "hall/form";
        }
    }
}