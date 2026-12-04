package snowride.recherche;

import snowride.modele.*;

import java.util.EnumSet;
import java.util.Set;

/** Préférences de l'usager pour une recherche : grandeur optimisée et tronçons exclus. */
public class CriteresRecherche {
    private Optimisation optimise = Optimisation.DUREE;
    private Niveau niveauMax;
    private final EnumSet<TypeRemontee> remonteesEvitees = EnumSet.noneOf(TypeRemontee.class);
    private int nbRemonteesMax = -1;
    private double dureeMax = -1;

    /** @return des critères sans aucune contrainte, optimisés sur la durée */
    public static CriteresRecherche aucun() { return new CriteresRecherche(); }

    public Optimisation getOptimise() { return optimise; }
    public CriteresRecherche optimiser(Optimisation o) { this.optimise = o; return this; }

    /** @return niveau maximal accepté, ou null si tous les niveaux sont acceptés */
    public Niveau getNiveauMax() { return niveauMax; }
    public CriteresRecherche niveauMax(Niveau n) { this.niveauMax = n; return this; }

    public Set<TypeRemontee> getRemonteesEvitees() { return remonteesEvitees; }
    public CriteresRecherche eviter(TypeRemontee t) { remonteesEvitees.add(t); return this; }

    /** @return nombre maximal de remontées, -1 = sans limite */
    public int getNbRemonteesMax() { return nbRemonteesMax; }
    public CriteresRecherche nbRemonteesMax(int k) { this.nbRemonteesMax = k; return this; }

    /** @return durée maximale en minutes, -1 = sans limite */
    public double getDureeMax() { return dureeMax; }
    public CriteresRecherche dureeMax(double d) { this.dureeMax = d; return this; }

    /** @return vrai si au moins une contrainte d'exclusion ou de limite est posée */
    public boolean aDesContraintes() {
        return niveauMax != null || !remonteesEvitees.isEmpty() || nbRemonteesMax >= 0 || dureeMax >= 0;
    }

    /**
     * @param t tronçon
     * @return vrai si le tronçon respecte le niveau maximal et les types de remontées évités
     */
    public boolean accepte(Troncon t) {
        if (t instanceof Piste p) return niveauMax == null || p.getNiveau().auPlus(niveauMax);
        return !remonteesEvitees.contains(((Remontee) t).getType());
    }

    /**
     * @param t tronçon
     * @return coût du tronçon pour Dijkstra : durée en minutes ou longueur en mètres
     */
    public double cout(Troncon t) {
        return optimise == Optimisation.DUREE ? t.getDuree() : t.getLongueur();
    }
}
