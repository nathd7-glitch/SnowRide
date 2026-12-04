package snowride.algo;

import snowride.modele.*;
import snowride.recherche.PlanPostesSecours;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Placement des postes de secours (extension) : problème des k-centres. On cherche k points qui minimisent le temps
 * maximal entre un point du domaine et le poste le plus proche. Le problème est NP-difficile ; on utilise
 * l'algorithme de Gonzalez (1985), qui ajoute à chaque étape le point le plus éloigné des postes déjà choisis
 * et donne une solution au plus deux fois moins bonne que l'optimum. Une recherche exhaustive sert de contrôle
 * sur les petits domaines. Les secours se déplacent dans les deux sens (motoneige) : graphe NON_ORIENTE.
 */
public class PlacementPostes {
    private final Dijkstra dijkstra;
    private double[][] distances;

    /**
     * Crée le service de placement des postes de secours.
     * @param dijkstra algorithme de plus court chemin
     */
    public PlacementPostes(Dijkstra dijkstra) {
        this.dijkstra = dijkstra;
    }

    /** Calcule la matrice des temps entre tous les points : n Dijkstra, O(n (n + m) log m). */
    public void calculerDistances() {
        GrapheDomaine g = dijkstra.getGraphe();
        int n = g.getN();
        distances = new double[n][];
        for (int i = 0; i < n; i++) {
            ResultatDijkstra r = dijkstra.calculer(g.point(i), null, GrapheDomaine.tous(), Troncon::getDuree, Sens.NON_ORIENTE);
            distances[i] = r.dist.clone();
        }
    }

    /**
     * Renvoie temps en minutes entre a et b.
     * @param a premier point
     * @param b second point
     * @return temps en minutes entre a et b
     */
    public double distance(Point a, Point b) {
        if (distances == null) calculerDistances();
        return distances[a.getIndice()][b.getIndice()];
    }

    /**
     * Algorithme de Gonzalez.
     * @param k nombre total de postes (au moins 1)
     * @param existants postes déjà en place, gardés en premier
     * @return les postes et le rayon obtenu
     * @throws IllegalArgumentException si k est inférieur à 1
     */
    public PlanPostesSecours gonzalez(int k, List<Point> existants) {
        if (k < 1) throw new IllegalArgumentException("le nombre de postes doit être au moins 1");
        if (distances == null) calculerDistances();
        List<Point> pts = pointsTries();
        List<Point> c = new ArrayList<>(existants);
        if (k >= pts.size()) {
            for (Point p : pts) if (!c.contains(p)) c.add(p);
        } else {
            if (c.isEmpty()) c.add(pts.get(0));
            while (c.size() < k) c.add(plusEloigne(c, pts));
        }
        Point loin = plusEloigne(c, pts);
        return new PlanPostesSecours(c, distanceAuPlusProche(loin, c), loin);
    }

    /**
     * Recherche exhaustive : essaie toutes les combinaisons de k points. Réservée aux petits domaines.
     * @param k nombre de postes
     * @return le placement optimal
     * @throws IllegalArgumentException si k est hors de [1, n] ou s'il y a trop de combinaisons
     */
    public PlanPostesSecours exhaustif(int k) {
        int n = dijkstra.getGraphe().getN();
        if (k < 1 || k > n) throw new IllegalArgumentException("k doit être entre 1 et " + n);
        if (combinaisons(n, k) > 5_000_000) throw new IllegalArgumentException("trop de combinaisons pour la recherche exhaustive");
        if (distances == null) calculerDistances();
        List<Point> pts = pointsTries();
        int[] idx = new int[k];
        for (int i = 0; i < k; i++) idx[i] = i;
        List<Point> meilleur = null;
        double rayon = Double.POSITIVE_INFINITY;
        while (true) {
            List<Point> c = new ArrayList<>();
            for (int i : idx) c.add(pts.get(i));
            double r = distanceAuPlusProche(plusEloigne(c, pts), c);
            if (r < rayon - 1e-9) { rayon = r; meilleur = c; }
            int i = k - 1;
            while (i >= 0 && idx[i] == n - k + i) i--;
            if (i < 0) break;
            idx[i]++;
            for (int j = i + 1; j < k; j++) idx[j] = idx[j - 1] + 1;
        }
        return new PlanPostesSecours(meilleur, rayon, plusEloigne(meilleur, pts));
    }

    private List<Point> pointsTries() {
        List<Point> l = new ArrayList<>(dijkstra.getGraphe().getDomaine().getPoints());
        l.sort(Comparator.comparing(Point::getId));
        return l;
    }

    private double distanceAuPlusProche(Point p, List<Point> centres) {
        double m = Double.POSITIVE_INFINITY;
        for (Point c : centres) m = Math.min(m, distances[c.getIndice()][p.getIndice()]);
        return m;
    }

    private Point plusEloigne(List<Point> centres, List<Point> pts) {
        Point loin = pts.get(0);
        double dm = -1;
        for (Point p : pts) {
            double d = distanceAuPlusProche(p, centres);
            if (d > dm) { dm = d; loin = p; }
        }
        return loin;
    }

    private static double combinaisons(int n, int k) {
        double r = 1;
        for (int i = 1; i <= k; i++) r = r * (n - k + i) / i;
        return r;
    }
}
