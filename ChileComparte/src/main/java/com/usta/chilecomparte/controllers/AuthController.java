package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.User;
import com.usta.chilecomparte.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // ── Login ──────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String showLoginForm(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email or password.");
        }

        if (logout != null) {
            model.addAttribute("logoutMessage", "You have logged out successfully.");
        }

        return "login";
    }

    // ── Registro ───────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           RedirectAttributes redirectAttributes) {

        try {

            userService.register(user, "ROLE_USER");

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Account created successfully. Please log in."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "redirect:/register";
        }
    }
}