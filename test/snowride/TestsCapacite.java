package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.modele.*;
import snowride.recherche.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests du nouveau besoin « capacité des remontées » K01 à K06. */
@DisplayName("K - Capacité des remontées")
class TestsCapacite {

    private static List<Point> secteur(DomaineSkiable d, String id) {
        List<Point> l = new ArrayList<>();
        for (Point p : d.getPoints()) if (p.getSecteur().getId().equals(id)) l.add(p);
        return l;
    }

    @Test
    @DisplayName("K01 Flot maximal et goulot vers Pré-Rond")
    void k01() {
        DomaineSkiable d = collet();
        AnalyseCapacite a = new AnalyseCapacite(new GrapheDomaine(d));
        ResultatFlot f = a.fluxMax("Pré-Rond", a.sources(), secteur(d, "PRE"));
        assertEquals(1800, f.getValeur(), 1e-6);
        assertEquals("R05", ids(f.getCoupe()));
    }

    @Test
    @DisplayName("K02 Coupe à plusieurs remontées")
    void k02() {
        DomaineSkiable d = collet();
        AnalyseCapacite a = new AnalyseCapacite(new GrapheDomaine(d));
        ResultatFlot f = a.fluxMax("Fontaineterre", a.sources(), secteur(d, "FON"));
        assertEquals(4200, f.getValeur(), 1e-6);
        assertEquals("R04,R05", ids(f.getCoupe()));
        ResultatFlot c = a.fluxMax("Sommet de Claran", a.sources(), List.of(d.getPoint("P05")));
        assertEquals(2400, c.getValeur(), 1e-6);
        assertEquals("R04", ids(c.getCoupe()));
    }

    @Test
    @DisplayName("K03 Taux d'utilisation (affluence 3 000)")
    void k03() {
        DomaineSkiable d = collet();
        RapportSaturation r = new AnalyseCapacite(new GrapheDomaine(d)).analyser("actuel", d.getAffluence());
        assertEquals(1.07, r.getTaux("R05"), 0.005);
        assertEquals(0.78, r.getTaux("R01"), 0.005);
        assertEquals(0.12, r.getTaux("R06"), 0.005);
        assertEquals(r.getTaux("R06"), r.getTaux("R07"), 1e-9);
        assertEquals("R05", r.getTaux().keySet().iterator().next().getId());
        assertEquals("R05", ids(r.getGoulots()));
    }

    @Test
    @DisplayName("K04 Stratégies d'amélioration S1, S2, S3")
    void k04() {
        DomaineSkiable d = collet();
        Strategie[] s = {Strategie.augmenterDebit("R05", 2400), Strategie.remplacer("R05", 2800, 5.0, 2), Strategie.doubler("R05")};
        double[] taux = {0.80, 0.69, 0.54};
        double[] flot = {2400, 2800, 3600};
        for (int i = 0; i < 3; i++) {
            RapportSaturation r = AnalyseCapacite.evaluer(d, s[i], d.getAffluence());
            assertEquals(taux[i], r.getTaux("R05"), 0.005, s[i].getNom());
            assertEquals(flot[i], r.getFlots().stream().filter(f -> f.getNom().equals("Pré-Rond")).findFirst().orElseThrow().getValeur(), 1e-6);
        }
    }

    @Test
    @DisplayName("K05 Flot sur les petits domaines")
    void k05() {
        DomaineSkiable f = fermetures();
        AnalyseCapacite a = new AnalyseCapacite(new GrapheDomaine(f));
        ResultatFlot r = a.fluxMax("Z", List.of(f.getPoint("FN")), List.of(f.getPoint("Z")));
        assertEquals(1500, r.getValeur(), 1e-6);
        assertEquals("R2", ids(r.getCoupe()));
        DomaineSkiable m = mini();
        assertEquals(2900, new AnalyseCapacite(new GrapheDomaine(m)).fluxMax("B", List.of(m.getPoint("FN")), List.of(m.getPoint("B"))).getValeur(), 1e-6);
    }

    @Test
    @DisplayName("K06 Stratégie sans modifier le domaine chargé")
    void k06() {
        DomaineSkiable d = collet();
        AnalyseCapacite.evaluer(d, Strategie.doubler("R05"), d.getAffluence());
        AnalyseCapacite.evaluer(d, Strategie.augmenterDebit("R05", 2400), d.getAffluence());
        assertEquals(11, d.getRemontees().size());
        assertEquals(1800, ((Remontee) d.getEquipement("R05")).getDebit());
        assertNull(d.getEquipement("R05bis"));
    }
}
