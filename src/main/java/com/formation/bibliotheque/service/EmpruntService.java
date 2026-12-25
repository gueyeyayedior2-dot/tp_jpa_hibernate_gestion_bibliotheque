package com.formation.bibliotheque.service;

import com.formation.bibliotheque.config.JPAConfig;
import com.formation.bibliotheque.entity.StatutEmprunt;
import jakarta.persistence.EntityManager;
import com.formation.bibliotheque.entity.Emprunt;
import com.formation.bibliotheque.entity.Livre;


import java.time.LocalDate;
import java.util.List;

public class EmpruntService {

    public static final int DUREE_EMPRUNT_JOURS = 14;
    public Emprunt emprunter(Long livreId, String nomEmprunteur) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();

            Livre livre = em.find(Livre.class, livreId);
            if (livre == null) throw new IllegalArgumentException("Livre introuvable : " + livreId);
            if (nomEmprunteur == null || nomEmprunteur.isBlank()) throw new IllegalArgumentException("Le nom de l'emprunteur est obligatoire");
            if (!livre.isDisponible()) throw new IllegalStateException("Le livre « " + livre.getTitre() + " » est déjà emprunté");

            LocalDate aujourdhui = LocalDate.now();
            Emprunt emprunt = new Emprunt();
            emprunt.setLivre(livre);
            emprunt.setNomEmprunt(nomEmprunteur.trim());
            emprunt.setDateEmprunt(aujourdhui);
            emprunt.setDateRetourPrevue(aujourdhui.plusDays(DUREE_EMPRUNT_JOURS));
            emprunt.setStatut(StatutEmprunt.EN_COURS);
            livre.setDisponible(false);
            em.persist(emprunt);

            em.getTransaction().commit();
            return emprunt;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    public Emprunt rendre(Long empruntId) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();

            Emprunt emprunt = em.find(Emprunt.class, empruntId);
            if (emprunt == null) throw new IllegalArgumentException("Emprunt introuvable : " + empruntId);
            if (emprunt.getDateRetourEffective() != null) throw new IllegalStateException("Cet emprunt a déjà été rendu");

            LocalDate aujourdhui = LocalDate.now();
            emprunt.setDateRetourEffective(aujourdhui);
            emprunt.setStatut(aujourdhui.isAfter(emprunt.getDateRetourPrevue()) ? StatutEmprunt.RETOURNE : StatutEmprunt.EN_RETARD);
            emprunt.getLivre().setDisponible(true);

            em.getTransaction().commit();
            return emprunt;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Emprunt> empruntsEnCours() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Emprunt e JOIN FETCH e.livre " +
                            "WHERE e.dateRetourEffective IS NULL", Emprunt.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }
    public List<Emprunt> empruntsEnRetard() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Emprunt e JOIN FETCH e.livre " +
                                    "WHERE e.dateRetourEffective IS NULL AND e.dateRetourPrevue < :aujourdhui", Emprunt.class)
                    .setParameter("aujourdhui", LocalDate.now())
                    .getResultList();
        } finally {
            em.close();
        }
    }
    public List<Emprunt> empruntsDe(String nomEmprunteur) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Emprunt e JOIN FETCH e.livre " + "WHERE LOWER(e.nomEmprunt) LIKE LOWER(:nom) ORDER BY e.dateEmprunt DESC", Emprunt.class)
                    .setParameter("nom", "%" + nomEmprunteur.trim() + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }
}