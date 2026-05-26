package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.models.services.TestimonyService;
import com.usta.chilecomparte.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user/testimony")
public class UserTestimonyController {

    @Autowired
    private TestimonyService testimonyService;

    @Autowired
    private UserService userService;

    // ── FORMULARIO ─────────────────────────────────────────────────
    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("testimony", new Testimony());
        return "user_testimony_form";
    }

    // ── ENVIAR TESTIMONIO (queda PENDING) ──────────────────────────
    @PostMapping("/new")
    public String submit(@ModelAttribute Testimony testimony,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        try {
            userService.findByEmail(authentication.getName())
                    .ifPresent(testimony::setAuthor);

            // save() fija PENDING automáticamente en TestimonyServiceImpl
            testimonyService.save(testimony);
            redirectAttributes.addFlashAttribute("successMessage",
                    "¡Tu testimonio fue enviado! El administrador lo revisará pronto.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error al enviar el testimonio: " + e.getMessage());
        }
        return "redirect:/";
    }
}