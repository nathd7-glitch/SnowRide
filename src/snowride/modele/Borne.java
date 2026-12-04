package snowride.modele;

/** Borne interactive placée sur un point : c'est le point de départ par défaut d'une recherche. */
public class Borne {
    private final String id;
    private final Point point;

    /**
     * @param id identifiant unique
     * @param point point de la borne
     */
    public Borne(String id, Point point) {
        this.id = id;
        this.point = point;
    }

    public String getId() { return id; }
    public Point getPoint() { return point; }
}
