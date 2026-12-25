package com.formation.bibliotheque.ui;

import com.formation.bibliotheque.config.JPAConfig;
import com.formation.bibliotheque.entity.Auteur;
import com.formation.bibliotheque.entity.Emprunt;
import com.formation.bibliotheque.entity.Livre;
import com.formation.bibliotheque.service.AuteurService;
import com.formation.bibliotheque.service.LivreService;
import com.formation.bibliotheque.service.EmpruntService;

import java.util.List;
import java.util.Scanner;

public class MenuPrincipal {

    private final Scanner scanner = new Scanner(System.in);
    private final AuteurService auteurService = new AuteurService();
    private final LivreService livreService = new LivreService();
    private final EmpruntService empruntService = new EmpruntService();

    public static void main(String[] args) {
        try {
            new MenuPrincipal().demarrer();
        } finally {
            JPAConfig.closeEntityManager();
        }
    }

    public void demarrer() {
        boolean continuer = true;
        while (continuer) {
            afficherMenu();
            String choix = scanner.nextLine().trim();
            try {
                switch (choix) {
                    case "1" -> ajouterAuteur();
                    case "2" -> listerAuteurs();
                    case "3" -> ajouterLivre();
                    case "4" -> listerLivres();
                    case "5" -> emprunter();
                    case "6" -> rendre();
                    case "7" -> afficherEmprunts(empruntService.empruntsEnCours());
                    case "8" -> afficherEmprunts(empruntService.empruntsEnRetard());
                    case "9" -> afficherEmprunts(empruntService.empruntsDe(lire("Nom de l'emprunteur : ")));
                    case "0" -> continuer = false;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (RuntimeException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
        System.out.println("Au revoir !");
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("===== BIBLIOTHÈQUE =====");
        System.out.println("1. Ajouter un auteur");
        System.out.println("2. Lister les auteurs");
        System.out.println("3. Ajouter un livre");
        System.out.println("4. Lister les livres");
        System.out.println("5. Emprunter un livre");
        System.out.println("6. Rendre un livre");
        System.out.println("7. Emprunts en cours");
        System.out.println("8. Emprunts en retard");
        System.out.println("9. Emprunts d'une personne");
        System.out.println("0. Quitter");
        System.out.print("Votre choix : ");
    }


    private void ajouterAuteur() {
        String nom = lire("Nom : ");
        String prenom = lire("Prénom : ");
        String nationalite = lire("Nationalité : ");
        Auteur nouvelAuteur = new Auteur();
        nouvelAuteur.setNom(nom);
        nouvelAuteur.setPrenom(prenom);
        nouvelAuteur.setNationalite(nationalite);
        Auteur auteur = auteurService.ajouterAuteur(nouvelAuteur);
        System.out.println("Auteur ajouté : " + auteur);
    }

    private void listerAuteurs() {
        List<Auteur> auteurs = auteurService.listerAuteurs();
        if (auteurs.isEmpty()) {
            System.out.println("Aucun auteur.");
            return;
        }
        auteurs.forEach(System.out::println);
    }


    private void ajouterLivre() {
        String titre = lire("Titre : ");
        String isbn = lire("ISBN : ");
        int annee = lireEntier("Année de publication : ");
        Long auteurId = lireLong("Id de l'auteur : ");
        Auteur auteur = auteurService.rechercherAuteur(auteurId)
                .orElseThrow(() -> new IllegalArgumentException("Auteur introuvable : " + auteurId));
        Livre nouveauLivre = new Livre();
        nouveauLivre.setTitre(titre);
        nouveauLivre.setIsbn(isbn);
        nouveauLivre.setAnnepublication(annee);
        nouveauLivre.setAuteur(auteur);
        Livre livre = livreService.ajouterLivre(nouveauLivre);
        System.out.println("Livre ajouté avec l'id " + livre.getId());
    }

    private void listerLivres() {
        List<Livre> livres = livreService.listerLivres();
        if (livres.isEmpty()) {
            System.out.println("Aucun livre.");
            return;
        }
        for (Livre l : livres) {
            System.out.printf("#%d  %s  (ISBN %s)  auteur #%d  %s%n",
                    l.getId(), l.getTitre(), l.getIsbn(), l.getAuteur().getId(),
                    l.isDisponible() ? "disponible" : "emprunté");
        }
    }


    private void emprunter() {
        Long livreId = lireLong("Id du livre : ");
        String nom = lire("Nom de l'emprunteur : ");
        Emprunt e = empruntService.emprunter(livreId, nom);
        System.out.println("Emprunt #" + e.getId() + " enregistré, retour prévu le " + e.getDateRetourPrevue());
    }

    private void rendre() {
        Long empruntId = lireLong("Id de l'emprunt : ");
        Emprunt e = empruntService.rendre(empruntId);
        System.out.println("Emprunt #" + e.getId() + " rendu (" + e.getStatut() + ")");
    }

    private void afficherEmprunts(List<Emprunt> emprunts) {
        if (emprunts.isEmpty()) {
            System.out.println("Aucun emprunt.");
            return;
        }
        for (Emprunt e : emprunts) {
            System.out.printf("#%d  « %s »  par %s  du %s au %s  [%s]%n",
                    e.getId(), e.getLivre().getTitre(), e.getNomEmprunt(),
                    e.getDateEmprunt(), e.getDateRetourPrevue(), e.getStatut());
        }
    }

    private String lire(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private int lireEntier(String message) {
        while (true) {
            try {
                return Integer.parseInt(lire(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un nombre entier.");
            }
        }
    }

    private Long lireLong(String message) {
        while (true) {
            try {
                return Long.parseLong(lire(message));
            } catch (NumberFormatException e) {
                System.out.println("Veuillez saisir un identifiant numérique.");
            }
        }
    }
}