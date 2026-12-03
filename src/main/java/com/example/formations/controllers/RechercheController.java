package com.example.formations.controllers;

import com.example.formations.service.SessionService;
import com.example.formations.service.ThemeService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RechercheController {
    private final SessionService sessions;
    private final ThemeService themes;
    public RechercheController(SessionService sessions, ThemeService themes) {
        this.sessions = sessions; this.themes = themes;
    }

    @GetMapping("/recherche")
    public String rechercher(@RequestParam(required = false) Long themeId,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                             @RequestParam(required = false) String s,
                             Model m) {
        m.addAttribute("themes", themes.findAll());
        m.addAttribute("themeId", themeId);
        m.addAttribute("du", du);
        m.addAttribute("au", au);
        if (s != null) m.addAttribute("resultats", sessions.rechercher(themeId, du, au));
        return "recherche";
    }
}
