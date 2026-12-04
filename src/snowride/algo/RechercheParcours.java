package snowride.algo;

import snowride.modele.*;
import snowride.recherche.*;
import snowride.recherche.ParcoursGlisse.Methode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Parcours de glisse (problème P3) : dans une durée donnée, maximiser le temps passé à descendre,
 * avec ou sans retour au point de départ. Le problème ressemble à un problème de sac à dos sur des chemins.
 * <ol>
 * <li>Exploration en profondeur (DFS) bornée, avec deux élagages : on ne prend un arc que si l'on peut encore
 * revenir au départ dans le temps restant (distances calculées une fois par Dijkstra en sens INVERSE), et on
 * abandonne une branche qui ne peut plus battre la meilleure solution. Elle donne l'optimum exact.</li>
 * <li>Si l'exploration dépasse un nombre d'appels fixé, programmation dynamique sur le temps découpé en pas :
 * meilleur[k][x] = plus grand temps de descente d'un parcours qui part du départ et arrive en x après k pas.
 * Complexité O(K × m) pour K pas, pseudo-polynomiale. Les durées sont arrondies au pas supérieur : le parcours
 * trouvé respecte toujours la durée, et il est optimal au pas de temps près.</li>
 * <li>Si le tableau de la programmation dynamique est trop grand, méthode gloutonne.</li>
 * </ol>
 */
public class RechercheParcours {
    /** Nombre maximal de cases du tableau de programmation dynamique. */
    private static final long CASES_MAX = 4_000_000L;
    /** Pas de temps le plus fin, en minutes. */
    private static final double PAS_MIN = 0.01;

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

    /**
     * Crée le service de recherche de parcours de glisse.
     * @param dijkstra algorithme de plus court chemin
     */
    public RechercheParcours(Dijkstra dijkstra) {
        this.dijkstra = dijkstra;
    }

    /**
     * Fixe le nombre maximal d'appels de l'exploration.
     * @param appelsMax nombre maximal d'appels récursifs avant de passer à la programmation dynamique
     */
    public void setAppelsMax(long appelsMax) { this.appelsMax = appelsMax; }

    /**
     * Renvoie nombre d'appels récursifs de la dernière exploration.
     * @return nombre d'appels récursifs de la dernière exploration
     */
    public long getAppels() { return appels; }

    /**
     * Cherche le meilleur parcours : exploration complète, puis programmation dynamique si l'exploration est trop longue.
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
            ParcoursGlisse p = programmationDynamique(dep, c, duree, retourAuDepart);
            return p != null || pas(duree) > 0 ? p : glouton(dep, c, duree, retourAuDepart);
        }
        if (meilleurChemin == null) return null;
        return new ParcoursGlisse(dep, arrivee(meilleurChemin, dep), meilleurChemin, retourAuDepart, Methode.EXPLORATION_COMPLETE, 0);
    }

    /**
     * Renvoie pas de temps utilisé par la programmation dynamique, ou 0 si le tableau serait trop grand.
     * @param duree durée disponible
     * @return pas de temps utilisé par la programmation dynamique, ou 0 si le tableau serait trop grand
     */
    double pas(double duree) {
        int n = dijkstra.getGraphe().getN();
        double pas = Math.max(PAS_MIN, duree * n / CASES_MAX);
        return pas > duree / 100 ? 0 : pas;
    }

    /**
     * Programmation dynamique sur le temps découpé en pas.
     * @param dep départ
     * @param c critères
     * @param duree durée disponible en minutes
     * @param retourAuDepart retour demandé
     * @return le meilleur parcours au pas de temps près, ou null s'il n'en existe aucun ou si le tableau serait trop grand
     */
    public ParcoursGlisse programmationDynamique(Point dep, CriteresRecherche c, double duree, boolean retourAuDepart) {
        double pas = pas(duree);
        if (pas == 0) return null;
        preparer(dep, c, duree, retourAuDepart);
        GrapheDomaine g = dijkstra.getGraphe();
        int n = g.getN(), kMax = (int) Math.floor(duree / pas + 1e-9);
        float[] meilleurA = new float[(kMax + 1) * n];
        Troncon[] arcParent = new Troncon[(kMax + 1) * n];
        int[] pasParent = new int[(kMax + 1) * n];
        Arrays.fill(meilleurA, Float.NEGATIVE_INFINITY);
        int s = dep.getIndice();
        meilleurA[s] = 0;
        for (int k = 0; k <= kMax; k++) {
            for (int x = 0; x < n; x++) {
                float v = meilleurA[k * n + x];
                if (v == Float.NEGATIVE_INFINITY) continue;
                for (Troncon a : g.arcs(g.point(x), filtre, Sens.DIRECT)) {
                    int y = a.getDestination().getIndice();
                    int k2 = k + Math.max(1, (int) Math.ceil(a.getDuree() / pas - 1e-9));
                    if (k2 > kMax) continue;
                    if (retourAuDepart && k2 + (int) Math.floor(retourVers[y] / pas + 1e-9) > kMax) continue;
                    float nv = v + (float) (a.estDescente() ? a.getDuree() : 0);
                    if (nv > meilleurA[k2 * n + y] + 1e-6f) {
                        meilleurA[k2 * n + y] = nv;
                        arcParent[k2 * n + y] = a;
                        pasParent[k2 * n + y] = k;
                    }
                }
            }
        }
        int bestK = -1, bestX = -1;
        float best = 0;
        for (int k = 1; k <= kMax; k++)
            for (int x = 0; x < n; x++) {
                if (retourAuDepart && x != s) continue;
                float v = meilleurA[k * n + x];
                if (v > best + 1e-6f) { best = v; bestK = k; bestX = x; }
            }
        if (bestK < 0) return null;
        List<Troncon> chemin = new ArrayList<>();
        for (int k = bestK, x = bestX; k > 0; ) {
            Troncon a = arcParent[k * n + x];
            chemin.add(a);
            int kp = pasParent[k * n + x];
            x = a.getOrigine().getIndice();
            k = kp;
        }
        Collections.reverse(chemin);
        return new ParcoursGlisse(dep, arrivee(chemin, dep), chemin, retourAuDepart, Methode.PROGRAMMATION_DYNAMIQUE, pas);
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
                double sc = a.estDescente() ? a.getDuree() : -a.getDuree();
                if (sc > score) { score = sc; choix = a; }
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
        return new ParcoursGlisse(dep, arrivee(chemin, dep), chemin, retourAuDepart, Methode.GLOUTON, 0);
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
        private static final long serialVersionUID = 1L;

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
