package snowride.algo;

/** Sens de parcours des arcs pour les algorithmes de graphe. */
public enum Sens {
    /** arcs sortants : on suit le sens de la glisse et des remontées */
    DIRECT,
    /** arcs entrants : on remonte les arcs (distances vers un point) */
    INVERSE,
    /** les deux : graphe non orienté (déplacement des secours) */
    NON_ORIENTE
}
