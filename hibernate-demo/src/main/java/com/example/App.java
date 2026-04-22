package com.example;

import com.example.model.Categorie;
import com.example.model.Produit;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.List;

public class App {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hibernate-demo");

        // ── TP de base ──────────────────────────────────────────────
        insererProduits(emf);
        lireProduits(emf);

        // ── Exercices supplémentaires ────────────────────────────────
        // Ex 1 : Mettre à jour le prix d'un produit
        mettreAJourPrix(emf, 1L, new BigDecimal("850.00"));

        // Ex 2 : Supprimer un produit
        supprimerProduit(emf, 3L);

        // Ex 3 : Catégories + relation ManyToOne
        insererAvecCategories(emf);

        // Ex 4 : Recherche par plage de prix
        rechercherParPlageDePrix(emf, new BigDecimal("200.00"), new BigDecimal("600.00"));

        emf.close();
    }

    // ── TP Base ──────────────────────────────────────────────────────

    private static void insererProduits(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            em.persist(new Produit("Laptop",     new BigDecimal("999.99")));
            em.persist(new Produit("Smartphone", new BigDecimal("499.99")));
            em.persist(new Produit("Tablette",   new BigDecimal("299.99")));

            em.getTransaction().commit();
            System.out.println("\n✅ Produits insérés avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    private static void lireProduits(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Produit> produits = em
                .createQuery("SELECT p FROM Produit p", Produit.class)
                .getResultList();

            System.out.println("\n📋 Liste des produits :");
            produits.forEach(System.out::println);

            System.out.println("\n🔍 Recherche du produit avec ID=2 :");
            Produit p = em.find(Produit.class, 2L);
            System.out.println(p != null ? p : "Produit non trouvé");
        } finally {
            em.close();
        }
    }

    // ── Exercice 1 : Mise à jour du prix ─────────────────────────────

    private static void mettreAJourPrix(EntityManagerFactory emf, Long id, BigDecimal nouveauPrix) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Produit p = em.find(Produit.class, id);
            if (p != null) {
                BigDecimal ancienPrix = p.getPrix();
                p.setPrix(nouveauPrix);
                // pas besoin de persist() : p est dans le contexte de persistance (managed)
                em.getTransaction().commit();
                System.out.println("\n✏️  Prix mis à jour — " + p.getNom()
                        + " : " + ancienPrix + " → " + nouveauPrix);
            } else {
                em.getTransaction().rollback();
                System.out.println("\n⚠️  Produit ID=" + id + " introuvable.");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ── Exercice 2 : Suppression d'un produit ────────────────────────

    private static void supprimerProduit(EntityManagerFactory emf, Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Produit p = em.find(Produit.class, id);
            if (p != null) {
                em.remove(p);
                em.getTransaction().commit();
                System.out.println("\n🗑️  Produit supprimé : " + p.getNom());
            } else {
                em.getTransaction().rollback();
                System.out.println("\n⚠️  Produit ID=" + id + " introuvable.");
            }
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ── Exercice 3 : Catégories + relation ManyToOne ─────────────────

    private static void insererAvecCategories(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Categorie informatique = new Categorie("Informatique");
            Categorie telephonie  = new Categorie("Téléphonie");

            em.persist(informatique);
            em.persist(telephonie);

            em.persist(new Produit("MacBook Pro",  new BigDecimal("1899.99"), informatique));
            em.persist(new Produit("Dell XPS",     new BigDecimal("1299.99"), informatique));
            em.persist(new Produit("iPhone 15",    new BigDecimal("999.99"),  telephonie));
            em.persist(new Produit("Samsung S24",  new BigDecimal("849.99"),  telephonie));

            em.getTransaction().commit();

            // Lecture avec catégorie
            List<Produit> produits = em
                .createQuery("SELECT p FROM Produit p WHERE p.categorie IS NOT NULL", Produit.class)
                .getResultList();

            System.out.println("\n📦 Produits avec catégorie :");
            produits.forEach(System.out::println);

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ── Exercice 4 : Recherche par plage de prix ─────────────────────

    private static void rechercherParPlageDePrix(EntityManagerFactory emf,
                                                  BigDecimal min, BigDecimal max) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Produit> resultats = em
                .createQuery(
                    "SELECT p FROM Produit p WHERE p.prix BETWEEN :min AND :max ORDER BY p.prix ASC",
                    Produit.class)
                .setParameter("min", min)
                .setParameter("max", max)
                .getResultList();

            System.out.println("\n💰 Produits entre " + min + " MAD et " + max + " MAD :");
            if (resultats.isEmpty()) {
                System.out.println("   Aucun produit trouvé dans cette plage.");
            } else {
                resultats.forEach(System.out::println);
            }
        } finally {
            em.close();
        }
    }
}
