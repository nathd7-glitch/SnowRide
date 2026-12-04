package snowride.recherche;

import snowride.modele.Point;

import java.util.List;

/** Résultat du placement des postes de secours (problème des k-centres). */
public class PlanPostesSecours {
    private final List<Point> postes;
    private final double rayon;
    private final Point plusEloigne;

    /**
     * Crée un plan de postes de secours.
     * @param postes points choisis pour les postes (les postes existants en premier)
     * @param rayon temps maximal, en minutes, entre un point et le poste le plus proche
     * @param plusEloigne point qui réalise ce maximum
     */
    public PlanPostesSecours(List<Point> postes, double rayon, Point plusEloigne) {
        this.postes = List.copyOf(postes);
        this.rayon = rayon;
        this.plusEloigne = plusEloigne;
    }

    /**
     * Renvoie les points choisis pour les postes.
     * @return les points choisis pour les postes
     */
    public List<Point> getPostes() { return postes; }

    /**
     * Renvoie le temps maximal, en minutes, jusqu'au poste le plus proche.
     * @return le temps maximal, en minutes, jusqu'au poste le plus proche
     */
    public double getRayon() { return rayon; }

    /**
     * Renvoie le point le plus éloigné de son poste.
     * @return le point le plus éloigné de son poste
     */
    public Point getPlusEloigne() { return plusEloigne; }
}
