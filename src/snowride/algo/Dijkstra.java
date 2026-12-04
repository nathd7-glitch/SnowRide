package snowride.algo;

import snowride.modele.*;

import java.util.PriorityQueue;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/**
 * Algorithme de Dijkstra (E. W. Dijkstra, 1959) avec une file de priorité binaire et suppression paresseuse :
 * un sommet peut être plusieurs fois dans la file, on ignore les entrées d'un sommet déjà marqué.
 * Complexité O((n + m) log m) avec des listes d'adjacence. Les coûts doivent être positifs ou nuls.
 */
public class Dijkstra {
    private final GrapheDomaine graphe;

    /**
     * Crée l'algorithme de Dijkstra pour un graphe.
     * @param graphe graphe du domaine
     */
    public Dijkstra(GrapheDomaine graphe) {
        this.graphe = graphe;
    }

    /**
     * Renvoie le graphe du domaine.
     * @return le graphe du domaine
     */
    public GrapheDomaine getGraphe() { return graphe; }

    /** Entrée de la file : distance provisoire d'un sommet. */
    private record Entree(double d, int i) { }

    /**
     * Renvoie les tableaux de distances et d'arcs parents.
     * @param src source
     * @param cible arrêt anticipé quand la cible est marquée (null pour calculer toutes les distances)
     * @param f filtre des tronçons utilisables
     * @param cout coût d'un tronçon (positif ou nul)
     * @param s sens de parcours
     * @return les tableaux de distances et d'arcs parents
     */
    public ResultatDijkstra calculer(Point src, Point cible, Predicate<Troncon> f, ToDoubleFunction<Troncon> cout, Sens s) {
        ResultatDijkstra r = new ResultatDijkstra(graphe, src, s);
        PriorityQueue<Entree> file = new PriorityQueue<>((a, b) -> a.d() != b.d() ? Double.compare(a.d(), b.d()) : Integer.compare(a.i(), b.i()));
        r.dist[src.getIndice()] = 0;
        file.add(new Entree(0, src.getIndice()));
        while (!file.isEmpty()) {
            Entree e = file.poll();
            if (r.marque[e.i()]) continue;
            r.marque[e.i()] = true;
            Point x = graphe.point(e.i());
            if (x == cible) break;
            for (Troncon t : graphe.arcs(x, f, s)) {
                Point y = GrapheDomaine.voisin(t, x, s);
                double nd = e.d() + cout.applyAsDouble(t);
                if (!r.marque[y.getIndice()] && nd < r.dist[y.getIndice()]) {
                    r.dist[y.getIndice()] = nd;
                    r.arcParent[y.getIndice()] = t;
                    file.add(new Entree(nd, y.getIndice()));
                }
            }
        }
        return r;
    }

    /**
     * Version « tableau » de Dijkstra, en O(n²) : à chaque étape on cherche le sommet non marqué de plus petite
     * distance par un parcours du tableau. Elle sert à vérifier la version avec file de priorité (test A06).
     * @param src source
     * @param f filtre
     * @param cout coût d'un tronçon
     * @param s sens
     * @return les tableaux de distances et d'arcs parents
     */
    public ResultatDijkstra calculerTableau(Point src, Predicate<Troncon> f, ToDoubleFunction<Troncon> cout, Sens s) {
        ResultatDijkstra r = new ResultatDijkstra(graphe, src, s);
        int n = graphe.getN();
        r.dist[src.getIndice()] = 0;
        for (int k = 0; k < n; k++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (!r.marque[i] && r.dist[i] < Double.POSITIVE_INFINITY && (u < 0 || r.dist[i] < r.dist[u])) u = i;
            if (u < 0) break;
            r.marque[u] = true;
            Point x = graphe.point(u);
            for (Troncon t : graphe.arcs(x, f, s)) {
                int y = GrapheDomaine.voisin(t, x, s).getIndice();
                double nd = r.dist[u] + cout.applyAsDouble(t);
                if (!r.marque[y] && nd < r.dist[y]) {
                    r.dist[y] = nd;
                    r.arcParent[y] = t;
                }
            }
        }
        return r;
    }
}
