package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.models.services.ContactRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/contact-requests")
public class AdminContactRequestController {

    @Autowired
    private ContactRequestService contactRequestService;

    // ── Listado ────────────────────────────────────────────────────────────────

    @GetMapping
    public String list(Model model) {
        model.addAttribute("contactRequests", contactRequestService.findAll());
        model.addAttribute("unreadCount", contactRequestService.countUnread());
        return "admin/contact-requests/list"; // templates/admin/contact-requests/list.html
    }

    // ── Detalle ────────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        return contactRequestService.findById(id)
                .map(contactRequest -> {
                    // Marcar como leída automáticamente al abrir el detalle
                    if (!contactRequest.getRead()) {
                        contactRequestService.markAsRead(id);
                        contactRequest.setRead(true);
                    }
                    model.addAttribute("contactRequest", contactRequest);
                    return "admin/contact-requests/detail"; // templates/admin/contact-requests/detail.html
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("errorMessage", "Contact request not found.");
                    return "redirect:/admin/contact-requests";
                });
    }

    // ── Marcar como leída ──────────────────────────────────────────────────────

    @PostMapping("/{id}/mark-read")
    public String markAsRead(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            contactRequestService.markAsRead(id);
            redirectAttributes.addFlashAttribute("successMessage", "Marked as read.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/contact-requests";
    }

    // ── Eliminar ───────────────────────────────────────────────────────────────

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            contactRequestService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Contact request deleted.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/contact-requests";
    }
}