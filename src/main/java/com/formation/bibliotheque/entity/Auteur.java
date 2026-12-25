package com.formation.bibliotheque.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "auteur")

public class Auteur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 220)
    private String nom;
    @Column(nullable = false, length = 100)
    private String prenom;
    @Column(nullable = false, length = 100)
    private String nationalite;

    @OneToMany(mappedBy = "auteur")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Livre> livres;



}
