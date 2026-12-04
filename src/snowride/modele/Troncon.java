package snowride.modele;

/** Arc du multigraphe : tronçon de piste ou remontée, orienté de l'origine vers la destination. */
public abstract class Troncon extends Equipement {
    private final Point origine;
    private final Point destination;
    private final double longueur;
    /** Durée en minutes, calculée au chargement. */
    protected double duree;

    /**
     * Crée un tronçon.
     * @param id identifiant unique
     * @param nom nom affiché
     * @param origine point de départ
     * @param destination point d'arrivée
     * @param longueur longueur en mètres
     * @param etat état initial
     */
    protected Troncon(String id, String nom, Point origine, Point destination, double longueur, Etat etat) {
        super(id, nom, etat);
        this.origine = origine;
        this.destination = destination;
        this.longueur = longueur;
    }

    /**
     * Renvoie le point de départ du tronçon.
     * @return le point de départ du tronçon
     */
    public Point getOrigine() { return origine; }

    /**
     * Renvoie le point d'arrivée du tronçon.
     * @return le point d'arrivée du tronçon
     */
    public Point getDestination() { return destination; }

    /**
     * Renvoie longueur en mètres.
     * @return longueur en mètres
     */
    public double getLongueur() { return longueur; }

    /**
     * Renvoie durée de parcours en minutes.
     * @return durée de parcours en minutes
     */
    public double getDuree() { return duree; }

    /**
     * Renvoie dénivelé en mètres (valeur absolue).
     * @return dénivelé en mètres (valeur absolue)
     */
    public int getDenivele() { return Math.abs(origine.getAltitude() - destination.getAltitude()); }

    /**
     * Renvoie vrai pour une piste (on descend), faux pour une remontée.
     * @return vrai pour une piste (on descend), faux pour une remontée
     */
    public abstract boolean estDescente();

    /**
     * Renvoie l'autre extrémité.
     * @param p une extrémité du tronçon
     * @return l'autre extrémité
     */
    public Point autreExtremite(Point p) { return p == origine ? destination : origine; }
}
