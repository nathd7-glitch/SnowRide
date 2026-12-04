package snowride.algo;

import snowride.modele.*;
import snowride.recherche.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Predicate;

/** Recherche d'itinéraires entre deux points (problèmes P1, P2 et extension multicritère). */
public class RechercheItineraire {
    private final Dijkstra dijkstra;

    /**
     * Crée le service de recherche d'itinéraires.
     * @param dijkstra algorithme de plus court chemin sur le graphe du domaine
     */
    public RechercheItineraire(Dijkstra dijkstra) {
        this.dijkstra = dijkstra;
    }

    /**
     * Itinéraire optimal selon les critères. Avec un nombre maximal de remontées, la recherche passe par le
     * graphe des états ; avec une durée maximale, un itinéraire trop long est refusé.
     * @param dep départ
     * @param arr arrivée
     * @param c critères de l'usager
     * @return l'itinéraire, ou un résultat « aucun itinéraire »
     */
    public Itineraire plusRapide(Point dep, Point arr, CriteresRecherche c) {
        if (c.getDureeMax() >= 0 && c.getOptimise() == Optimisation.DISTANCE) return sousContraintes(dep, arr, c);
        if (c.getNbRemonteesMax() >= 0) return avecRemonteesMax(dep, arr, c);
        ResultatDijkstra r = dijkstra.calculer(dep, arr, filtre(c), c::cout, Sens.DIRECT);
        if (!r.estAtteignable(arr)) return Itineraire.aucun(dep, arr);
        return limiteDuree(new Itineraire(dep, arr, r.chemin(arr)), c);
    }

    /**
     * Plus court chemin avec au plus K remontées : Dijkstra sur le graphe des états (point, nombre de remontées
     * déjà prises). Ce graphe a n(K+1) sommets ; il n'est pas construit en mémoire, les états sont créés pendant la recherche.
     * @param dep départ
     * @param arr arrivée
     * @param c critères (nbRemonteesMax = K)
     * @return l'itinéraire, ou « aucun itinéraire »
     */
    public Itineraire avecRemonteesMax(Point dep, Point arr, CriteresRecherche c) {
        int k = c.getNbRemonteesMax(), n = dijkstra.getGraphe().getN();
        int nbEtats = n * (k + 1);
        double[] dist = new double[nbEtats];
        Troncon[] parent = new Troncon[nbEtats];
        int[] etatParent = new int[nbEtats];
        boolean[] marque = new boolean[nbEtats];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);
        Predicate<Troncon> f = filtre(c);
        PriorityQueue<double[]> file = new PriorityQueue<>((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
        int e0 = dep.getIndice() * (k + 1);
        dist[e0] = 0;
        file.add(new double[]{0, e0});
        while (!file.isEmpty()) {
            double[] e = file.poll();
            int etat = (int) e[1];
            if (marque[etat]) continue;
            marque[etat] = true;
            Point x = dijkstra.getGraphe().point(etat / (k + 1));
            int r = etat % (k + 1);
            if (x == arr) {
                List<Troncon> chemin = new ArrayList<>();
                for (int s = etat; s != e0; s = etatParent[s]) chemin.add(parent[s]);
                Collections.reverse(chemin);
                return limiteDuree(new Itineraire(dep, arr, chemin), c);
            }
            for (Troncon t : x.getSortants()) {
                if (!f.test(t)) continue;
                int nr = r + (t.estDescente() ? 0 : 1);
                if (nr > k) continue;
                int ne = t.getDestination().getIndice() * (k + 1) + nr;
                double nd = e[0] + c.cout(t);
                if (!marque[ne] && nd < dist[ne]) {
                    dist[ne] = nd;
                    parent[ne] = t;
                    etatParent[ne] = etat;
                    file.add(new double[]{nd, ne});
                }
            }
        }
        return Itineraire.aucun(dep, arr);
    }

    /** Étiquette de la recherche sous contraintes : un chemin partiel jusqu'à un point. */
    private record Etiquette(Point point, double cout, double duree, int remontees, Troncon arc, Etiquette parent) {
        boolean domine(Etiquette o) {
            return cout <= o.cout + 1e-9 && duree <= o.duree + 1e-9 && remontees <= o.remontees;
        }
    }

    /**
     * Plus court chemin sous contraintes de ressources (durée maximale, nombre maximal de remontées) quand on
     * optimise une autre grandeur que la durée, par exemple la distance. Algorithme à étiquettes : chaque point garde
     * les chemins partiels non dominés (coût, durée, remontées) ; la file traite d'abord le plus petit coût, et la
     * première étiquette qui atteint l'arrivée est optimale. Un chemin qui dépasse une limite est abandonné.
     * Le problème est NP-difficile en général, mais les étiquettes dominées sont supprimées, ce qui reste rapide
     * sur un domaine skiable.
     * @param dep départ
     * @param arr arrivée
     * @param c critères (durée maximale, nombre maximal de remontées, grandeur optimisée)
     * @return l'itinéraire de coût minimal qui respecte les limites, ou « aucun itinéraire »
     */
    public Itineraire sousContraintes(Point dep, Point arr, CriteresRecherche c) {
        Predicate<Troncon> f = filtre(c);
        double dMax = c.getDureeMax() >= 0 ? c.getDureeMax() + 1e-9 : Double.POSITIVE_INFINITY;
        int kMax = c.getNbRemonteesMax() >= 0 ? c.getNbRemonteesMax() : Integer.MAX_VALUE;
        List<List<Etiquette>> gardees = new ArrayList<>();
        for (int i = 0; i < dijkstra.getGraphe().getN(); i++) gardees.add(new ArrayList<>());
        PriorityQueue<Etiquette> file = new PriorityQueue<>((a, b) -> a.cout() != b.cout() ? Double.compare(a.cout(), b.cout()) : Double.compare(a.duree(), b.duree()));
        Etiquette e0 = new Etiquette(dep, 0, 0, 0, null, null);
        file.add(e0);
        gardees.get(dep.getIndice()).add(e0);
        while (!file.isEmpty()) {
            Etiquette e = file.poll();
            if (!gardees.get(e.point().getIndice()).contains(e)) continue;
            if (e.point() == arr) {
                List<Troncon> chemin = new ArrayList<>();
                for (Etiquette x = e; x.arc() != null; x = x.parent()) chemin.add(x.arc());
                Collections.reverse(chemin);
                return new Itineraire(dep, arr, chemin);
            }
            for (Troncon t : e.point().getSortants()) {
                if (!f.test(t)) continue;
                Etiquette n = new Etiquette(t.getDestination(), e.cout() + c.cout(t), e.duree() + t.getDuree(),
                        e.remontees() + (t.estDescente() ? 0 : 1), t, e);
                if (n.duree() > dMax || n.remontees() > kMax) continue;
                List<Etiquette> l = gardees.get(n.point().getIndice());
                if (l.stream().anyMatch(o -> o.domine(n))) continue;
                l.removeIf(n::domine);
                l.add(n);
                file.add(n);
            }
        }
        return Itineraire.aucun(dep, arr);
    }

    /**
     * Itinéraire qui minimise le coût du profil multicritère.
     * @param dep départ
     * @param arr arrivée
     * @param c critères d'exclusion
     * @param p profil (poids des critères)
     * @return l'itinéraire, ou « aucun itinéraire »
     */
    public Itineraire multicritere(Point dep, Point arr, CriteresRecherche c, ProfilMulticritere p) {
        p.normaliser(dijkstra.getGraphe().getDomaine().getTroncons());
        ResultatDijkstra r = dijkstra.calculer(dep, arr, filtre(c), p::cout, Sens.DIRECT);
        if (!r.estAtteignable(arr)) return Itineraire.aucun(dep, arr);
        Itineraire it = new Itineraire(dep, arr, r.chemin(arr));
        it.setLibelle(p.getNom());
        return limiteDuree(it, c);
    }

    /**
     * Calcule l'itinéraire de chaque profil et ne garde que les itinéraires non dominés
     * (durée, difficulté totale et nombre de remontées), sans doublon.
     * @param dep départ
     * @param arr arrivée
     * @param c critères d'exclusion
     * @param profils profils à comparer
     * @return les itinéraires proposés à l'usager
     */
    public List<Itineraire> multicritere(Point dep, Point arr, CriteresRecherche c, List<ProfilMulticritere> profils) {
        List<Itineraire> l = new ArrayList<>();
        for (ProfilMulticritere p : profils) {
            Itineraire it = multicritere(dep, arr, c, p);
            if (!it.existe()) continue;
            boolean doublon = false;
            for (Itineraire o : l) if (o.getTroncons().equals(it.getTroncons())) { doublon = true; o.setLibelle(o.getLibelle() + ", " + p.getNom()); }
            if (!doublon) l.add(it);
        }
        List<Itineraire> res = new ArrayList<>();
        for (Itineraire a : l) {
            boolean domine = false;
            for (Itineraire b : l) if (b != a && domine(b, a)) domine = true;
            if (!domine) res.add(a);
        }
        return res;
    }

    /**
     * Renvoie vrai si a est au moins aussi bon que b sur les trois critères et meilleur sur l'un d'eux.
     * @param a premier itinéraire
     * @param b second itinéraire
     * @return vrai si a est au moins aussi bon que b sur les trois critères et meilleur sur l'un d'eux
     */
    public static boolean domine(Itineraire a, Itineraire b) {
        double e = 1e-9;
        boolean auMoins = a.getDureeTotale() <= b.getDureeTotale() + e && a.getDifficulteTotale() <= b.getDifficulteTotale() + e
                && a.getNbRemontees() <= b.getNbRemontees();
        boolean mieux = a.getDureeTotale() < b.getDureeTotale() - e || a.getDifficulteTotale() < b.getDifficulteTotale() - e
                || a.getNbRemontees() < b.getNbRemontees();
        return auMoins && mieux;
    }

    private Predicate<Troncon> filtre(CriteresRecherche c) {
        return GrapheDomaine.ouverts().and(c::accepte);
    }

    private Itineraire limiteDuree(Itineraire it, CriteresRecherche c) {
        if (c.getDureeMax() >= 0 && it.getDureeTotale() > c.getDureeMax() + 1e-9) return Itineraire.aucun(it.getDepart(), it.getArrivee());
        return it;
    }
}
