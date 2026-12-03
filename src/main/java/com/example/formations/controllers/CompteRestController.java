package com.example.formations.controllers;

import com.example.formations.service.ApprenantService;
import com.example.formations.service.InscriptionService;
import com.example.formations.service.SessionService;
import com.example.formations.service.ThemeService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CompteRestController {

    private final ThemeService themes;
    private final SessionService sessions;
    private final ApprenantService apprenants;
    private final InscriptionService inscriptions;

    /** Utilisateur connecté (tout compte authentifié). */
    @GetMapping("/moi")
    public Map<String, Object> moi(Authentication authentication) {
        return Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList());
    }

    /** Réservé à ADMIN par la règle /api/admin/** de SecurityConfig. */
    @GetMapping("/admin/stats")
    public Map<String, Long> stats() {
        return Map.of(
                "themes", themes.count(),
                "sessions", sessions.count(),
                "apprenants", apprenants.count(),
                "inscriptions", inscriptions.count());
    }
}
