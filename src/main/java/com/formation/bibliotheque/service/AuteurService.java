package com.formation.bibliotheque.service;


import com.formation.bibliotheque.dao.GenericDAO;
import com.formation.bibliotheque.dao.JpaGenericDao;
import com.formation.bibliotheque.entity.Auteur;

import java.util.List;
import java.util.Optional;

public class AuteurService {

    private final GenericDAO<Auteur, Long> auteurDao;

    public AuteurService() {
        this.auteurDao = new JpaGenericDao<>(Auteur.class);
    }

    public Auteur ajouterAuteur(Auteur auteur) {

        if (auteur == null) {
            throw new IllegalArgumentException("L'auteur ne peut pas être null."
            );
        }

        if (auteur.getNom() == null || auteur.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom de l'auteur est obligatoire."
            );
        }

        return auteurDao.save(auteur);
    }

    public Optional<Auteur> rechercherAuteur(Long id) {
        return auteurDao.findById(id);
    }

    public List<Auteur> listerAuteurs() {
        return auteurDao.findAll();
    }

    public Auteur modifierAuteur(Auteur auteur) {

        if (auteur == null || auteur.getId() == null) {
            throw new IllegalArgumentException("Auteur ou identifiant invalide."
            );
        }

        return auteurDao.update(auteur);
    }

    public void supprimerAuteur(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        auteurDao.deleteById(id);
    }
}