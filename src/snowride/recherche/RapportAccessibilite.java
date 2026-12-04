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
     * @param reference point de référence (en général un front de neige)
     * @param inaccessibles points qu'on ne peut pas atteindre depuis la référence
     * @param pieges points qu'on peut atteindre mais d'où l'on ne peut pas revenir à la référence
     */
    public RapportAccessibilite(Point reference, List<Point> inaccessibles, List<Point> pieges) {
        this.reference = reference;
        this.inaccessibles = List.copyOf(inaccessibles);
        this.pieges = List.copyOf(pieges);
    }

    public Point getReference() { return reference; }
    public List<Point> getInaccessibles() { return Collections.unmodifiableList(inaccessibles); }
    public List<Point> getPieges() { return Collections.unmodifiableList(pieges); }
}
