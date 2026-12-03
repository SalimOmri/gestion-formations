package com.example.formations.controllers;

import com.example.formations.entities.ThemeFormation;
import com.example.formations.service.ThemeService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ThemeRestController {

    private final ThemeService service;

    /** Public (permitAll) : seuls les intitulés sont exposés. */
    @GetMapping("/public/themes")
    public List<String> catalogue() {
        return service.findAll().stream().map(ThemeFormation::getTheme).toList();
    }

    @GetMapping("/themes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<ThemeFormation> lister() {
        return service.findAll();
    }

    @GetMapping("/themes/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ThemeFormation trouver(@PathVariable Long id) {
        return service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Thème introuvable"));
    }

    @PostMapping("/themes")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ThemeFormation creer(@Valid @RequestBody ThemeFormation theme) {
        theme.setId(null);
        return service.save(theme);
    }

    @PutMapping("/themes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ThemeFormation modifier(@PathVariable Long id, @Valid @RequestBody ThemeFormation theme) {
        return service.modifier(id, theme);
    }

    @DeleteMapping("/themes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
