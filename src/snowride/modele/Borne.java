package snowride.modele;

/** Borne interactive placée sur un point : c'est le point de départ par défaut d'une recherche. */
public class Borne {
    private final String id;
    private final Point point;

    /**
     * Crée une borne interactive.
     * @param id identifiant unique
     * @param point point de la borne
     */
    public Borne(String id, Point point) {
        this.id = id;
        this.point = point;
    }

    /**
     * Renvoie l'identifiant.
     * @return l'identifiant
     */
    public String getId() { return id; }

    /**
     * Renvoie le point.
     * @return le point
     */
    public Point getPoint() { return point; }
}
