package com.formation.bibliotheque.service;

import com.formation.bibliotheque.dao.GenericDAO;
import com.formation.bibliotheque.dao.JpaGenericDao;
import com.formation.bibliotheque.entity.Auteur;
import com.formation.bibliotheque.entity.Livre;

import java.util.List;
import java.util.Optional;

public class LivreService {

    private final GenericDAO<Livre, Long> livreDao;
    private final GenericDAO<Auteur, Long> auteurDao;

    public LivreService() {
        this.livreDao = new JpaGenericDao<>(Livre.class);
        this.auteurDao = new JpaGenericDao<>(Auteur.class);
    }

    public Livre ajouterLivre(Livre livre) {

        if (livre == null) {
            throw new IllegalArgumentException(
                    "Le livre ne peut pas être null."
            );
        }

        if (livre.getTitre() == null || livre.getTitre().isBlank()) {
            throw new IllegalArgumentException(
                    "Le titre du livre est obligatoire."
            );
        }

        if (livre.getAuteur() == null || livre.getAuteur().getId() == null) {
            throw new IllegalArgumentException(
                    "Un auteur valide est obligatoire."
            );
        }

        Auteur auteur = auteurDao.findById(livre.getAuteur().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cet auteur n'existe pas."
                ));

        livre.setAuteur(auteur);

        return livreDao.save(livre);
    }

    public Optional<Livre> rechercherLivre(Long id) {
        return livreDao.findById(id);
    }

    public List<Livre> listerLivres() {
        return livreDao.findAll();
    }

    public Livre modifierLivre(Livre livre) {

        if (livre == null || livre.getId() == null) {
            throw new IllegalArgumentException(
                    "Livre ou identifiant invalide."
            );
        }

        return livreDao.update(livre);
    }

    public void supprimerLivre(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }

        livreDao.deleteById(id);
    }
}