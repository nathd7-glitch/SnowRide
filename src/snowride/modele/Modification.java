package snowride.modele;

import java.time.LocalDateTime;

/** Trace d'un changement d'état fait par un gestionnaire (historique horodaté). */
public class Modification {
    private final LocalDateTime dateHeure;
    private final Equipement equipement;
    private final Etat ancienEtat;
    private final Etat nouvelEtat;
    private final Gestionnaire auteur;

    /**
     * @param dateHeure moment du changement
     * @param equipement équipement modifié
     * @param ancienEtat état avant
     * @param nouvelEtat état après
     * @param auteur gestionnaire qui a fait le changement (peut être null au chargement d'une sauvegarde)
     */
    public Modification(LocalDateTime dateHeure, Equipement equipement, Etat ancienEtat, Etat nouvelEtat, Gestionnaire auteur) {
        this.dateHeure = dateHeure;
        this.equipement = equipement;
        this.ancienEtat = ancienEtat;
        this.nouvelEtat = nouvelEtat;
        this.auteur = auteur;
    }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public Equipement getEquipement() { return equipement; }
    public Etat getAncienEtat() { return ancienEtat; }
    public Etat getNouvelEtat() { return nouvelEtat; }
    public Gestionnaire getAuteur() { return auteur; }
}
