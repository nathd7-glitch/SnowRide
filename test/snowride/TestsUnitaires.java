package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.modele.*;
import snowride.recherche.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests unitaires U01 à U15 du plan de tests (livrable 4). */
@DisplayName("U - Tests unitaires")
class TestsUnitaires {
    private static final double E = 0.005;

    @Test
    @DisplayName("U01 Durée d'une piste = longueur / vitesse du niveau")
    void u01() {
        DomaineSkiable d = mini();
        assertEquals(9.00, ((Troncon) d.getEquipement("T3")).getDuree(), E);
        assertEquals(3.00, ((Troncon) d.getEquipement("T4")).getDuree(), E);
    }

    @Test
    @DisplayName("U02 Durée d'une remontée = longueur / vitesse + attente")
    void u02() {
        DomaineSkiable d = mini();
        assertEquals(8.00, ((Troncon) d.getEquipement("R1")).getDuree(), E);
        assertEquals(5.00, ((Troncon) d.getEquipement("R2")).getDuree(), E);
    }

    @Test
    @DisplayName("U03 Dénivelé et sens d'un tronçon")
    void u03() {
        DomaineSkiable d = mini();
        Troncon t1 = (Troncon) d.getEquipement("T1"), r1 = (Troncon) d.getEquipement("R1");
        assertEquals(200, t1.getDenivele());
        assertTrue(t1.estDescente());
        assertFalse(r1.estDescente());
    }

    @Test
    @DisplayName("U04 Changement d'état d'un équipement")
    void u04() {
        Equipement r2 = mini().getEquipement("R2");
        assertTrue(r2.estOuvert());
        assertNull(r2.getDerniereMaj());
        r2.setEtat(Etat.FERME);
        assertFalse(r2.estOuvert());
        assertNotNull(r2.getDerniereMaj());
    }

    @Test
    @DisplayName("U05 Listes d'arcs remplies à l'ajout d'un tronçon")
    void u05() {
        DomaineSkiable d = mini();
        assertEquals("T1,T2", ids(d.getPoint("A").getSortants()));
        assertEquals("T1,T2,T4", ids(d.getPoint("B").getEntrants()));
        assertEquals("T3", ids(d.getPoint("FN").getEntrants()));
    }

    @Test
    @DisplayName("U06 Recherche d'un point par identifiant")
    void u06() {
        DomaineSkiable d = mini();
        assertEquals("A", d.getPoint("A").getId());
        assertNull(d.getPoint("P99"));
    }

    @Test
    @DisplayName("U07 Modification horodatée")
    void u07() {
        DomaineSkiable d = mini();
        Gestionnaire g = new Gestionnaire("pisteur1", Gestionnaire.empreinte("neige2026"), "Responsable des pistes");
        LocalDateTime avant = LocalDateTime.now();
        Modification m = d.changerEtat("R1", Etat.FERME, g);
        assertEquals(Etat.OUVERT, m.getAncienEtat());
        assertEquals(Etat.FERME, m.getNouvelEtat());
        assertSame(g, m.getAuteur());
        assertTrue(Duration.between(avant, m.getDateHeure()).abs().getSeconds() < 5);
        assertFalse(d.getEquipement("R1").estOuvert());
        assertEquals(1, d.getHistorique().size());
    }

    @Test
    @DisplayName("U08 Changement vers le même état")
    void u08() {
        DomaineSkiable d = mini();
        assertNull(d.changerEtat("R1", Etat.OUVERT, null));
        assertEquals(0, d.getHistorique().size());
    }

    @Test
    @DisplayName("U09 Vérification du mot de passe (empreintes SHA-256)")
    void u09() {
        Gestionnaire g = new Gestionnaire("pisteur1", "a2b998ad63cef40a3a03e703f9174ff37dd2453b4aa18793bf55c0746ac7a205", "Responsable des pistes");
        assertTrue(g.verifier("neige2026"));
        assertFalse(g.verifier("Neige2026"));
        assertFalse(g.verifier(""));
    }

    @Test
    @DisplayName("U10 Indices des points")
    void u10() {
        DomaineSkiable d = mini();
        assertEquals(0, d.getPoint("FN").getIndice());
        assertEquals(1, d.getPoint("A").getIndice());
        assertEquals(2, d.getPoint("B").getIndice());
        assertEquals(3, d.getPoint("C").getIndice());
    }

    @Test
    @DisplayName("U11 Critères d'exclusion")
    void u11() {
        DomaineSkiable d = mini();
        CriteresRecherche c = new CriteresRecherche().niveauMax(Niveau.BLEUE).eviter(TypeRemontee.TELESKI);
        assertTrue(c.accepte((Troncon) d.getEquipement("T1")));
        assertFalse(c.accepte((Troncon) d.getEquipement("T2")));
        assertFalse(c.accepte((Troncon) d.getEquipement("T4")));
        assertTrue(c.accepte((Troncon) d.getEquipement("R1")));
        assertFalse(c.accepte((Troncon) d.getEquipement("R2")));
    }

    @Test
    @DisplayName("U12 Totaux d'un itinéraire")
    void u12() {
        DomaineSkiable d = mini();
        Itineraire i = new Itineraire(d.getPoint("FN"), d.getPoint("B"), List.of((Troncon) d.getEquipement("R2"), (Troncon) d.getEquipement("T4")));
        assertEquals(8.00, i.getDureeTotale(), E);
        assertEquals(1600, i.getLongueurTotale(), E);
        assertEquals(1, i.getNbRemontees());
        assertFalse(i.estVide());
        Itineraire v = new Itineraire(d.getPoint("FN"), d.getPoint("FN"), List.of());
        assertEquals(0, v.getDureeTotale(), E);
        assertTrue(v.estVide());
    }

    @Test
    @DisplayName("U13 Reconstruction du chemin")
    void u13() {
        DomaineSkiable d = mini();
        ResultatDijkstra r = new Dijkstra(new GrapheDomaine(d)).calculer(d.getPoint("FN"), null, GrapheDomaine.ouverts(), Troncon::getDuree, Sens.DIRECT);
        assertEquals("R2,T4", ids(r.chemin(d.getPoint("B"))));
        assertTrue(r.chemin(d.getPoint("FN")).isEmpty());
        assertTrue(r.estAtteignable(d.getPoint("B")));
    }

    @Test
    @DisplayName("U14 Arcs donnés par GrapheDomaine")
    void u14() {
        DomaineSkiable d = mini();
        GrapheDomaine g = new GrapheDomaine(d);
        assertEquals("T1,T2", ids(g.arcs(d.getPoint("A"), GrapheDomaine.ouverts(), Sens.DIRECT)));
        assertEquals("T1,T2,T4", ids(g.arcs(d.getPoint("B"), GrapheDomaine.ouverts(), Sens.INVERSE)));
        assertEquals(4, g.arcs(d.getPoint("B"), GrapheDomaine.ouverts(), Sens.NON_ORIENTE).size());
        fermer(d, "T2");
        assertEquals("T1", ids(g.arcs(d.getPoint("A"), GrapheDomaine.ouverts(), Sens.DIRECT)));
    }

    @Test
    @DisplayName("U15 Coût multicritère strictement positif")
    void u15() {
        DomaineSkiable d = collet();
        double max = d.getTroncons().stream().mapToDouble(Troncon::getDuree).max().orElseThrow();
        ProfilMulticritere rapide = ProfilMulticritere.rapide(), prudent = ProfilMulticritere.prudent();
        rapide.normaliser(d.getTroncons());
        prudent.normaliser(d.getTroncons());
        for (Troncon t : d.getTroncons()) {
            assertTrue(rapide.cout(t) > 0, t.getId());
            assertTrue(prudent.cout(t) > 0, t.getId());
            assertEquals(t.getDuree() / max, rapide.cout(t), 1e-12);
        }
    }
}
