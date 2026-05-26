package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.News.Status;
import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.models.services.NewsService;
import com.usta.chilecomparte.models.services.TestimonyService;
import com.usta.chilecomparte.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/news")
public class AdminNewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private UserService userService;

    @Autowired
    private TestimonyService testimonyService;

    // ───────── PANEL ─────────
    @GetMapping
    public String list(
            @RequestParam(value = "filter", defaultValue = "PENDING") String filter,
            Model model) {

        Status status;
        try {
            status = Status.valueOf(filter);
        } catch (IllegalArgumentException e) {
            status = Status.PENDING;
        }

        // Noticias
        model.addAttribute("newsList",       newsService.findByStatus(status));
        model.addAttribute("currentFilter",  filter);
        model.addAttribute("totalPending",   newsService.countByStatus(Status.PENDING));
        model.addAttribute("totalPublished", newsService.countByStatus(Status.PUBLISHED));
        model.addAttribute("totalRejected",  newsService.countByStatus(Status.REJECTED));

        // Testimonios
        model.addAttribute("testimonies",        testimonyService.findAll());
        model.addAttribute("pendingTestimonies", testimonyService.findByStatus(Testimony.Status.PENDING)); // ← clave

        return "list";
    }

    // ───────── APROBAR NOTICIA ─────────
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            newsService.approve(id);
            redirectAttributes.addFlashAttribute("successMessage", "Noticia aprobada y publicada.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ───────── RECHAZAR NOTICIA ─────────
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            newsService.reject(id);
            redirectAttributes.addFlashAttribute("successMessage", "Noticia rechazada.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ───────── ELIMINAR NOTICIA ─────────
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            newsService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Noticia eliminada.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }
}