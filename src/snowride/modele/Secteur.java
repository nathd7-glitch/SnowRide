package snowride.modele;

/** Secteur géographique du domaine (regroupement de points). */
public class Secteur {
    private final String id;
    private final String nom;

    /**
     * Crée un secteur.
     * @param id identifiant unique du secteur
     * @param nom nom affiché
     */
    public Secteur(String id, String nom) {
        this.id = id;
        this.nom = nom;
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

    @Override
    public String toString() { return nom; }
}
