package com.example.formations.service;

import com.example.formations.entities.ThemeFormation;
import com.example.formations.repository.ThemeRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ThemeService {
    private final ThemeRepository repo;
    public ThemeService(ThemeRepository repo) { this.repo = repo; }

    public List<ThemeFormation> findAll() { return repo.findAll(); }
    public Optional<ThemeFormation> findById(Long id) { return repo.findById(id); }
    public long count() { return repo.count(); }
    public ThemeFormation save(ThemeFormation t) { return repo.save(t); }

    @Transactional
    public ThemeFormation modifier(Long id, ThemeFormation data) {
        ThemeFormation t = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Thème introuvable."));
        t.setTheme(data.getTheme());
        t.setMotsCles(data.getMotsCles());
        return repo.save(t);
    }

    @Transactional
    public void supprimer(Long id) {
        ThemeFormation t = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Thème introuvable."));
        int n = t.getSessions().size();
        if (n > 0) throw new IllegalStateException("Impossible de supprimer ce thème : il est utilisé par " + n + " session(s).");
        repo.delete(t);
    }
}
