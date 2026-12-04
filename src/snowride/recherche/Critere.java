package snowride.recherche;

/** Critères de la recherche multicritère (extension). */
public enum Critere {
    /** durée du tronçon */
    DUREE,
    /** difficulté d'un tronçon de piste : durée × pénalité du niveau */
    DIFFICULTE,
    /** une remontée prise compte 1 */
    REMONTEES
}
