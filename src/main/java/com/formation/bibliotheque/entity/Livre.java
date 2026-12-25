package com.formation.bibliotheque.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "livre")
public class Livre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 200)
    private String titre;
    @Column(nullable = false,unique = true, length = 50)
    private String isbn;
    private int annepublication;
    @Column(nullable = false)
    private boolean disponible = true;
    @ManyToOne
    @JoinColumn(name = "auteur_id",nullable = false)
    private Auteur auteur;



}
