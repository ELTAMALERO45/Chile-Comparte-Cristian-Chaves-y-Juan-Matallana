package com.usta.chilecomparte.controllers;

import com.usta.chilecomparte.entities.News;
import com.usta.chilecomparte.models.services.NewsService;
import com.usta.chilecomparte.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NewsController {

    @Autowired
    private NewsService newsService;

    @Autowired
    private UserService userService;

    // ───────── VER NOTICIAS PUBLICADAS (público) ─────────
    @GetMapping("/news")
    public String list(Model model) {
        model.addAttribute("newsList", newsService.findAllPublished());
        return "news_list";
    }

    // ───────── DETALLE DE UNA NOTICIA (público) ─────────
    @GetMapping("/news/{id}")
    public String detail(@PathVariable Long id, Model model) {
        return newsService.findById(id)
                .map(news -> {
                    model.addAttribute("news", news);
                    return "detail";
                })
                .orElse("redirect:/");
    }

    // ───────── FORMULARIO PARA ENVIAR NOTICIA ─────────
    @GetMapping("/user/news/new")
    public String showCreateForm(Model model) {
        model.addAttribute("news", new News());
        return "news_form";
    }

    // ───────── USUARIO ENVÍA NOTICIA (queda PENDING) ─────────
    @PostMapping("/user/news/new")
    public String create(@ModelAttribute News news,
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        try {
            userService.findByEmail(authentication.getName())
                    .ifPresent(news::setAuthor);
            newsService.save(news);
            redirectAttributes.addFlashAttribute("successMessage",
                    "¡Tu noticia fue enviada! El administrador la revisará pronto.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Error al enviar la noticia: " + e.getMessage());
        }
        return "redirect:/";
    }

    // ───────── MIS PUBLICACIONES (usuario ve las suyas) ─────────
    @GetMapping("/user/news")
    public String misNoticias(Authentication authentication, Model model) {
        userService.findByEmail(authentication.getName()).ifPresent(user -> {
            model.addAttribute("newsList", newsService.findByAuthor(user));
            model.addAttribute("userName", user.getName());
        });
        return "user_news";
    }
}