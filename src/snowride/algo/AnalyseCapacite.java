package snowride.algo;

import snowride.modele.*;
import snowride.recherche.RapportSaturation;
import snowride.recherche.ResultatFlot;

import java.util.*;

/**
 * Capacité des remontées (nouveau besoin du client).
 * <ul>
 * <li>Flot maximal des fronts de neige vers une zone : algorithme d'Edmonds-Karp (Ford-Fulkerson avec chemins
 * augmentants trouvés par BFS), O(n m²). Une remontée a pour capacité son débit, une piste une capacité infinie.
 * La coupe minimale donne les remontées qui limitent l'accès à la zone (goulots).</li>
 * <li>Charge de chaque remontée : l'affluence de pointe est répartie depuis les fronts de neige vers les points de
 * départ des pistes (au prorata du nombre de pistes qui en partent), par l'itinéraire le plus rapide ; entre
 * remontées parallèles, la demande est partagée au prorata des débits. Taux d'utilisation = charge / débit.</li>
 * </ul>
 */
public class AnalyseCapacite {
    private final GrapheDomaine graphe;
    private final Dijkstra dijkstra;

    /**
     * Crée le service d'analyse de capacité.
     * @param graphe graphe du domaine
     */
    public AnalyseCapacite(GrapheDomaine graphe) {
        this.graphe = graphe;
        this.dijkstra = new Dijkstra(graphe);
    }

    /**
     * Renvoie les fronts de neige du domaine, d'où part l'affluence.
     * @return les fronts de neige du domaine, d'où part l'affluence
     */
    public List<Point> sources() {
        List<Point> l = new ArrayList<>();
        for (Point p : graphe.getDomaine().getPoints()) if (p.getType() == TypePoint.FRONT_DE_NEIGE) l.add(p);
        return l;
    }

    /**
     * Edmonds-Karp sur le graphe des tronçons ouverts, avec une super-source reliée aux sources
     * et un super-puits relié aux puits.
     * @param nom nom de la zone de destination
     * @param sources points de départ
     * @param puits points de la zone de destination
     * @return valeur du flot maximal (infini si aucune remontée ne limite) et remontées de la coupe minimale
     */
    public ResultatFlot fluxMax(String nom, List<Point> sources, List<Point> puits) {
        int n = graphe.getN(), S = n, T = n + 1;
        double inf = Double.POSITIVE_INFINITY;
        double[][] cap = new double[n + 2][n + 2];
        List<Set<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n + 2; i++) adj.add(new TreeSet<>());
        for (Troncon t : graphe.getDomaine().getTroncons()) {
            if (!t.estOuvert()) continue;
            int u = t.getOrigine().getIndice(), v = t.getDestination().getIndice();
            cap[u][v] += t instanceof Remontee r ? r.getDebit() : inf;
            adj.get(u).add(v);
            adj.get(v).add(u);
        }
        for (Point s : sources) { cap[S][s.getIndice()] = inf; adj.get(S).add(s.getIndice()); adj.get(s.getIndice()).add(S); }
        for (Point p : puits) { cap[p.getIndice()][T] = inf; adj.get(p.getIndice()).add(T); adj.get(T).add(p.getIndice()); }
        double flot = 0;
        int[] parent = new int[n + 2];
        while (true) {
            Arrays.fill(parent, -1);
            parent[S] = S;
            ArrayDeque<Integer> file = new ArrayDeque<>();
            file.add(S);
            while (!file.isEmpty() && parent[T] < 0) {
                int x = file.poll();
                for (int y : adj.get(x))
                    if (parent[y] < 0 && cap[x][y] > 1e-9) { parent[y] = x; file.add(y); }
            }
            if (parent[T] < 0) break;
            double b = inf;
            for (int y = T; y != S; y = parent[y]) b = Math.min(b, cap[parent[y]][y]);
            if (b == inf) return new ResultatFlot(nom, inf, List.of());
            for (int y = T; y != S; y = parent[y]) { cap[parent[y]][y] -= b; cap[y][parent[y]] += b; }
            flot += b;
        }
        List<Remontee> coupe = new ArrayList<>();
        for (Remontee r : graphe.getDomaine().getRemontees())
            if (r.estOuvert() && parent[r.getOrigine().getIndice()] >= 0 && parent[r.getDestination().getIndice()] < 0) coupe.add(r);
        return new ResultatFlot(nom, flot, coupe);
    }

    /**
     * Renvoie charge de chaque remontée en personnes par heure (0 pour une remontée fermée).
     * @param sources fronts de neige
     * @param affluence trajets demandés par heure, répartis également entre les sources
     * @return charge de chaque remontée en personnes par heure (0 pour une remontée fermée)
     */
    public Map<Remontee, Double> charges(List<Point> sources, double affluence) {
        DomaineSkiable d = graphe.getDomaine();
        Map<Remontee, Double> ch = new LinkedHashMap<>();
        for (Remontee r : d.getRemontees()) ch.put(r, 0.0);
        Map<Point, Integer> attractivite = new LinkedHashMap<>();
        int total = 0;
        for (Piste p : d.getPistes())
            if (p.estOuvert()) { attractivite.merge(p.getOrigine(), 1, Integer::sum); total++; }
        if (total == 0 || sources.isEmpty()) return ch;
        for (Point s : sources) {
            ResultatDijkstra r = dijkstra.calculer(s, null, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.DIRECT);
            for (Map.Entry<Point, Integer> e : attractivite.entrySet()) {
                Point dest = e.getKey();
                if (dest == s || !r.estAtteignable(dest)) continue;
                double q = affluence / sources.size() * e.getValue() / total;
                for (Troncon t : r.chemin(dest)) {
                    if (!(t instanceof Remontee rem)) continue;
                    List<Remontee> paralleles = new ArrayList<>();
                    for (Troncon u : rem.getOrigine().getSortants())
                        if (u instanceof Remontee ur && u.estOuvert() && u.getDestination() == rem.getDestination()) paralleles.add(ur);
                    double debitTotal = paralleles.stream().mapToDouble(Remontee::getDebit).sum();
                    for (Remontee p : paralleles) ch.merge(p, q * p.getDebit() / debitTotal, Double::sum);
                }
            }
        }
        return ch;
    }

    /**
     * Analyse complète : charges, taux d'utilisation et flot maximal vers chaque secteur sans front de neige.
     * @param titre nom de la situation étudiée
     * @param affluence affluence de pointe en trajets par heure
     * @return le rapport de saturation
     */
    public RapportSaturation analyser(String titre, double affluence) {
        List<Point> src = sources();
        List<ResultatFlot> flots = new ArrayList<>();
        for (Secteur s : graphe.getDomaine().getSecteurs()) {
            List<Point> pts = new ArrayList<>();
            for (Point p : graphe.getDomaine().getPoints()) if (p.getSecteur() == s) pts.add(p);
            if (pts.isEmpty() || pts.stream().anyMatch(src::contains)) continue;
            flots.add(fluxMax(s.getNom(), src, pts));
        }
        return new RapportSaturation(titre, affluence, charges(src, affluence), flots);
    }

    /**
     * Évalue une stratégie sur une copie du domaine.
     * @param domaine domaine chargé (non modifié)
     * @param s stratégie
     * @param affluence affluence de pointe
     * @return le rapport de saturation après la stratégie
     */
    public static RapportSaturation evaluer(DomaineSkiable domaine, Strategie s, double affluence) {
        return new AnalyseCapacite(new GrapheDomaine(s.appliquer(domaine))).analyser(s.getNom(), affluence);
    }
}
