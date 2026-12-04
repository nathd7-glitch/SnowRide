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
     * Crée la trace d'un changement d'état.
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

    /**
     * Renvoie la date et l'heure du changement.
     * @return la date et l'heure du changement
     */
    public LocalDateTime getDateHeure() { return dateHeure; }

    /**
     * Renvoie l'équipement modifié.
     * @return l'équipement modifié
     */
    public Equipement getEquipement() { return equipement; }

    /**
     * Renvoie l'état avant le changement.
     * @return l'état avant le changement
     */
    public Etat getAncienEtat() { return ancienEtat; }

    /**
     * Renvoie l'état après le changement.
     * @return l'état après le changement
     */
    public Etat getNouvelEtat() { return nouvelEtat; }

    /**
     * Renvoie le gestionnaire auteur du changement.
     * @return le gestionnaire auteur du changement
     */
    public Gestionnaire getAuteur() { return auteur; }
}
