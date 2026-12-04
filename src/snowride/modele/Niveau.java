package snowride.modele;

/**
 * Niveau de difficulté d'une piste. L'ordre de déclaration va de la plus facile à la plus difficile :
 * il sert à comparer un niveau avec le niveau maximal choisi par l'usager.
 */
public enum Niveau {
    /** Piste verte, la plus facile. */
    VERTE(0),
    /** Piste bleue. */
    BLEUE(1),
    /** Piste rouge. */
    ROUGE(3),
    /** Piste noire, la plus difficile. */
    NOIRE(6);

    private final int penalite;

    Niveau(int penalite) {
        this.penalite = penalite;
    }

    /**
     * Pénalité utilisée par la recherche multicritère : difficulté d'une piste = durée × pénalité.
     * @return 0 pour une verte, 1 pour une bleue, 3 pour une rouge, 6 pour une noire
     */
    public int getPenalite() {
        return penalite;
    }

    /**
     * Renvoie vrai si ce niveau est plus facile ou égal à {@code autre}.
     * @param autre niveau de comparaison
     * @return vrai si ce niveau est plus facile ou égal à {@code autre}
     */
    public boolean auPlus(Niveau autre) {
        return ordinal() <= autre.ordinal();
    }
}
