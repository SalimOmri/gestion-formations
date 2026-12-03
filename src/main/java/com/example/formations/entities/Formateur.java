package com.example.formations.entities;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Getter @Setter
public class Formateur extends Personne {
    private String grade;
    private String fonction;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate datePremiereFormation;
    @JsonIgnore
    @OneToMany(mappedBy = "formateur")
    private List<SessionFormation> sessions = new ArrayList<>();
}
