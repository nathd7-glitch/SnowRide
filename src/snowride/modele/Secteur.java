package snowride.modele;

/** Secteur géographique du domaine (regroupement de points). */
public class Secteur {
    private final String id;
    private final String nom;

    /**
     * @param id identifiant unique du secteur
     * @param nom nom affiché
     */
    public Secteur(String id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }

    @Override
    public String toString() { return nom; }
}
