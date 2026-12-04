package snowride.recherche;

import snowride.modele.Point;

import java.util.Collections;
import java.util.List;

/** Résultat de l'analyse d'accessibilité depuis un point de référence. */
public class RapportAccessibilite {
    private final Point reference;
    private final List<Point> inaccessibles;
    private final List<Point> pieges;

    /**
     * Crée un rapport d'accessibilité.
     * @param reference point de référence (en général un front de neige)
     * @param inaccessibles points qu'on ne peut pas atteindre depuis la référence
     * @param pieges points qu'on peut atteindre mais d'où l'on ne peut pas revenir à la référence
     */
    public RapportAccessibilite(Point reference, List<Point> inaccessibles, List<Point> pieges) {
        this.reference = reference;
        this.inaccessibles = List.copyOf(inaccessibles);
        this.pieges = List.copyOf(pieges);
    }

    /**
     * Renvoie le point de référence.
     * @return le point de référence
     */
    public Point getReference() { return reference; }

    /**
     * Renvoie les points inaccessibles.
     * @return les points inaccessibles
     */
    public List<Point> getInaccessibles() { return Collections.unmodifiableList(inaccessibles); }

    /**
     * Renvoie les points pièges.
     * @return les points pièges
     */
    public List<Point> getPieges() { return Collections.unmodifiableList(pieges); }
}
