package snowride.algo;

import snowride.modele.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Vue « graphe » du domaine utilisée par tous les algorithmes. Les graphes partiels (tronçons ouverts,
 * tronçons acceptés par les critères) ne sont jamais recopiés : on passe un filtre {@link Predicate}.
 */
public class GrapheDomaine {
    private final DomaineSkiable domaine;
    private final Point[] parIndice;

    /**
     * Crée la vue graphe d'un domaine.
     * @param domaine domaine chargé
     */
    public GrapheDomaine(DomaineSkiable domaine) {
        this.domaine = domaine;
        parIndice = new Point[domaine.getNbPoints()];
        for (Point p : domaine.getPoints()) parIndice[p.getIndice()] = p;
    }

    /**
     * Renvoie le domaine.
     * @return le domaine
     */
    public DomaineSkiable getDomaine() { return domaine; }

    /**
     * Renvoie nombre de sommets n.
     * @return nombre de sommets n
     */
    public int getN() { return parIndice.length; }

    /**
     * Renvoie le point de cet indice.
     * @param i indice entre 0 et n-1
     * @return le point de cet indice
     */
    public Point point(int i) { return parIndice[i]; }

    /**
     * Arcs utilisables depuis un point.
     * @param p point
     * @param f filtre sur les tronçons
     * @param s DIRECT : arcs sortants ; INVERSE : arcs entrants ; NON_ORIENTE : les deux
     * @return les arcs acceptés par le filtre, dans l'ordre du fichier
     */
    public List<Troncon> arcs(Point p, Predicate<Troncon> f, Sens s) {
        List<Troncon> l = new ArrayList<>();
        if (s != Sens.INVERSE) for (Troncon t : p.getSortants()) if (f.test(t)) l.add(t);
        if (s != Sens.DIRECT) for (Troncon t : p.getEntrants()) if (f.test(t)) l.add(t);
        return l;
    }

    /**
     * Renvoie l'extrémité atteinte en empruntant l'arc.
     * @param t arc
     * @param depuis extrémité d'où l'on part
     * @param s sens de parcours
     * @return l'extrémité atteinte en empruntant l'arc
     */
    public static Point voisin(Troncon t, Point depuis, Sens s) {
        return switch (s) {
            case DIRECT -> t.getDestination();
            case INVERSE -> t.getOrigine();
            case NON_ORIENTE -> t.autreExtremite(depuis);
        };
    }

    /**
     * Renvoie filtre des tronçons ouverts.
     * @return filtre des tronçons ouverts
     */
    public static Predicate<Troncon> ouverts() { return Troncon::estOuvert; }

    /**
     * Renvoie filtre qui accepte tous les tronçons, même fermés.
     * @return filtre qui accepte tous les tronçons, même fermés
     */
    public static Predicate<Troncon> tous() { return t -> true; }
}
