package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.modele.*;
import snowride.recherche.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests des algorithmes A01 à A24 du plan de tests. */
@DisplayName("A - Algorithmes")
class TestsAlgorithmes {
    private static final double E = 0.005;

    private static Itineraire it(DomaineSkiable d, String a, String b, CriteresRecherche c) {
        return recherche(d).plusRapide(d.getPoint(a), d.getPoint(b), c);
    }

    private static Itineraire it(DomaineSkiable d, String a, String b) {
        return it(d, a, b, CriteresRecherche.aucun());
    }

    @Test
    @DisplayName("A01 Itinéraire le plus rapide (mini, FN -> B)")
    void a01() {
        Itineraire i = it(mini(), "FN", "B");
        assertEquals("R2,T4", ids(i.getTroncons()));
        assertEquals(8.00, i.getDureeTotale(), E);
    }

    @Test
    @DisplayName("A02 Itinéraire le plus court en distance")
    void a02() {
        Itineraire i = it(mini(), "FN", "B", new CriteresRecherche().optimiser(Optimisation.DISTANCE));
        assertEquals("R2,T4", ids(i.getTroncons()));
        assertEquals(1600, i.getLongueurTotale(), E);
    }

    @Test
    @DisplayName("A03 Départ = arrivée")
    void a03() {
        Itineraire i = it(mini(), "FN", "FN");
        assertTrue(i.existe());
        assertTrue(i.estVide());
        assertEquals(0, i.getDureeTotale(), E);
    }

    @Test
    @DisplayName("A04 Multigraphe : choix entre pistes parallèles")
    void a04() {
        Itineraire i = it(mini(), "A", "C");
        assertEquals("T2,T3,R2", ids(i.getTroncons()));
        assertEquals(18.00, i.getDureeTotale(), E);
    }

    @Test
    @DisplayName("A05 Sens INVERSE (durée de retour vers A)")
    void a05() {
        DomaineSkiable d = mini();
        ResultatDijkstra r = new Dijkstra(new GrapheDomaine(d)).calculer(d.getPoint("A"), null, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.INVERSE);
        assertEquals(17.00, r.distance(d.getPoint("B")), E);
        assertEquals("T3,R1", ids(r.chemin(d.getPoint("B"))));
    }

    @Test
    @DisplayName("A06 Tas et tableau donnent le même résultat")
    void a06() {
        DomaineSkiable d = collet();
        Dijkstra dj = new Dijkstra(new GrapheDomaine(d));
        for (Point s : d.getPoints()) {
            ResultatDijkstra a = dj.calculer(s, null, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.DIRECT);
            ResultatDijkstra b = dj.calculerTableau(s, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.DIRECT);
            for (Point p : d.getPoints()) assertEquals(a.distance(p), b.distance(p), 1e-9, s.getId() + " -> " + p.getId());
        }
    }

    @Test
    @DisplayName("A07 Itinéraire réel P01 -> P14")
    void a07() {
        DomaineSkiable d = collet();
        Itineraire i = it(d, "P01", "P14");
        assertEquals("Tufs, Gentiane, Grand Collet, Bergeries, Grand Paul", noms(i.getTroncons()));
        assertEquals(41.75, i.getDureeTotale(), E);
        Itineraire j = it(d, "P01", "P14", new CriteresRecherche().optimiser(Optimisation.DISTANCE));
        assertEquals(i.getTroncons(), j.getTroncons());
        assertEquals(5785, j.getLongueurTotale(), E);
    }

    @Test
    @DisplayName("A08 Itinéraire de retour P13 -> P01")
    void a08() {
        Itineraire i = it(collet(), "P13", "P01");
        assertEquals("Grand Paul, Les Goutianes, Chemin des dames", noms(i.getTroncons()));
        assertEquals(19.6, i.getDureeTotale(), 0.05);
    }

    @Test
    @DisplayName("A09 Niveau maximum (Collet, max bleue)")
    void a09() {
        Itineraire i = it(collet(), "P01", "P14", new CriteresRecherche().niveauMax(Niveau.BLEUE));
        assertEquals("Tufs, Gentiane, Claran, L'Embrune (haut), Goulet, Grand Paul", noms(i.getTroncons()));
        assertEquals(49.06, i.getDureeTotale(), E);
        assertTrue(i.getNiveauMax().auPlus(Niveau.BLEUE));
    }

    @Test
    @DisplayName("A10 Niveau maximum (mini, max bleue)")
    void a10() {
        Itineraire i = it(mini(), "FN", "B", new CriteresRecherche().niveauMax(Niveau.BLEUE));
        assertEquals("R1,T1", ids(i.getTroncons()));
        assertEquals(14.00, i.getDureeTotale(), E);
    }

    @Test
    @DisplayName("A11 Type de remontée évité")
    void a11() {
        Itineraire i = it(mini(), "FN", "B", new CriteresRecherche().eviter(TypeRemontee.TELESKI));
        assertEquals("R1,T2", ids(i.getTroncons()));
        assertEquals(12.00, i.getDureeTotale(), E);
        assertEquals(41.75, it(collet(), "P01", "P14", new CriteresRecherche().eviter(TypeRemontee.TELESKI)).getDureeTotale(), E);
    }

    @Test
    @DisplayName("A12 Nombre maximal de remontées (graphe des états)")
    void a12() {
        DomaineSkiable d = collet();
        Itineraire k3 = it(d, "P01", "P14", new CriteresRecherche().nbRemonteesMax(3));
        assertEquals(41.75, k3.getDureeTotale(), E);
        assertEquals(3, k3.getNbRemontees());
        assertFalse(it(d, "P01", "P14", new CriteresRecherche().nbRemonteesMax(2)).existe());
    }

    @Test
    @DisplayName("A13 Durée maximale")
    void a13() {
        DomaineSkiable d = collet();
        assertEquals(41.75, it(d, "P01", "P14", new CriteresRecherche().dureeMax(45)).getDureeTotale(), E);
        assertFalse(it(d, "P01", "P14", new CriteresRecherche().dureeMax(40)).existe());
    }

    @Test
    @DisplayName("A14 Égalité de durée : premier dans l'ordre du fichier")
    void a14() {
        Itineraire i = it(collet(), "P04", "P07");
        assertEquals("R06", ids(i.getTroncons()));
        assertEquals(3.50, i.getDureeTotale(), E);
    }

    private static ParcoursGlisse pg(DomaineSkiable d, String dep, double duree, boolean retour) {
        return parcours(d).rechercher(d.getPoint(dep), CriteresRecherche.aucun(), duree, retour);
    }

    @Test
    @DisplayName("A15 Parcours de glisse avec retour (mini, FN, 45 min)")
    void a15() {
        ParcoursGlisse p = pg(mini(), "FN", 45, true);
        assertEquals("R1,T1,T3,R1,T2,T3", ids(p.getTroncons()));
        assertEquals(28, p.getTempsDescente(), E);
        assertEquals(44, p.getDureeTotale(), E);
        assertEquals(4, p.getNbDescentes());
    }

    @Test
    @DisplayName("A16 Parcours de glisse court (mini, FN, 20 min)")
    void a16() {
        ParcoursGlisse p = pg(mini(), "FN", 20, true);
        assertEquals("R2,T4,T3", ids(p.getTroncons()));
        assertEquals(17, p.getDureeTotale(), E);
        assertEquals(12, p.getTempsDescente(), E);
    }

    @Test
    @DisplayName("A17 Parcours de glisse long (mini, FN, 60 min)")
    void a17() {
        ParcoursGlisse p = pg(mini(), "FN", 60, true);
        assertEquals(57, p.getDureeTotale(), E);
        assertEquals(39, p.getTempsDescente(), E);
        assertEquals(6, p.getNbDescentes());
    }

    @Test
    @DisplayName("A18 Parcours de glisse réel (Collet, P04, 30 min)")
    void a18() {
        ParcoursGlisse p = pg(collet(), "P04", 30, true);
        assertEquals(30, p.getDureeTotale(), 0.05);
        assertEquals(16, p.getTempsDescente(), 0.05);
        assertEquals("R06,T05,R06,T05,R06,T05,R06,T05", ids(p.getTroncons()));
    }

    @Test
    @DisplayName("A19 Propriétés de tout parcours (exact et glouton)")
    void a19() {
        Object[][] cas = {{mini(), "FN", 45.0}, {mini(), "FN", 20.0}, {mini(), "FN", 60.0}, {collet(), "P04", 30.0}, {collet(), "P01", 90.0}};
        for (Object[] c : cas) {
            DomaineSkiable d = (DomaineSkiable) c[0];
            Point dep = d.getPoint((String) c[1]);
            double duree = (Double) c[2];
            RechercheParcours rp = parcours(d);
            ParcoursGlisse exact = rp.rechercher(dep, CriteresRecherche.aucun(), duree, true);
            ParcoursGlisse glouton = rp.glouton(dep, CriteresRecherche.aucun(), duree, true);
            for (ParcoursGlisse p : List.of(exact, glouton)) {
                assertTrue(p.getDureeTotale() <= duree + 1e-9);
                assertSame(dep, p.getArrivee());
                Point x = dep;
                for (Troncon t : p.getTroncons()) {
                    assertSame(x, t.getOrigine());
                    assertTrue(t.estOuvert());
                    x = t.getDestination();
                }
            }
            assertTrue(glouton.getTempsDescente() <= exact.getTempsDescente() + 1e-9);
        }
        RechercheParcours rp = parcours(mini());
        rp.setAppelsMax(10);
        ParcoursGlisse p = rp.rechercher(mini().getPoint("FN"), CriteresRecherche.aucun(), 45, true);
        assertEquals(ParcoursGlisse.Methode.PROGRAMMATION_DYNAMIQUE, p.getMethode());
        assertEquals(28, p.getTempsDescente(), E);
    }

    @Test
    @DisplayName("A25 Programmation dynamique : même optimum que l'exploration complète")
    void a25() {
        Object[][] cas = {{mini(), "FN", 20.0}, {mini(), "FN", 45.0}, {mini(), "FN", 60.0}, {collet(), "P01", 30.0}, {collet(), "P01", 60.0}, {collet(), "P04", 30.0}};
        for (Object[] c : cas) {
            DomaineSkiable d = (DomaineSkiable) c[0];
            RechercheParcours rp = parcours(d);
            Point dep = d.getPoint((String) c[1]);
            ParcoursGlisse exact = rp.rechercher(dep, CriteresRecherche.aucun(), (Double) c[2], true);
            ParcoursGlisse dp = rp.programmationDynamique(dep, CriteresRecherche.aucun(), (Double) c[2], true);
            assertEquals(ParcoursGlisse.Methode.EXPLORATION_COMPLETE, exact.getMethode());
            assertEquals(exact.getTempsDescente(), dp.getTempsDescente(), 0.01, c[1] + " en " + c[2] + " min");
            assertTrue(dp.getDureeTotale() <= (Double) c[2] + 1e-9);
        }
        // sur le Collet en 90 min, l'exploration dépasse 10^6 appels : la programmation dynamique prend le relais
        DomaineSkiable d = collet();
        ParcoursGlisse p = parcours(d).rechercher(d.getPoint("P01"), CriteresRecherche.aucun(), 90, true);
        assertEquals(ParcoursGlisse.Methode.PROGRAMMATION_DYNAMIQUE, p.getMethode());
        assertEquals(50.96, p.getTempsDescente(), E);
        assertTrue(p.getTempsDescente() > parcours(d).glouton(d.getPoint("P01"), CriteresRecherche.aucun(), 90, true).getTempsDescente());
    }

    @Test
    @DisplayName("A26 Distance la plus courte avec une durée maximale (algorithme à étiquettes)")
    void a26() {
        DomaineSkiable d = collet();
        Itineraire libre = it(d, "P04", "P02", new CriteresRecherche().optimiser(Optimisation.DISTANCE));
        assertEquals("Chemin des dames, Tapetto", noms(libre.getTroncons()));
        assertEquals(9.205, libre.getDureeTotale(), E);
        Itineraire limite = it(d, "P04", "P02", new CriteresRecherche().optimiser(Optimisation.DISTANCE).dureeMax(8));
        assertTrue(limite.existe(), "avant la correction, aucun itinéraire n'était proposé");
        assertEquals("Chemin des dames, Malatrait", noms(limite.getTroncons()));
        assertEquals(1500, limite.getLongueurTotale(), E);
        assertTrue(limite.getDureeTotale() <= 8);
        assertFalse(it(d, "P04", "P02", new CriteresRecherche().optimiser(Optimisation.DISTANCE).dureeMax(5)).existe());
    }

    @Test
    @DisplayName("A20 Accessibilité, tout ouvert")
    void a20() {
        for (DomaineSkiable d : List.of(mini(), collet())) {
            Point ref = d.getPoints().iterator().next();
            RapportAccessibilite r = new AnalyseAccessibilite(new GrapheDomaine(d)).analyser(ref);
            assertTrue(r.getInaccessibles().isEmpty());
            assertTrue(r.getPieges().isEmpty());
        }
    }

    @Test
    @DisplayName("A21 Accessibilité après fermeture (fermetures.txt)")
    void a21() {
        String[][] cas = {{"R1", "H1,H2,Z,V", ""}, {"R2", "H2,Z", ""}, {"R4", "", "Z"}};
        for (String[] c : cas) {
            DomaineSkiable d = fermetures();
            fermer(d, c[0]);
            RapportAccessibilite r = new AnalyseAccessibilite(new GrapheDomaine(d)).analyser(d.getPoint("FN"));
            assertEquals(sorted(c[1]), sorted(pts(r.getInaccessibles())), "fermeture de " + c[0]);
            assertEquals(c[2], pts(r.getPieges()), "pièges après fermeture de " + c[0]);
        }
    }

    private static String sorted(String s) {
        if (s.isEmpty()) return s;
        String[] t = s.split(",");
        java.util.Arrays.sort(t);
        return String.join(",", t);
    }

    @Test
    @DisplayName("A22 Piège sur le domaine réel (fermer T11 et T13)")
    void a22() {
        DomaineSkiable d = collet();
        fermer(d, "T11", "T13");
        RapportAccessibilite r = new AnalyseAccessibilite(new GrapheDomaine(d)).analyser(d.getPoint("P01"));
        assertEquals("P08", pts(r.getPieges()));
        assertTrue(r.getInaccessibles().isEmpty());
    }

    @Test
    @DisplayName("A23 Postes de secours (Gonzalez et exhaustif)")
    void a23() {
        DomaineSkiable d = collet();
        PlacementPostes pp = new PlacementPostes(new Dijkstra(new GrapheDomaine(d)));
        List<Point> ex = d.getPostesSecoursOuverts();
        assertEquals("P04,P01", pts(ex));
        assertEquals(10.77, pp.gonzalez(2, ex).getRayon(), E);
        PlanPostesSecours k3 = pp.gonzalez(3, ex);
        assertEquals("P04,P01,P11", pts(k3.getPostes()));
        assertEquals(7.3, k3.getRayon(), 0.05);
        PlanPostesSecours opt = pp.exhaustif(3);
        assertEquals("P01,P04,P09", pts(opt.getPostes()));
        assertEquals(k3.getRayon(), opt.getRayon(), 0.05);
        PlanPostesSecours k4 = pp.gonzalez(4, ex);
        assertEquals("P13", k4.getPostes().get(3).getId());
        assertEquals(6.0, k4.getRayon(), 0.05);
    }

    @Test
    @DisplayName("A24 Multicritère : profils rapide et prudent")
    void a24() {
        DomaineSkiable d = collet();
        RechercheItineraire r = recherche(d);
        Point a = d.getPoint("P01"), b = d.getPoint("P14");
        Itineraire rapide = r.multicritere(a, b, CriteresRecherche.aucun(), ProfilMulticritere.rapide());
        assertEquals(it(d, "P01", "P14").getTroncons(), rapide.getTroncons());
        Itineraire prudent = r.multicritere(a, b, CriteresRecherche.aucun(), ProfilMulticritere.prudent());
        assertEquals("Tufs, Gentiane, Grand Collet, La Croix, Goulet, Grand Paul", noms(prudent.getTroncons()));
        assertEquals(45.2, prudent.getDureeTotale(), 0.05);
        assertTrue(prudent.getDifficulteTotale() < rapide.getDifficulteTotale());
        List<Itineraire> l = r.multicritere(a, b, CriteresRecherche.aucun(),
                List.of(ProfilMulticritere.rapide(), ProfilMulticritere.prudent(), ProfilMulticritere.peuDeRemontees()));
        for (Itineraire x : l) for (Itineraire y : l) assertFalse(RechercheItineraire.domine(x, y));
    }
}
