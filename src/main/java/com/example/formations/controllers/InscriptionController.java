package com.example.formations.controllers;

import com.example.formations.entities.Apprenant;
import com.example.formations.entities.Inscription;
import com.example.formations.entities.SessionFormation;
import com.example.formations.service.ApprenantService;
import com.example.formations.service.InscriptionService;
import com.example.formations.service.SessionService;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inscriptions")
public class InscriptionController {
    private final InscriptionService inscriptions;
    private final ApprenantService apprenants;
    private final SessionService sessions;
    public InscriptionController(InscriptionService i, ApprenantService a, SessionService s) {
        this.inscriptions = i; this.apprenants = a; this.sessions = s;
    }

    private Inscription nouvelle() {
        Inscription i = new Inscription();
        i.setApprenant(new Apprenant());
        i.setSession(new SessionFormation());
        return i;
    }

    private void remplir(Model m, Inscription form) {
        m.addAttribute("inscription", form);
        m.addAttribute("liste", inscriptions.findAll());
        m.addAttribute("apprenants", apprenants.findAll());
        m.addAttribute("sessions", sessions.findAll());
    }

    @GetMapping
    public String liste(Model m) {
        remplir(m, nouvelle());
        return "inscriptions";
    }

    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasRole('ADMIN')")
    public String modifier(@PathVariable Long id, Model m) {
        remplir(m, inscriptions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "inscriptions";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String enregistrer(@ModelAttribute("inscription") Inscription f, RedirectAttributes ra) {
        try {
            if (f.getId() == null) { inscriptions.inscrire(f); ra.addFlashAttribute("message", "Inscription enregistrée."); }
            else { inscriptions.modifier(f.getId(), f); ra.addFlashAttribute("message", "Inscription modifiée."); }
        } catch (NoSuchElementException | IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/inscriptions";
    }

    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inscriptions.supprimer(id);
            ra.addFlashAttribute("message", "Inscription supprimée.");
        } catch (NoSuchElementException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/inscriptions";
    }
}
