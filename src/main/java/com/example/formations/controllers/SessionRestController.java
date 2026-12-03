package com.example.formations.controllers;

import com.example.formations.entities.SessionFormation;
import com.example.formations.service.SessionService;
import com.example.formations.service.ThemeService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionRestController {

    private final SessionService sessions;
    private final ThemeService themes;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<SessionFormation> lister() {
        return sessions.findAll();
    }

    /** GET /api/sessions/recherche?themeId=1&du=2026-11-01&au=2026-11-30 */
    @GetMapping("/recherche")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<SessionFormation> rechercher(
            @RequestParam(required = false) Long themeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au) {
        return sessions.rechercher(themeId, du, au);
    }

    /** Corps JSON : {"description":"...","dateDebut":"2026-11-02","dateFin":"2026-11-13","theme":{"id":1}} */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionFormation creer(@Valid @RequestBody SessionFormation session) {
        if (session.getTheme() == null || session.getTheme().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "theme.id obligatoire");
        if (session.getDateFin().isBefore(session.getDateDebut()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dateFin avant dateDebut");
        session.setTheme(themes.findById(session.getTheme().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Thème introuvable")));
        session.setId(null);
        return sessions.save(session);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SessionFormation modifier(@PathVariable Long id, @Valid @RequestBody SessionFormation session) {
        if (session.getTheme() == null || session.getTheme().getId() == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "theme.id obligatoire");
        session.setTheme(themes.findById(session.getTheme().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Thème introuvable")));
        return sessions.modifier(id, session);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        sessions.supprimer(id);
    }
}
