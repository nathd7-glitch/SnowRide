package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.donnees.ChargeurDomaine;
import snowride.donnees.SauvegardeEtat;
import snowride.modele.*;
import snowride.recherche.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests d'évolution (fermetures E01 à E08) et cas limites (L01 à L10). */
@DisplayName("E et L - Évolution du domaine et cas limites")
class TestsEvolutionLimites {
    private static final double E = 0.005;

    private static Itineraire it(DomaineSkiable d, String a, String b, CriteresRecherche c) {
        return recherche(d).plusRapide(d.getPoint(a), d.getPoint(b), c);
    }

    private static Itineraire it(DomaineSkiable d, String a, String b) { return it(d, a, b, CriteresRecherche.aucun()); }

    @Test
    @DisplayName("E01 Fermeture d'une remontée (R05)")
    void e01() {
        DomaineSkiable d = collet();
        fermer(d, "R05");
        Itineraire i = it(d, "P01", "P14");
        assertEquals(49.06, i.getDureeTotale(), E);
        assertTrue(noms(i.getTroncons()).contains("Claran"));
    }

    @Test
    @DisplayName("E02 Deux fermetures (R05 et R04)")
    void e02() {
        DomaineSkiable d = collet();
        fermer(d, "R05", "R04");
        assertFalse(it(d, "P01", "P14").existe());
    }

    @Test
    @DisplayName("E03 Réouverture")
    void e03() {
        DomaineSkiable d = collet();
        RechercheItineraire r = recherche(d);
        fermer(d, "R05");
        assertEquals(49.06, r.plusRapide(d.getPoint("P01"), d.getPoint("P14"), CriteresRecherche.aucun()).getDureeTotale(), E);
        d.changerEtat("R05", Etat.OUVERT, null);
        assertEquals(41.75, r.plusRapide(d.getPoint("P01"), d.getPoint("P14"), CriteresRecherche.aucun()).getDureeTotale(), E);
    }

    @Test
    @DisplayName("E04 Fermeture d'une remontée de départ (Tufs)")
    void e04() {
        DomaineSkiable d = collet();
        fermer(d, "R01");
        RapportAccessibilite r = new AnalyseAccessibilite(new GrapheDomaine(d)).analyser(d.getPoint("P01"));
        assertEquals(12, r.getInaccessibles().size());
        assertFalse(r.getInaccessibles().contains(d.getPoint("P02")));
    }

    @Test
    @DisplayName("E05 Fermetures sur le petit domaine")
    void e05() {
        DomaineSkiable d = mini();
        fermer(d, "R2");
        Itineraire i = it(d, "FN", "B");
        assertEquals("R1,T2", ids(i.getTroncons()));
        assertEquals(12.00, i.getDureeTotale(), E);
        fermer(d, "R1");
        assertFalse(it(d, "FN", "B").existe());
    }

    @Test
    @DisplayName("E06 Effet d'une fermeture sur la capacité")
    void e06() {
        DomaineSkiable d = collet();
        fermer(d, "R05");
        RapportSaturation r = new AnalyseCapacite(new GrapheDomaine(d)).analyser("R05 fermé", d.getAffluence());
        assertEquals(0, r.getFlots().stream().filter(f -> f.getNom().equals("Pré-Rond")).findFirst().orElseThrow().getValeur(), 1e-9);
    }

    @Test
    @DisplayName("E07 Fermeture d'un service (poste de secours S05)")
    void e07() {
        DomaineSkiable d = collet();
        double avant = it(d, "P01", "P14").getDureeTotale();
        fermer(d, "S05");
        assertEquals(avant, it(d, "P01", "P14").getDureeTotale(), 1e-9);
        assertEquals("P01", pts(d.getPostesSecoursOuverts()));
    }

    @Test
    @DisplayName("E08 Historique et sauvegarde de deux fermetures")
    void e08() throws Exception {
        DomaineSkiable d = collet();
        fermer(d, "R05", "T21");
        List<Modification> h = d.getHistorique();
        assertEquals(2, h.size());
        assertEquals("R05", h.get(0).getEquipement().getId());
        assertEquals("T21", h.get(1).getEquipement().getId());
        Path f = Files.createTempFile("etat", ".txt");
        new SauvegardeEtat().enregistrer(d, f.toString());
        List<String> l = Files.readAllLines(f).stream().filter(x -> !x.startsWith("#")).toList();
        assertEquals(2, l.size());
        // le fichier d'état suit l'ordre du fichier du domaine (pistes puis remontées), pas l'ordre des modifications
        assertTrue(l.stream().anyMatch(x -> x.startsWith("R05;FERME;")));
        assertTrue(l.stream().anyMatch(x -> x.startsWith("T21;FERME;")));
    }

    @Test
    @DisplayName("L01 Domaine minimal (un point, aucun tronçon)")
    void l01() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger(D + "tests/domaine_minimal.txt");
        assertEquals(1, d.getNbPoints());
        assertFalse(ch.getAvertissements().isEmpty());
        assertNull(parcours(d).rechercher(d.getPoint("FN"), CriteresRecherche.aucun(), 30, true));
        assertNull(parcours(d).rechercher(d.getPoint("FN"), CriteresRecherche.aucun(), 30, false));
    }

    @Test
    @DisplayName("L02 Tout est fermé")
    void l02() {
        DomaineSkiable d = mini();
        fermer(d, "T1", "T2", "T3", "T4", "R1", "R2");
        assertFalse(it(d, "FN", "B").existe());
        RapportAccessibilite r = new AnalyseAccessibilite(new GrapheDomaine(d)).analyser(d.getPoint("FN"));
        assertEquals("A,B,C", pts(r.getInaccessibles()));
    }

    @Test
    @DisplayName("L03 Parcours trop court (10 min)")
    void l03() {
        DomaineSkiable d = mini();
        RechercheParcours rp = parcours(d);
        assertNull(rp.rechercher(d.getPoint("FN"), CriteresRecherche.aucun(), 10, true));
        ParcoursGlisse p = rp.rechercher(d.getPoint("FN"), CriteresRecherche.aucun(), 10, false);
        assertEquals("R2,T4", ids(p.getTroncons()));
        assertEquals(8, p.getDureeTotale(), E);
        assertEquals(3, p.getTempsDescente(), E);
    }

    @Test
    @DisplayName("L04 Durée nulle refusée")
    void l04() {
        DomaineSkiable d = mini();
        assertThrows(IllegalArgumentException.class, () -> parcours(d).rechercher(d.getPoint("FN"), CriteresRecherche.aucun(), 0, true));
    }

    @Test
    @DisplayName("L05 Point inexistant saisi dans la console")
    void l05() {
        String s = console(dossierTemporaire(), "mini_exemple.txt", "2", "P99", "FN", "B", "n", "0");
        assertTrue(s.contains("point « P99 » inconnu"));
        assertTrue(s.contains("Total : 8,0 min"));
    }

    @Test
    @DisplayName("L06 Aucune remontée autorisée (K = 0)")
    void l06() {
        DomaineSkiable d = collet();
        Itineraire i = it(d, "P04", "P01", new CriteresRecherche().nbRemonteesMax(0));
        assertEquals("Chemin des dames", noms(i.getTroncons()));
        assertEquals(5.08, i.getDureeTotale(), E);
        assertFalse(it(d, "P01", "P14", new CriteresRecherche().nbRemonteesMax(0)).existe());
    }

    @Test
    @DisplayName("L07 Nombre de postes extrême (k = 0, k = n)")
    void l07() {
        DomaineSkiable d = collet();
        PlacementPostes pp = new PlacementPostes(new Dijkstra(new GrapheDomaine(d)));
        assertThrows(IllegalArgumentException.class, () -> pp.gonzalez(0, List.of()));
        PlanPostesSecours p = pp.gonzalez(14, d.getPostesSecoursOuverts());
        assertEquals(14, p.getPostes().size());
        assertEquals(0, p.getRayon(), 1e-9);
    }

    @Test
    @DisplayName("L08 Affluence nulle")
    void l08() {
        DomaineSkiable d = collet();
        RapportSaturation r = new AnalyseCapacite(new GrapheDomaine(d)).analyser("affluence nulle", 0);
        for (double t : r.getTaux().values()) assertEquals(0, t, 1e-12);
        assertTrue(r.getGoulots().isEmpty());
    }

    @Test
    @DisplayName("L09 Point sans sortie (puits)")
    void l09() {
        DomaineSkiable d = fermetures();
        fermer(d, "R4");
        assertFalse(it(d, "Z", "FN").existe());
        assertNull(parcours(d).rechercher(d.getPoint("Z"), CriteresRecherche.aucun(), 60, true));
    }

    @Test
    @DisplayName("L10 Performance sur un domaine de 500 points")
    void l10() throws Exception {
        Path f = Files.createTempFile("genere_500", ".txt");
        GenerateurDomaine.generer(f.toString(), 20, 25, 2026);
        long t0 = System.nanoTime();
        DomaineSkiable d = new ChargeurDomaine().charger(f.toString());
        GrapheDomaine g = new GrapheDomaine(d);
        assertEquals(500, d.getNbPoints());
        Point fn = d.getPoint("G19_00");
        ResultatDijkstra r = new Dijkstra(g).calculer(fn, null, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.DIRECT);
        RapportAccessibilite a = new AnalyseAccessibilite(g).analyser(fn);
        double ms = (System.nanoTime() - t0) / 1e6;
        assertTrue(ms < 1000, "chargement + Dijkstra + accessibilité : " + ms + " ms");
        assertTrue(r.estAtteignable(d.getPoint("G00_00")));
        assertTrue(a.getInaccessibles().isEmpty());
        RechercheParcours rp = new RechercheParcours(new Dijkstra(g));
        long t1 = System.nanoTime();
        ParcoursGlisse p = rp.rechercher(fn, CriteresRecherche.aucun(), 240, true);
        double msParcours = (System.nanoTime() - t1) / 1e6;
        assertEquals(ParcoursGlisse.Methode.PROGRAMMATION_DYNAMIQUE, p.getMethode(), "l'exploration est arrêtée après 10^6 appels");
        assertTrue(p.getDureeTotale() <= 240 + 1e-9);
        assertTrue(p.getTempsDescente() >= rp.glouton(fn, CriteresRecherche.aucun(), 240, true).getTempsDescente() - 1e-9);
        assertTrue(msParcours < 10_000, "parcours de glisse : " + msParcours + " ms");
    }
}
