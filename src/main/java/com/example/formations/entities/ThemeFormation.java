package com.example.formations.entities;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter @Setter
public class ThemeFormation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    private String theme;
    private String motsCles;
    @JsonIgnore
    @OneToMany(mappedBy = "theme")
    private List<SessionFormation> sessions = new ArrayList<>();
}
