package snowride.modele;

/** Nature d'un point (sommet du graphe). */
public enum TypePoint {
    /** Gare de départ d'une remontée. */
    GARE_DEPART,
    /** Gare d'arrivée d'une remontée. */
    GARE_ARRIVEE,
    /** Croisement de pistes. */
    CROISEMENT,
    /** Bas de piste. */
    BAS_DE_PISTE,
    /** Front de neige, d'où partent les skieurs. */
    FRONT_DE_NEIGE
}
