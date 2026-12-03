package com.example.formations.service;

import com.example.formations.entities.Apprenant;
import com.example.formations.entities.Inscription;
import com.example.formations.repository.ApprenantRepository;
import com.example.formations.repository.InscriptionRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InscriptionService {
    private final InscriptionRepository repo;
    private final ApprenantRepository apprenants;
    public InscriptionService(InscriptionRepository repo, ApprenantRepository apprenants) {
        this.repo = repo; this.apprenants = apprenants;
    }

    @Transactional(readOnly = true)
    public List<Inscription> findAll() {
        List<Inscription> l = repo.findAll();
        l.forEach(i -> { i.getApprenant().getNom(); i.getSession().getDescription(); });
        return l;
    }

    public Optional<Inscription> findById(Long id) { return repo.findById(id); }
    public long count() { return repo.count(); }

    @Transactional
    public Inscription inscrire(Inscription i) {
        Apprenant a = apprenants.findById(i.getApprenant().getId())
                .orElseThrow(() -> new NoSuchElementException("Apprenant introuvable."));
        if (a.getDatePremiereInscription() == null) a.setDatePremiereInscription(i.getDateInscription());
        return repo.save(i);
    }

    @Transactional
    public Inscription modifier(Long id, Inscription data) {
        Inscription i = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Inscription introuvable."));
        i.setApprenant(data.getApprenant());
        i.setSession(data.getSession());
        i.setDateInscription(data.getDateInscription());
        return repo.save(i);
    }

    @Transactional
    public void supprimer(Long id) {
        if (!repo.existsById(id)) throw new NoSuchElementException("Inscription introuvable.");
        repo.deleteById(id);
    }
}
