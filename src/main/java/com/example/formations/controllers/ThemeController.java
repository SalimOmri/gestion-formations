package com.example.formations.controllers;

import com.example.formations.entities.ThemeFormation;
import com.example.formations.service.ThemeService;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/themes")
public class ThemeController {
    private final ThemeService service;
    public ThemeController(ThemeService service) { this.service = service; }

    private void remplir(Model m, ThemeFormation form) {
        m.addAttribute("liste", service.findAll());
        m.addAttribute("themeForm", form);
    }

    @GetMapping
    public String liste(Model m) {
        remplir(m, new ThemeFormation());
        return "themes";
    }

    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasRole('ADMIN')")
    public String modifier(@PathVariable Long id, Model m) {
        remplir(m, service.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "themes";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String enregistrer(@ModelAttribute("themeForm") ThemeFormation f, RedirectAttributes ra) {
        try {
            if (f.getId() == null) { service.save(f); ra.addFlashAttribute("message", "Thème créé."); }
            else { service.modifier(f.getId(), f); ra.addFlashAttribute("message", "Thème modifié."); }
        } catch (NoSuchElementException | IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/themes";
    }

    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("message", "Thème supprimé.");
        } catch (NoSuchElementException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/themes";
    }
}
