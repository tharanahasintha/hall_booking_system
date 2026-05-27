package com.itmd.hall_booking_system.controller;

import com.itmd.hall_booking_system.service.ApiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private ApiService apiService;

    @GetMapping("/")
    public String root() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {

        if (session.getAttribute("token") != null) {
            return "redirect:/dashboard";
        }

        return "login";
    }

    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            Model model
    ) {

        try {

            Map response =
                    apiService.signIn(username, password);

            if (response.get("token") != null) {

                session.setAttribute(
                        "token",
                        response.get("token")
                );

                session.setAttribute(
                        "username",
                        response.get("username")
                );

                session.setAttribute(
                        "userId",
                        response.get("userId")
                );

                List roles =
                        (List) response.get("roles");

                if (roles != null && !roles.isEmpty()) {

                    session.setAttribute(
                            "role",
                            roles.get(0)
                    );
                }

                return "redirect:/dashboard";
            }

            model.addAttribute(
                    "error",
                    "Invalid username or password"
            );

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session) {

        if (session.getAttribute("token") == null) {
            return "redirect:/login";
        }

        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/login";
    }
}