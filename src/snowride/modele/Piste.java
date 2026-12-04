package snowride.modele;

import java.util.Map;

/** Tronçon de piste entre deux points, parcouru en descente. */
public final class Piste extends Troncon {
    private final Niveau niveau;
    private final boolean damee;

    /**
     * Crée un tronçon de piste.
     * @param id identifiant unique
     * @param nom nom de la piste
     * @param origine point haut
     * @param destination point bas
     * @param niveau niveau de difficulté
     * @param longueur longueur en mètres
     * @param etat état initial
     * @param damee vrai si la piste est damée
     */
    public Piste(String id, String nom, Point origine, Point destination, Niveau niveau, double longueur, Etat etat, boolean damee) {
        super(id, nom, origine, destination, longueur, etat);
        this.niveau = niveau;
        this.damee = damee;
    }

    /**
     * Renvoie le niveau de difficulté.
     * @return le niveau de difficulté
     */
    public Niveau getNiveau() { return niveau; }

    /**
     * Renvoie vrai si la piste est damée.
     * @return vrai si la piste est damée
     */
    public boolean estDamee() { return damee; }

    /**
     * Durée = longueur / vitesse moyenne du niveau (hypothèse H2).
     * @param vitesses vitesse moyenne de descente par niveau, en km/h
     */
    public void calculerDuree(Map<Niveau, Double> vitesses) {
        duree = getLongueur() / (vitesses.get(niveau) * 1000.0 / 60.0);
    }

    /**
     * Renvoie difficulté utilisée par la recherche multicritère : durée × pénalité du niveau.
     * @return difficulté utilisée par la recherche multicritère : durée × pénalité du niveau
     */
    public double getDifficulte() { return duree * niveau.getPenalite(); }

    @Override
    public boolean estDescente() { return true; }
}
