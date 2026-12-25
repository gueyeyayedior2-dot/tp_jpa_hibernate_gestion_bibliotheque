package com.formation.bibliotheque.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;



@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "emprunt")

public class Emprunt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String nomEmprunt;
    @Column(nullable = false, length = 100)
    private LocalDate dateEmprunt;
    @Column(nullable = false, length = 100)
    private LocalDate dateRetourPrevue;
    @Column(nullable = false, length = 100)
    private LocalDate dateRetourEffective;
    @Column(nullable = false)
    private StatutEmprunt statut;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "livre_id",nullable = false)
    private Livre livre;




}
