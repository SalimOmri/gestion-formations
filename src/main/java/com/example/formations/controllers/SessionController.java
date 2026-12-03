package com.example.formations.controllers;

import com.example.formations.entities.SessionFormation;
import com.example.formations.entities.ThemeFormation;
import com.example.formations.service.SessionService;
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
@RequestMapping("/sessions")
public class SessionController {
    private final SessionService sessions;
    private final ThemeService themes;
    public SessionController(SessionService sessions, ThemeService themes) {
        this.sessions = sessions; this.themes = themes;
    }

    private SessionFormation nouvelle() {
        SessionFormation s = new SessionFormation();
        s.setTheme(new ThemeFormation());
        return s;
    }

    private void remplir(Model m, SessionFormation form) {
        m.addAttribute("sessionForm", form);
        m.addAttribute("liste", sessions.findAll());
        m.addAttribute("themes", themes.findAll());
    }

    @GetMapping
    public String liste(Model m) {
        remplir(m, nouvelle());
        return "sessions";
    }

    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasRole('ADMIN')")
    public String modifier(@PathVariable Long id, Model m) {
        remplir(m, sessions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "sessions";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String enregistrer(@ModelAttribute("sessionForm") SessionFormation f, RedirectAttributes ra) {
        try {
            if (f.getId() == null) { sessions.save(f); ra.addFlashAttribute("message", "Session créée."); }
            else { sessions.modifier(f.getId(), f); ra.addFlashAttribute("message", "Session modifiée."); }
        } catch (NoSuchElementException | IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/sessions";
    }

    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            sessions.supprimer(id);
            ra.addFlashAttribute("message", "Session supprimée.");
        } catch (NoSuchElementException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/sessions";
    }
}
