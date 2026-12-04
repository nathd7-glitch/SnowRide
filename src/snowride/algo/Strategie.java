package snowride.algo;

import snowride.modele.*;

/**
 * Stratégie d'amélioration de la capacité, testée sur une copie du domaine (le domaine chargé n'est pas modifié).
 */
public class Strategie {
    private enum Genre { DEBIT, REMPLACEMENT, DOUBLEMENT }

    private final String nom;
    private final Genre genre;
    private final String idRemontee;
    private final int debit;
    private final double vitesse;
    private final double attente;

    private Strategie(String nom, Genre genre, String id, int debit, double vitesse, double attente) {
        this.nom = nom;
        this.genre = genre;
        this.idRemontee = id;
        this.debit = debit;
        this.vitesse = vitesse;
        this.attente = attente;
    }

    /**
     * Renvoie stratégie « augmenter le débit » (par exemple ajouter des sièges).
     * @param id remontée concernée
     * @param debit nouveau débit
     * @return stratégie « augmenter le débit » (par exemple ajouter des sièges)
     */
    public static Strategie augmenterDebit(String id, int debit) {
        return new Strategie("augmenter le débit de " + id + " à " + debit + " pers/h", Genre.DEBIT, id, debit, 0, 0);
    }

    /**
     * Renvoie stratégie « remplacer la remontée » (par exemple par un télésiège débrayable).
     * @param id remontée concernée
     * @param debit débit du nouvel appareil
     * @param vitesse vitesse du nouvel appareil en m/s
     * @param attente attente en minutes
     * @return stratégie « remplacer la remontée » (par exemple par un télésiège débrayable)
     */
    public static Strategie remplacer(String id, int debit, double vitesse, double attente) {
        return new Strategie("remplacer " + id + " (" + debit + " pers/h, " + vitesse + " m/s)", Genre.REMPLACEMENT, id, debit, vitesse, attente);
    }

    /**
     * Renvoie stratégie « construire une deuxième remontée identique en parallèle ».
     * @param id remontée concernée
     * @return stratégie « construire une deuxième remontée identique en parallèle »
     */
    public static Strategie doubler(String id) {
        return new Strategie("doubler " + id, Genre.DOUBLEMENT, id, 0, 0, 0);
    }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie copie du domaine sur laquelle la stratégie est appliquée.
     * @param original domaine chargé
     * @return copie du domaine sur laquelle la stratégie est appliquée
     * @throws IllegalArgumentException si la remontée n'existe pas
     */
    public DomaineSkiable appliquer(DomaineSkiable original) {
        DomaineSkiable d = original.copie();
        if (!(d.getEquipement(idRemontee) instanceof Remontee r))
            throw new IllegalArgumentException("remontée " + idRemontee + " inconnue");
        switch (genre) {
            case DEBIT -> r.setDebit(debit);
            case REMPLACEMENT -> { r.setDebit(debit); r.setVitesseEtAttente(vitesse, attente); }
            case DOUBLEMENT -> d.ajouterTroncon(new Remontee(r.getId() + "bis", r.getNom() + " 2", r.getOrigine(), r.getDestination(),
                    r.getType(), r.getLongueur(), r.getVitesse(), r.getAttente(), r.getEtat(), r.getDebit()));
        }
        return d;
    }
}
