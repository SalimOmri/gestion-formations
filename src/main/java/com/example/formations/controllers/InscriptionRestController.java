package com.example.formations.controllers;

import com.example.formations.entities.Inscription;
import com.example.formations.service.ApprenantService;
import com.example.formations.service.InscriptionService;
import com.example.formations.service.SessionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inscriptions")
@RequiredArgsConstructor
public class InscriptionRestController {

    private final InscriptionService inscriptions;
    private final ApprenantService apprenants;
    private final SessionService sessions;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Inscription> lister() {
        return inscriptions.findAll();
    }

    /** Corps JSON : {"apprenant":{"id":1},"session":{"id":1}} (dateInscription facultative) */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Inscription creer(@RequestBody Inscription inscription) {
        if (inscription.getApprenant() == null || inscription.getApprenant().getId() == null
                || inscription.getSession() == null || inscription.getSession().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "apprenant.id et session.id obligatoires");
        inscription.setApprenant(apprenants.findById(inscription.getApprenant().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Apprenant introuvable")));
        inscription.setSession(sessions.findById(inscription.getSession().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session introuvable")));
        inscription.setId(null);
        return inscriptions.inscrire(inscription);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        inscriptions.supprimer(id);
    }
}
