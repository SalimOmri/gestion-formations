package com.example.formations.service;

import com.example.formations.entities.SessionFormation;
import com.example.formations.repository.SessionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SessionService {
    private final SessionRepository repo;
    public SessionService(SessionRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<SessionFormation> findAll() {
        List<SessionFormation> l = repo.findAll();
        l.forEach(s -> s.getTheme().getTheme());
        return l;
    }

    public Optional<SessionFormation> findById(Long id) { return repo.findById(id); }
    public long count() { return repo.count(); }

    private void verifier(SessionFormation s) {
        if (s.getDateDebut() != null && s.getDateFin() != null && s.getDateFin().isBefore(s.getDateDebut()))
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début.");
    }

    public SessionFormation save(SessionFormation s) {
        verifier(s);
        return repo.save(s);
    }

    @Transactional
    public SessionFormation modifier(Long id, SessionFormation data) {
        verifier(data);
        SessionFormation s = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Session introuvable."));
        s.setDescription(data.getDescription());
        s.setDateDebut(data.getDateDebut());
        s.setDateFin(data.getDateFin());
        s.setTheme(data.getTheme());
        return repo.save(s);
    }

    @Transactional
    public void supprimer(Long id) {
        SessionFormation s = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Session introuvable."));
        int n = s.getInscriptions().size();
        if (n > 0) throw new IllegalStateException("Impossible de supprimer cette session : " + n + " apprenant(s) y sont inscrits.");
        repo.delete(s);
    }

    @Transactional(readOnly = true)
    public List<SessionFormation> rechercher(Long themeId, LocalDate du, LocalDate au) {
        LocalDate d = du != null ? du : LocalDate.of(1900, 1, 1);
        LocalDate f = au != null ? au : LocalDate.of(2999, 12, 31);
        List<SessionFormation> res = themeId != null
            ? repo.findByTheme_IdAndDateDebutGreaterThanEqualAndDateFinLessThanEqual(themeId, d, f)
            : repo.findByDateDebutGreaterThanEqualAndDateFinLessThanEqual(d, f);
        res.forEach(s -> { s.getTheme().getTheme(); s.getInscriptions().size(); });
        return res;
    }
}
