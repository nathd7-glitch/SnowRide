package snowride.algo;

import snowride.modele.*;
import snowride.recherche.RapportAccessibilite;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Accessibilité après fermetures (problème P4) : deux parcours en largeur (BFS) sur les tronçons ouverts.
 * Descendants D (BFS en sens DIRECT depuis la référence) et ascendants A (BFS en sens INVERSE).
 * Inaccessibles = points hors de D ; pièges = D − A (on y arrive mais on ne peut pas revenir). O(n + m).
 */
public class AnalyseAccessibilite {
    private final GrapheDomaine graphe;

    /**
     * Crée le service d'analyse d'accessibilité.
     * @param graphe graphe du domaine
     */
    public AnalyseAccessibilite(GrapheDomaine graphe) {
        this.graphe = graphe;
    }

    /**
     * Renvoie points inaccessibles et points pièges.
     * @param ref point de référence
     * @return points inaccessibles et points pièges
     */
    public RapportAccessibilite analyser(Point ref) {
        boolean[] desc = bfs(ref, Sens.DIRECT), asc = bfs(ref, Sens.INVERSE);
        List<Point> inacc = new ArrayList<>(), pieges = new ArrayList<>();
        for (int i = 0; i < graphe.getN(); i++) {
            if (!desc[i]) inacc.add(graphe.point(i));
            else if (!asc[i]) pieges.add(graphe.point(i));
        }
        return new RapportAccessibilite(ref, inacc, pieges);
    }

    /**
     * Renvoie points devenus inaccessibles à cause de la fermeture.
     * @param avant rapport avant une fermeture
     * @param apres rapport après la fermeture
     * @return points devenus inaccessibles à cause de la fermeture
     */
    public List<Point> comparer(RapportAccessibilite avant, RapportAccessibilite apres) {
        List<Point> l = new ArrayList<>(apres.getInaccessibles());
        l.removeAll(avant.getInaccessibles());
        return l;
    }

    /**
     * Renvoie tableau des points atteints, indexé par l'indice des points.
     * @param s point de départ
     * @param sens DIRECT ou INVERSE
     * @return tableau des points atteints, indexé par l'indice des points
     */
    boolean[] bfs(Point s, Sens sens) {
        boolean[] vu = new boolean[graphe.getN()];
        ArrayDeque<Point> file = new ArrayDeque<>();
        vu[s.getIndice()] = true;
        file.add(s);
        while (!file.isEmpty()) {
            Point x = file.poll();
            for (Troncon t : graphe.arcs(x, GrapheDomaine.ouverts(), sens)) {
                Point y = GrapheDomaine.voisin(t, x, sens);
                if (!vu[y.getIndice()]) {
                    vu[y.getIndice()] = true;
                    file.add(y);
                }
            }
        }
        return vu;
    }
}
