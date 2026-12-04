package snowride.recherche;

import snowride.modele.*;

import java.util.EnumSet;
import java.util.Set;

/** Préférences de l'usager pour une recherche : grandeur optimisée et tronçons exclus. */
public class CriteresRecherche {
    /** Crée des critères sans contrainte, optimisés sur la durée. */
    public CriteresRecherche() {
    }

    private Optimisation optimise = Optimisation.DUREE;
    private Niveau niveauMax;
    private final EnumSet<TypeRemontee> remonteesEvitees = EnumSet.noneOf(TypeRemontee.class);
    private int nbRemonteesMax = -1;
    private double dureeMax = -1;

    /**
     * Renvoie des critères sans aucune contrainte, optimisés sur la durée.
     * @return des critères sans aucune contrainte, optimisés sur la durée
     */
    public static CriteresRecherche aucun() { return new CriteresRecherche(); }

    /**
     * Renvoie la grandeur optimisée.
     * @return la grandeur optimisée
     */
    public Optimisation getOptimise() { return optimise; }

    /**
     * Choisit la grandeur optimisée.
     * @param o grandeur à rendre minimale
     * @return ces critères, pour enchaîner les appels
     */
    public CriteresRecherche optimiser(Optimisation o) { this.optimise = o; return this; }

    /**
     * Renvoie niveau maximal accepté, ou null si tous les niveaux sont acceptés.
     * @return niveau maximal accepté, ou null si tous les niveaux sont acceptés
     */
    public Niveau getNiveauMax() { return niveauMax; }

    /**
     * Fixe le niveau maximal accepté.
     * @param n niveau maximal, ou null pour tous
     * @return ces critères, pour enchaîner les appels
     */
    public CriteresRecherche niveauMax(Niveau n) { this.niveauMax = n; return this; }

    /**
     * Renvoie les types de remontées évités.
     * @return les types de remontées évités
     */
    public Set<TypeRemontee> getRemonteesEvitees() { return remonteesEvitees; }

    /**
     * Ajoute un type de remontée à éviter.
     * @param t type de remontée
     * @return ces critères, pour enchaîner les appels
     */
    public CriteresRecherche eviter(TypeRemontee t) { remonteesEvitees.add(t); return this; }

    /**
     * Renvoie nombre maximal de remontées, -1 = sans limite.
     * @return nombre maximal de remontées, -1 = sans limite
     */
    public int getNbRemonteesMax() { return nbRemonteesMax; }

    /**
     * Fixe le nombre maximal de remontées.
     * @param k nombre maximal, -1 pour sans limite
     * @return ces critères, pour enchaîner les appels
     */
    public CriteresRecherche nbRemonteesMax(int k) { this.nbRemonteesMax = k; return this; }

    /**
     * Renvoie durée maximale en minutes, -1 = sans limite.
     * @return durée maximale en minutes, -1 = sans limite
     */
    public double getDureeMax() { return dureeMax; }

    /**
     * Fixe la durée maximale.
     * @param d durée en minutes, -1 pour sans limite
     * @return ces critères, pour enchaîner les appels
     */
    public CriteresRecherche dureeMax(double d) { this.dureeMax = d; return this; }

    /**
     * Renvoie vrai si au moins une contrainte d'exclusion ou de limite est posée.
     * @return vrai si au moins une contrainte d'exclusion ou de limite est posée
     */
    public boolean aDesContraintes() {
        return niveauMax != null || !remonteesEvitees.isEmpty() || nbRemonteesMax >= 0 || dureeMax >= 0;
    }

    /**
     * Renvoie vrai si le tronçon respecte le niveau maximal et les types de remontées évités.
     * @param t tronçon
     * @return vrai si le tronçon respecte le niveau maximal et les types de remontées évités
     */
    public boolean accepte(Troncon t) {
        if (t instanceof Piste p) return niveauMax == null || p.getNiveau().auPlus(niveauMax);
        return !remonteesEvitees.contains(((Remontee) t).getType());
    }

    /**
     * Renvoie coût du tronçon pour Dijkstra : durée en minutes ou longueur en mètres.
     * @param t tronçon
     * @return coût du tronçon pour Dijkstra : durée en minutes ou longueur en mètres
     */
    public double cout(Troncon t) {
        return optimise == Optimisation.DUREE ? t.getDuree() : t.getLongueur();
    }
}
