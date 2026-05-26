package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.News;
import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.entities.Testimony.Status;
import com.usta.chilecomparte.models.services.NewsService;
import com.usta.chilecomparte.models.services.TestimonyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/testimonies")
public class AdminTestimonyController {

    @Autowired
    private TestimonyService testimonyService;

    @Autowired
    private NewsService newsService;

    // ── LISTA ───────────────────────────────────────────────────────
    @GetMapping
    public String list(Model model) {

        model.addAttribute("testimonies",        testimonyService.findAll());
        model.addAttribute("pendingTestimonies", testimonyService.findByStatus(Status.PENDING));
        model.addAttribute("totalTestPending",   testimonyService.countByStatus(Status.PENDING));
        model.addAttribute("totalTestPublished", testimonyService.countByStatus(Status.PUBLISHED));
        model.addAttribute("totalTestRejected",  testimonyService.countByStatus(Status.REJECTED));

        // Cargar también noticias para el panel completo
        model.addAttribute("newsList",       newsService.findByStatus(News.Status.PENDING));
        model.addAttribute("currentFilter",  "PENDING");
        model.addAttribute("totalPending",   newsService.countByStatus(News.Status.PENDING));
        model.addAttribute("totalPublished", newsService.countByStatus(News.Status.PUBLISHED));
        model.addAttribute("totalRejected",  newsService.countByStatus(News.Status.REJECTED));

        return "list";
    }

    // ── FORM CREAR (admin crea directo como PUBLISHED) ──────────────
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("testimony", new Testimony());
        return "testimony_form";
    }

    @PostMapping("/new")
    public String create(@ModelAttribute Testimony testimony,
                         RedirectAttributes redirectAttributes) {
        try {
            testimony.setStatus(Status.PUBLISHED);
            testimony.setActive(true);
            testimonyService.save(testimony);
            redirectAttributes.addFlashAttribute("successMessage", "Testimonio creado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ── APROBAR (PENDING → PUBLISHED) ──────────────────────────────
    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            testimonyService.approve(id);
            redirectAttributes.addFlashAttribute("successMessage", "Testimonio aprobado y publicado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ── RECHAZAR (PENDING → REJECTED) ──────────────────────────────
    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            testimonyService.reject(id);
            redirectAttributes.addFlashAttribute("successMessage", "Testimonio rechazado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ── EDITAR ─────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        return testimonyService.findById(id)
                .map(t -> { model.addAttribute("testimony", t); return "testimony_form"; })
                .orElse("redirect:/admin/news");
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @ModelAttribute Testimony testimony,
                         RedirectAttributes redirectAttributes) {
        try {
            testimonyService.update(id, testimony);
            redirectAttributes.addFlashAttribute("successMessage", "Testimonio actualizado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }

    // ── ELIMINAR ───────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            testimonyService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Testimonio eliminado.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/news";
    }
}