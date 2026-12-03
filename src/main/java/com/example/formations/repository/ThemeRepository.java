package com.example.formations.repository;

import com.example.formations.entities.ThemeFormation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThemeRepository extends JpaRepository<ThemeFormation, Long> {}
