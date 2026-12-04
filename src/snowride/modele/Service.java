package snowride.modele;

/** Service placé sur un point : salle hors-sac, sanitaires, restaurant, poste de secours. */
public class Service extends Equipement {
    private final TypeService type;
    private final Point point;

    /**
     * Crée un service.
     * @param id identifiant unique
     * @param nom nom du service
     * @param type type de service
     * @param point point où se trouve le service
     * @param etat état initial
     */
    public Service(String id, String nom, TypeService type, Point point, Etat etat) {
        super(id, nom, etat);
        this.type = type;
        this.point = point;
    }

    /**
     * Renvoie le type.
     * @return le type
     */
    public TypeService getType() { return type; }

    /**
     * Renvoie le point.
     * @return le point
     */
    public Point getPoint() { return point; }
}
