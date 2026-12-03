package com.example.formations.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Getter @Setter
public class Inscription {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateInscription = LocalDate.now();
    @ManyToOne(optional = false)
    private Apprenant apprenant;
    @ManyToOne(optional = false)
    private SessionFormation session;
}
