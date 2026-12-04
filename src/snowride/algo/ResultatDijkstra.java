package snowride.algo;

import snowride.modele.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tableaux produits par Dijkstra : distances, arc parent et sommets marqués, indexés par l'indice des points. */
public class ResultatDijkstra {
    private final GrapheDomaine graphe;
    private final Point source;
    private final Sens sens;
    final double[] dist;
    final Troncon[] arcParent;
    final boolean[] marque;

    ResultatDijkstra(GrapheDomaine g, Point source, Sens sens) {
        this.graphe = g;
        this.source = source;
        this.sens = sens;
        int n = g.getN();
        dist = new double[n];
        arcParent = new Troncon[n];
        marque = new boolean[n];
        java.util.Arrays.fill(dist, Double.POSITIVE_INFINITY);
    }

    /**
     * Renvoie le point source.
     * @return le point source
     */
    public Point getSource() { return source; }

    /**
     * Renvoie distance depuis la source (DIRECT) ou vers la source (INVERSE) ; infini si inatteignable.
     * @param p point
     * @return distance depuis la source (DIRECT) ou vers la source (INVERSE) ; infini si inatteignable
     */
    public double distance(Point p) { return dist[p.getIndice()]; }

    /**
     * Renvoie vrai si le point est atteignable.
     * @param p point
     * @return vrai si le point est atteignable
     */
    public boolean estAtteignable(Point p) { return dist[p.getIndice()] < Double.POSITIVE_INFINITY; }

    /**
     * Reconstruit le chemin en remontant les arcs parents.
     * En DIRECT : chemin source → p. En INVERSE : chemin p → source, dans le sens de parcours.
     * @param p point
     * @return les tronçons du chemin dans l'ordre de parcours ; liste vide si p est la source ou s'il est inatteignable
     */
    public List<Troncon> chemin(Point p) {
        List<Troncon> c = new ArrayList<>();
        if (!estAtteignable(p)) return c;
        Point x = p;
        while (arcParent[x.getIndice()] != null) {
            Troncon t = arcParent[x.getIndice()];
            c.add(t);
            x = sens == Sens.DIRECT ? t.getOrigine() : sens == Sens.INVERSE ? t.getDestination() : t.autreExtremite(x);
        }
        if (sens == Sens.DIRECT) Collections.reverse(c);
        return c;
    }

    GrapheDomaine getGraphe() { return graphe; }
}
