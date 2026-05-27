package com.itmd.hall_booking_system.controller;

import com.itmd.hall_booking_system.service.ApiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private ApiService apiService;

    @GetMapping
    public String listBookings(
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Object bookings =
                    apiService.getAllBookings(token);

            model.addAttribute(
                    "bookings",
                    bookings
            );

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "booking/list";
    }

    @GetMapping("/new")
    public String createBookingForm(
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        try {

            Object halls =
                    apiService.getAllActiveHalls(token);

            model.addAttribute("halls", halls);

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "booking/form";
    }

    @PostMapping("/new")
    public String saveBooking(
            @RequestParam String reservedDate,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam String bookingFor,
            @RequestParam int expectedParticipants,
            @RequestParam(required = false)
            String specialRequirements,
            @RequestParam String hallId,
            HttpSession session,
            Model model
    ) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        String token =
                session.getAttribute("token").toString();

        String userId =
                session.getAttribute("userId").toString();

        try {

            Map<String, Object> body =
                    new LinkedHashMap<>();

            body.put("reservedDate", reservedDate);
            body.put("startTime", startTime);
            body.put("endTime", endTime);
            body.put("bookingFor", bookingFor);
            body.put("expectedParticipants",
                    expectedParticipants);

            body.put(
                    "specialRequirements",
                    specialRequirements != null
                            ? specialRequirements
                            : ""
            );

            body.put(
                    "hall",
                    Map.of("id", hallId)
            );

            body.put(
                    "requestedBy",
                    Map.of("userId", userId)
            );

            body.put(
                    "createdAt",
                    LocalDateTime.now()
                            .format(
                                    DateTimeFormatter
                                            .ISO_LOCAL_DATE_TIME
                            )
            );

            apiService.saveBooking(body, token);

            return "redirect:/bookings?success=Booking saved";

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            return "booking/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editBookingForm(
            @PathVariable String id,
            HttpSession session,
            Model model
    ) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        String token = session.getAttribute("token").toString();
        try {
            Object booking = apiService.getBookingById(id, token);
            Object halls = apiService.getAllActiveHalls(token);
            model.addAttribute("booking", booking);
            model.addAttribute("halls", halls);
            model.addAttribute("editMode", true);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        return "booking/form";
    }

    @PostMapping("/edit")
    public String updateBooking(
            @RequestParam String id,
            @RequestParam String reservedDate,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam String bookingFor,
            @RequestParam int expectedParticipants,
            @RequestParam(required = false) String specialRequirements,
            @RequestParam String hallId,
            HttpSession session,
            Model model
    ) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        String token = session.getAttribute("token").toString();
        String userId = session.getAttribute("userId").toString();
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("id", id);
            body.put("reservedDate", reservedDate);
            body.put("startTime", startTime);
            body.put("endTime", endTime);
            body.put("bookingFor", bookingFor);
            body.put("expectedParticipants", expectedParticipants);
            body.put("specialRequirements", specialRequirements != null ? specialRequirements : "");
            body.put("hall", Map.of("id", hallId));
            body.put("requestedBy", Map.of("userId", userId));
            body.put("createdAt", "2026-05-25T14:30:00");
            apiService.updateBooking(body, token);
            return "redirect:/bookings?success=Booking updated";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editMode", true);
            return "booking/form";
        }
    }

    @PostMapping("/verify/{id}")
    public String verifyBooking(
            @PathVariable String id,
            HttpSession session
    ) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        String token = session.getAttribute("token").toString();
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("id", id);
            body.put("status", true);
            body.put("updatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            apiService.updateBookingStatus(body, token);
        } catch (Exception ignored) {}
        return "redirect:/bookings?success=Booking verified";
    }

    @PostMapping("/cancel/{id}")
    public String cancelBooking(
            @PathVariable String id,
            HttpSession session
    ) {
        if (session.getAttribute("token") == null) return "redirect:/login";
        String token = session.getAttribute("token").toString();
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("id", id);
            body.put("status", false);
            body.put("updatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            apiService.updateBookingStatus(body, token);
        } catch (Exception ignored) {}
        return "redirect:/bookings?success=Booking cancelled";
    }
}