package snowride.modele;

import java.time.LocalDateTime;

/** Équipement du domaine qui peut être ouvert ou fermé : tronçon (piste, remontée) ou service. */
public abstract class Equipement {
    private final String id;
    private final String nom;
    private Etat etat;
    private final Etat etatInitial;
    private LocalDateTime derniereMaj;

    /**
     * Crée un équipement.
     * @param id identifiant unique dans le domaine
     * @param nom nom affiché
     * @param etat état lu dans le fichier du domaine
     */
    protected Equipement(String id, String nom, Etat etat) {
        this.id = id;
        this.nom = nom;
        this.etat = etat;
        this.etatInitial = etat;
    }

    /**
     * Renvoie l'identifiant.
     * @return l'identifiant
     */
    public String getId() { return id; }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie l'état courant.
     * @return l'état courant
     */
    public Etat getEtat() { return etat; }

    /**
     * Renvoie état indiqué dans le fichier du domaine, avant toute modification.
     * @return état indiqué dans le fichier du domaine, avant toute modification
     */
    public Etat getEtatInitial() { return etatInitial; }

    /**
     * Renvoie date de la dernière modification, ou null si l'équipement n'a jamais été modifié.
     * @return date de la dernière modification, ou null si l'équipement n'a jamais été modifié
     */
    public LocalDateTime getDerniereMaj() { return derniereMaj; }

    /**
     * Renvoie vrai si l'équipement est ouvert.
     * @return vrai si l'équipement est ouvert
     */
    public boolean estOuvert() { return etat == Etat.OUVERT; }

    /**
     * Change l'état et met à jour la date de modification.
     * @param e nouvel état
     */
    public void setEtat(Etat e) {
        this.etat = e;
        this.derniereMaj = LocalDateTime.now();
    }

    @Override
    public String toString() { return nom + " (" + id + ")"; }
}
