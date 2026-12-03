package com.example.formations.entities;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Getter @Setter
public class Apprenant extends Personne {
    @NotBlank
    private String numero;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datePremiereInscription;
    @JsonIgnore
    @OneToMany(mappedBy = "apprenant")
    private List<Inscription> inscriptions = new ArrayList<>();
}
