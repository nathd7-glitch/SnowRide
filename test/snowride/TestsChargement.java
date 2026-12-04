package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.*;
import snowride.modele.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/** Tests de chargement C01 à C21 du plan de tests. */
@DisplayName("C - Chargement des fichiers")
class TestsChargement {
    private static final double E = 0.005;

    private static DonneesInvalidesException erreur(String fichier) {
        return assertThrows(DonneesInvalidesException.class, () -> new ChargeurDomaine().charger(D + "erreurs/" + fichier));
    }

    @Test
    @DisplayName("C01 Chargement correct du petit domaine")
    void c01() {
        DomaineSkiable d = mini();
        assertEquals(4, d.getNbPoints());
        assertEquals(4, d.getPistes().size());
        assertEquals(2, d.getRemontees().size());
        assertEquals(1, d.getServices().size());
        assertEquals(1, d.getBornes().size());
    }

    @Test
    @DisplayName("C02 Chargement du domaine de fermetures")
    void c02() {
        DomaineSkiable d = fermetures();
        assertEquals(5, d.getNbPoints());
        assertEquals(6, d.getPistes().size());
        assertEquals(4, d.getRemontees().size());
    }

    @Test
    @DisplayName("C03 Chargement du domaine réel")
    void c03() {
        DomaineSkiable d = collet();
        assertEquals(14, d.getNbPoints());
        assertEquals(28, d.getPistes().size());
        assertEquals(11, d.getRemontees().size());
        assertEquals(4, d.getSecteurs().size());
        assertEquals(6, d.getServices().size());
        assertEquals(3, d.getBornes().size());
        assertEquals(3000, d.getAffluence(), E);
    }

    @Test
    @DisplayName("C04 Durées calculées au chargement")
    void c04() {
        DomaineSkiable d = collet();
        assertEquals(6.20, ((Troncon) d.getEquipement("T08")).getDuree(), E);
        assertEquals(3.50, ((Troncon) d.getEquipement("T01")).getDuree(), E);
        assertEquals(7.67, ((Troncon) d.getEquipement("R04")).getDuree(), E);
        // 705 / 2 / 60 + 3 = 8,875 min : le plan donne la valeur arrondie 8,88, d'où la tolérance de 0,006
        assertEquals(8.88, ((Troncon) d.getEquipement("R05")).getDuree(), 0.006);
        assertEquals(4.12, ((Troncon) d.getEquipement("R03")).getDuree(), E);
    }

    @Test
    @DisplayName("C05 Section obligatoire absente")
    void c05() {
        DonneesInvalidesException e = erreur("e01_section_points_manquante.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals("section [POINTS] manquante", e.getMessage());
    }

    @Test
    @DisplayName("C06 Point inconnu")
    void c06() {
        DonneesInvalidesException e = erreur("e02_point_inconnu.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(27, e.getLigne());
        assertTrue(e.getMessage().contains("point P99 inconnu"), e.getMessage());
    }

    @Test
    @DisplayName("C07 Identifiant en double")
    void c07() {
        DonneesInvalidesException e = erreur("e03_identifiant_en_double.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(26, e.getLigne());
        assertTrue(e.getMessage().contains("identifiant T1 en double"), e.getMessage());
    }

    @Test
    @DisplayName("C08 Piste qui monte")
    void c08() {
        DonneesInvalidesException e = erreur("e04_piste_qui_monte.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(28, e.getLigne());
        assertTrue(e.getMessage().contains("la piste T4 monte (1600 m -> 1650 m)"), e.getMessage());
    }

    @Test
    @DisplayName("C09 Niveau inconnu")
    void c09() {
        DonneesInvalidesException e = erreur("e05_niveau_inconnu.txt");
        assertTrue(e instanceof FormatFichierException);
        assertEquals(28, e.getLigne());
        assertTrue(e.getMessage().contains("niveau « VIOLETTE » inconnu"), e.getMessage());
    }

    @Test
    @DisplayName("C10 Longueur négative")
    void c10() {
        DonneesInvalidesException e = erreur("e06_longueur_negative.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(26, e.getLigne());
        assertTrue(e.getMessage().contains("longueur doit être strictement positif"), e.getMessage());
    }

    @Test
    @DisplayName("C11 Remontée qui descend")
    void c11() {
        DonneesInvalidesException e = erreur("e07_remontee_qui_descend.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(33, e.getLigne());
        assertTrue(e.getMessage().contains("la remontée R2 descend"), e.getMessage());
    }

    @Test
    @DisplayName("C12 Champs manquants")
    void c12() {
        DonneesInvalidesException e = erreur("e08_champs_manquants.txt");
        assertTrue(e instanceof FormatFichierException);
        assertEquals(25, e.getLigne());
        assertTrue(e.getMessage().contains("6 champs au lieu de 8 dans [PISTES]"), e.getMessage());
    }

    @Test
    @DisplayName("C13 Nombre illisible")
    void c13() {
        DonneesInvalidesException e = erreur("e09_nombre_illisible.txt");
        assertTrue(e instanceof FormatFichierException);
        assertEquals(32, e.getLigne());
        assertTrue(e.getMessage().contains("vitesse « deux » n'est pas un nombre"), e.getMessage());
    }

    @Test
    @DisplayName("C14 Débit nul")
    void c14() {
        DonneesInvalidesException e = erreur("e10_debit_nul.txt");
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals(33, e.getLigne());
        assertTrue(e.getMessage().contains("débit doit être strictement positif"), e.getMessage());
    }

    @Test
    @DisplayName("C15 Fichier introuvable")
    void c15() {
        DonneesInvalidesException e = assertThrows(DonneesInvalidesException.class, () -> new ChargeurDomaine().charger("absent.txt"));
        assertTrue(e.getMessage().contains("fichier introuvable"));
    }

    @Test
    @DisplayName("C16 Fichier vide")
    void c16() throws Exception {
        Path vide = Files.createTempFile("vide", ".txt");
        DonneesInvalidesException e = assertThrows(DonneesInvalidesException.class, () -> new ChargeurDomaine().charger(vide.toString()));
        assertTrue(e instanceof IncoherenceDonneesException);
        assertEquals("section [DOMAINE] manquante", e.getMessage());
    }

    @Test
    @DisplayName("C17 Avertissement non bloquant")
    void c17() throws Exception {
        ChargeurDomaine ch = new ChargeurDomaine();
        DomaineSkiable d = ch.charger(D + "tests/mini_sans_T3.txt");
        assertEquals(3, d.getPistes().size());
        assertTrue(ch.getAvertissements().contains("B n'a aucun arc sortant"), ch.getAvertissements().toString());
    }

    @Test
    @DisplayName("C18 Application d'un état sauvegardé")
    void c18() throws Exception {
        DomaineSkiable d = collet();
        List<String> a = new SauvegardeEtat().appliquer(d, D + "etat_collet_allevard.txt");
        assertTrue(a.isEmpty());
        for (Equipement e : d.getEquipements())
            assertEquals(e.getId().equals("R05") || e.getId().equals("T21") ? Etat.FERME : Etat.OUVERT, e.getEtat(), e.getId());
        Path f = Files.createTempFile("etat", ".txt");
        Files.writeString(f, "R05;FERME;2026-12-19 08:30;pisteur1\nR99;FERME;2026-12-19 08:31;pisteur1\n");
        DomaineSkiable d2 = collet();
        List<String> a2 = new SauvegardeEtat().appliquer(d2, f.toString());
        assertEquals(1, a2.size());
        assertTrue(a2.get(0).contains("R99"));
        assertFalse(d2.getEquipement("R05").estOuvert());
    }

    @Test
    @DisplayName("C19 Sauvegarde puis rechargement")
    void c19() throws Exception {
        byte[] avant = Files.readAllBytes(Path.of(D + "collet_allevard.txt"));
        DomaineSkiable d = collet();
        fermer(d, "R05");
        Path f = Files.createTempFile("etat", ".txt");
        new SauvegardeEtat().enregistrer(d, f.toString());
        DomaineSkiable d2 = collet();
        new SauvegardeEtat().appliquer(d2, f.toString());
        assertFalse(d2.getEquipement("R05").estOuvert());
        assertEquals(1, Files.readAllLines(f).stream().filter(l -> !l.startsWith("#")).count());
        assertTrue(java.util.Arrays.equals(avant, Files.readAllBytes(Path.of(D + "collet_allevard.txt"))));
    }

    @Test
    @DisplayName("C20 Connexion des gestionnaires")
    void c20() throws Exception {
        Authentification a = new Authentification();
        a.charger(D + "gestionnaires.txt");
        assertEquals("pisteur1", a.connecter("pisteur1", "neige2026").getIdentifiant());
        assertEquals("secours1", a.connecter("secours1", "secours2026").getIdentifiant());
        assertNull(a.connecter("pisteur1", "mauvais"));
        assertNull(a.connecter("inconnu", "neige2026"));
    }

    @Test
    @DisplayName("C21 Fichier souple (espaces, lignes vides, commentaires)")
    void c21() throws Exception {
        DomaineSkiable s = new ChargeurDomaine().charger(D + "tests/mini_souple.txt"), m = mini();
        assertEquals(m.getNbPoints(), s.getNbPoints());
        assertEquals(m.getTroncons().size(), s.getTroncons().size());
        for (Troncon t : m.getTroncons()) assertEquals(t.getDuree(), ((Troncon) s.getEquipement(t.getId())).getDuree(), 1e-9);
        assertTrue(Files.readString(Path.of(D + "tests/mini_souple.txt"), StandardCharsets.UTF_8).contains(" ; "));
    }
}
