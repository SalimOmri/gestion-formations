package com.example.formations.service;

import com.example.formations.entities.Apprenant;
import com.example.formations.repository.ApprenantRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprenantService {
    private final ApprenantRepository repo;
    public ApprenantService(ApprenantRepository repo) { this.repo = repo; }

    public List<Apprenant> findAll() { return repo.findAll(); }
    public Optional<Apprenant> findById(Long id) { return repo.findById(id); }
    public long count() { return repo.count(); }
    public Apprenant save(Apprenant a) { return repo.save(a); }

    /** Met à jour les champs saisis ; datePremiereInscription est conservée. */
    @Transactional
    public Apprenant modifier(Long id, Apprenant data) {
        Apprenant a = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Apprenant introuvable."));
        a.setNumero(data.getNumero());
        a.setCin(data.getCin());
        a.setPrenom(data.getPrenom());
        a.setNom(data.getNom());
        a.setDateNaissance(data.getDateNaissance());
        a.setEmail(data.getEmail());
        return repo.save(a);
    }

    @Transactional
    public void supprimer(Long id) {
        Apprenant a = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Apprenant introuvable."));
        int n = a.getInscriptions().size();
        if (n > 0) throw new IllegalStateException("Impossible de supprimer cet apprenant : il a " + n + " inscription(s). Supprimez d’abord ses inscriptions.");
        repo.delete(a);
    }
}
