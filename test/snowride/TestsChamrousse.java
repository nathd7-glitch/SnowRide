package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.donnees.ChargeurDomaine;
import snowride.modele.*;
import snowride.recherche.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests sur le deuxième domaine réel, Chamrousse (25 points, 42 tronçons de piste, 14 remontées). */
@DisplayName("D - Deuxième domaine réel : Chamrousse")
class TestsChamrousse {
    private static final double E = 0.005;

    private static DomaineSkiable cham() { return charger("chamrousse.txt"); }

    @Test
    @DisplayName("D01 Chargement de Chamrousse sans avertissement")
    void d01() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger(D + "chamrousse.txt");
        assertEquals(25, d.getNbPoints());
        assertEquals(42, d.getPistes().size());
        assertEquals(14, d.getRemontees().size());
        assertEquals(5, d.getSecteurs().size());
        assertTrue(ch.getAvertissements().isEmpty());
        assertEquals(5.88, ((Troncon) d.getEquipement("R06")).getDuree(), E);
    }

    @Test
    @DisplayName("D02 Itinéraire du Recoin à Casserousse 1400 par la Croix")
    void d02() {
        DomaineSkiable d = cham();
        Itineraire i = recherche(d).plusRapide(d.getPoint("P01"), d.getPoint("P14"), CriteresRecherche.aucun());
        assertEquals("Télécabine de la Croix, Couloir de Casserousse, Olympique Hommes", noms(i.getTroncons()));
        assertEquals(17.77, i.getDureeTotale(), E);
        assertEquals(5000, i.getLongueurTotale(), E);
    }

    @Test
    @DisplayName("D03 Casserousse 1400 n'est accessible que par des rouges et des noires")
    void d03() {
        DomaineSkiable d = cham();
        assertFalse(recherche(d).plusRapide(d.getPoint("P01"), d.getPoint("P14"), new CriteresRecherche().niveauMax(Niveau.BLEUE)).existe());
        Itineraire j = recherche(d).plusRapide(d.getPoint("P02"), d.getPoint("P04"), new CriteresRecherche().niveauMax(Niveau.BLEUE));
        assertEquals("Bérangère, Ours, Retour Domaine de l'Arselle", noms(j.getTroncons()));
        assertEquals(22.08, j.getDureeTotale(), E);
    }

    @Test
    @DisplayName("D04 Bérangère, axe principal : sa fermeture coupe 15 points de Roche Béranger")
    void d04() {
        DomaineSkiable d = cham();
        AnalyseAccessibilite a = new AnalyseAccessibilite(new GrapheDomaine(d));
        assertTrue(a.analyser(d.getPoint("P01")).getInaccessibles().isEmpty());
        assertTrue(a.analyser(d.getPoint("P01")).getPieges().isEmpty());
        fermer(d, "R06");
        RapportAccessibilite r = a.analyser(d.getPoint("P02"));
        assertEquals(15, r.getInaccessibles().size());
        assertTrue(r.getInaccessibles().contains(d.getPoint("P05")));
    }

    @Test
    @DisplayName("D05 Parcours de glisse de 2 h : programmation dynamique")
    void d05() {
        DomaineSkiable d = cham();
        RechercheParcours rp = parcours(d);
        ParcoursGlisse p = rp.rechercher(d.getPoint("P01"), CriteresRecherche.aucun(), 120, true);
        assertEquals(ParcoursGlisse.Methode.PROGRAMMATION_DYNAMIQUE, p.getMethode());
        assertEquals(84.80, p.getTempsDescente(), E);
        assertTrue(p.getDureeTotale() <= 120);
        assertSame(d.getPoint("P01"), p.getArrivee());
        assertEquals(63.10, rp.rechercher(d.getPoint("P01"), CriteresRecherche.aucun(), 90, true).getTempsDescente(), E);
    }

    @Test
    @DisplayName("D06 Capacité : Gaboureaux et Perche saturés, flot vers la Croix")
    void d06() {
        DomaineSkiable d = cham();
        AnalyseCapacite a = new AnalyseCapacite(new GrapheDomaine(d));
        assertEquals("P01,P02,P03,P14", pts(a.sources()));
        RapportSaturation r = a.analyser("Chamrousse", d.getAffluence());
        assertEquals(1.43, r.getTaux("R02"), E);
        assertEquals(1.43, r.getTaux("R11"), E);
        assertEquals("R02,R11", ids(r.getGoulots()));
        ResultatFlot f = r.getFlots().get(0);
        assertEquals("Croix de Chamrousse", f.getNom());
        assertEquals(4000, f.getValeur(), 1e-6);
        assertEquals("R01,R02", ids(f.getCoupe()));
    }

    @Test
    @DisplayName("D07 Postes de secours : 3 postes existants, Gonzalez et exhaustif")
    void d07() {
        DomaineSkiable d = cham();
        PlacementPostes pp = new PlacementPostes(new Dijkstra(new GrapheDomaine(d)));
        List<Point> ex = d.getPostesSecoursOuverts();
        assertEquals("P01,P02,P05", pts(ex));
        assertEquals(19.70, pp.gonzalez(3, ex).getRayon(), E);
        PlanPostesSecours k4 = pp.gonzalez(4, ex);
        assertEquals("P04", k4.getPostes().get(3).getId());
        assertEquals(11.30, k4.getRayon(), E);
        PlanPostesSecours opt = pp.exhaustif(4);
        assertEquals(8.27, opt.getRayon(), E);
        assertTrue(opt.getRayon() <= k4.getRayon());
    }

    @Test
    @DisplayName("D08 Console sur Chamrousse")
    void d08() {
        String s = console(dossierTemporaire(), "chamrousse.txt", "2", "P01", "P14", "n", "0");
        assertTrue(s.contains("Domaine « Chamrousse » chargé : 25 points, 42 tronçons de piste, 14 remontées."));
        assertTrue(s.contains("Total : 17,8 min, 5 000 m"));
    }
}
