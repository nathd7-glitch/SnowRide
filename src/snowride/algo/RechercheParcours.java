package snowride.algo;

import snowride.modele.*;
import snowride.recherche.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Parcours de glisse (problème P3) : dans une durée donnée, maximiser le temps passé à descendre,
 * avec ou sans retour au point de départ. Le problème est proche d'un problème de sac à dos sur des chemins,
 * il n'a pas d'algorithme polynomial connu. On utilise une exploration en profondeur (DFS) bornée avec deux élagages :
 * on ne prend un arc que si l'on peut encore revenir au départ dans le temps restant (distances calculées une fois
 * par Dijkstra en sens INVERSE), et on abandonne une branche qui ne peut plus battre la meilleure solution.
 * Au-delà d'un nombre d'appels fixé, on bascule sur un glouton.
 */
public class RechercheParcours {
    private final Dijkstra dijkstra;
    private long appelsMax = 1_000_000;

    private double dureeMax;
    private boolean retour;
    private Point depart;
    private Predicate<Troncon> filtre;
    private double[] retourVers;
    private double meilleur;
    private List<Troncon> meilleurChemin;
    private long appels;

    /** @param dijkstra algorithme de plus court chemin */
    public RechercheParcours(Dijkstra dijkstra) {
        this.dijkstra = dijkstra;
    }

    /** @param appelsMax nombre maximal d'appels récursifs avant de passer au glouton */
    public void setAppelsMax(long appelsMax) { this.appelsMax = appelsMax; }

    /** @return nombre d'appels récursifs de la dernière recherche */
    public long getAppels() { return appels; }

    /**
     * @param dep point de départ
     * @param c critères (niveau maximal, remontées évitées)
     * @param duree durée disponible en minutes (strictement positive)
     * @param retourAuDepart vrai si le parcours doit finir au départ
     * @return le meilleur parcours, ou null s'il n'existe aucun parcours
     * @throws IllegalArgumentException si la durée n'est pas strictement positive
     */
    public ParcoursGlisse rechercher(Point dep, CriteresRecherche c, double duree, boolean retourAuDepart) {
        if (duree <= 0) throw new IllegalArgumentException("la durée doit être strictement positive");
        preparer(dep, c, duree, retourAuDepart);
        meilleur = 0;
        meilleurChemin = null;
        appels = 0;
        try {
            explorer(dep, 0, 0, new ArrayList<>());
        } catch (LimiteAtteinte e) {
            return glouton(dep, c, duree, retourAuDepart);
        }
        if (meilleurChemin == null) return null;
        return new ParcoursGlisse(dep, arrivee(meilleurChemin, dep), meilleurChemin, retourAuDepart, true);
    }

    /**
     * Méthode gloutonne : à chaque étape on prend la piste la plus longue qui laisse le temps de revenir,
     * sinon la remontée la plus courte. Rapide, mais pas toujours optimale.
     * @param dep départ
     * @param c critères
     * @param duree durée disponible
     * @param retourAuDepart retour demandé
     * @return un parcours valide, ou null
     */
    public ParcoursGlisse glouton(Point dep, CriteresRecherche c, double duree, boolean retourAuDepart) {
        preparer(dep, c, duree, retourAuDepart);
        List<Troncon> chemin = new ArrayList<>();
        Point x = dep;
        double t = 0;
        while (true) {
            Troncon choix = null;
            double score = Double.NEGATIVE_INFINITY;
            for (Troncon a : dijkstra.getGraphe().arcs(x, filtre, Sens.DIRECT)) {
                if (t + a.getDuree() + retourVers[a.getDestination().getIndice()] > dureeMax + 1e-9) continue;
                double s = a.estDescente() ? a.getDuree() : -a.getDuree();
                if (s > score) { score = s; choix = a; }
            }
            if (choix == null) break;
            chemin.add(choix);
            t += choix.getDuree();
            x = choix.getDestination();
        }
        if (retourAuDepart && x != dep) {
            ResultatDijkstra r = dijkstra.calculer(dep, null, filtre, Troncon::getDuree, Sens.INVERSE);
            chemin.addAll(r.chemin(x));
        }
        if (chemin.stream().noneMatch(Troncon::estDescente)) return null;
        return new ParcoursGlisse(dep, arrivee(chemin, dep), chemin, retourAuDepart, false);
    }

    private void preparer(Point dep, CriteresRecherche c, double duree, boolean retourAuDepart) {
        depart = dep;
        dureeMax = duree;
        retour = retourAuDepart;
        filtre = GrapheDomaine.ouverts().and(c::accepte);
        int n = dijkstra.getGraphe().getN();
        retourVers = new double[n];
        if (retour) {
            ResultatDijkstra r = dijkstra.calculer(dep, null, filtre, Troncon::getDuree, Sens.INVERSE);
            for (Point p : dijkstra.getGraphe().getDomaine().getPoints()) retourVers[p.getIndice()] = r.distance(p);
        }
    }

    /** Exception interne pour arrêter l'exploration quand la limite d'appels est atteinte. */
    private static class LimiteAtteinte extends RuntimeException {
        LimiteAtteinte() { super(null, null, false, false); }
    }

    private void explorer(Point x, double t, double descente, List<Troncon> chemin) {
        if (++appels > appelsMax) throw new LimiteAtteinte();
        if (!chemin.isEmpty() && (!retour || x == depart) && descente > meilleur + 1e-9) {
            meilleur = descente;
            meilleurChemin = new ArrayList<>(chemin);
        }
        if (descente + (dureeMax - t) <= meilleur + 1e-9) return;
        for (Troncon a : dijkstra.getGraphe().arcs(x, filtre, Sens.DIRECT)) {
            double nt = t + a.getDuree();
            if (nt + retourVers[a.getDestination().getIndice()] <= dureeMax + 1e-9) {
                chemin.add(a);
                explorer(a.getDestination(), nt, descente + (a.estDescente() ? a.getDuree() : 0), chemin);
                chemin.remove(chemin.size() - 1);
            }
        }
    }

    private static Point arrivee(List<Troncon> c, Point dep) {
        return c.isEmpty() ? dep : c.get(c.size() - 1).getDestination();
    }
}
