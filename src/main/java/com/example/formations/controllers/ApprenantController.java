package com.example.formations.controllers;

import com.example.formations.entities.Apprenant;
import com.example.formations.service.ApprenantService;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/apprenants")
public class ApprenantController {
    private final ApprenantService service;
    public ApprenantController(ApprenantService service) { this.service = service; }

    private void remplir(Model m, Apprenant form) {
        m.addAttribute("liste", service.findAll());
        m.addAttribute("apprenant", form);
    }

    @GetMapping
    public String liste(Model m) {
        remplir(m, new Apprenant());
        return "apprenants";
    }

    @GetMapping("/{id}/modifier")
    @PreAuthorize("hasRole('ADMIN')")
    public String modifier(@PathVariable Long id, Model m) {
        remplir(m, service.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "apprenants";
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String enregistrer(@ModelAttribute("apprenant") Apprenant f, RedirectAttributes ra) {
        try {
            if (f.getId() == null) { service.save(f); ra.addFlashAttribute("message", "Apprenant ajouté."); }
            else { service.modifier(f.getId(), f); ra.addFlashAttribute("message", "Apprenant modifié."); }
        } catch (NoSuchElementException | IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/apprenants";
    }

    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('ADMIN')")
    public String supprimer(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.supprimer(id);
            ra.addFlashAttribute("message", "Apprenant supprimé.");
        } catch (NoSuchElementException | IllegalStateException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/apprenants";
    }
}
