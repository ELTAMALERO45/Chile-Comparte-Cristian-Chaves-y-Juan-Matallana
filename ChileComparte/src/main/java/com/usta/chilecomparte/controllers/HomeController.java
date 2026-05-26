package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.ContactRequest;
import com.usta.chilecomparte.entities.Testimony;
import com.usta.chilecomparte.models.services.ContactRequestService;
import com.usta.chilecomparte.models.services.NewsService;
import com.usta.chilecomparte.models.services.TestimonyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
public class HomeController {

    private final NewsService newsService;
    private final TestimonyService testimonyService;
    private final ContactRequestService contactRequestService;

    public HomeController(NewsService newsService,
                          TestimonyService testimonyService,
                          ContactRequestService contactRequestService) {
        this.newsService = newsService;
        this.testimonyService = testimonyService;
        this.contactRequestService = contactRequestService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("latestNews", newsService.findRandomPublished(3));

        // Obtener todos los activos, mezclarlos y tomar 3
        List<Testimony> allActive = testimonyService.findAllActive();
        Collections.shuffle(allActive);
        List<Testimony> random3 = allActive.size() > 3 ? allActive.subList(0, 3) : allActive;
        model.addAttribute("testimonies", random3);

        model.addAttribute("contactRequest", new ContactRequest());
        return "index";
    }

    @GetMapping("/donation")
    public String donation() {
        return "donation";
    }

    @PostMapping("/contact")
    public String submitContact(@ModelAttribute ContactRequest contactRequest,
                                RedirectAttributes redirectAttributes) {
        try {
            contactRequestService.save(contactRequest);
            return "redirect:/?sent=true#contacto";
        } catch (Exception e) {
            return "redirect:/?error=true#contacto";
        }
    }
}