package com.example.formations.repository;

import com.example.formations.entities.SessionFormation;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SessionRepository extends JpaRepository<SessionFormation, Long> {
    List<SessionFormation> findByTheme_IdAndDateDebutGreaterThanEqualAndDateFinLessThanEqual(
            Long themeId, LocalDate du, LocalDate au);
    List<SessionFormation> findByDateDebutGreaterThanEqualAndDateFinLessThanEqual(LocalDate du, LocalDate au);
}
