package snowride;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.donnees.ChargeurDomaine;
import snowride.modele.*;
import snowride.recherche.*;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Outils.*;

/**
 * Tests d'intégration I01 à I06 et tests fonctionnels F01 à F15 : la console est pilotée par des saisies
 * écrites à l'avance, et on vérifie ce qui est affiché à l'écran.
 */
@DisplayName("I et F - Intégration et tests fonctionnels (console)")
class TestsConsole {
    private static final String COLLET = "collet_allevard.txt", MINI = "mini_exemple.txt";
    private static final String[] CONNEXION = {"6", "pisteur1", "neige2026"};

    private static String[] avec(String[] debut, String... fin) {
        String[] r = new String[debut.length + fin.length];
        System.arraycopy(debut, 0, r, 0, debut.length);
        System.arraycopy(fin, 0, r, debut.length, fin.length);
        return r;
    }

    private static void contient(String sortie, String... textes) {
        for (String t : textes) assertTrue(sortie.contains(t), "texte attendu absent de l'écran : « " + t + " »");
    }

    @Test
    @DisplayName("I01 Du fichier à l'itinéraire")
    void i01() throws Exception {
        DomaineSkiable d = new ChargeurDomaine().charger(D + COLLET);
        Itineraire i = new RechercheItineraire(new Dijkstra(new GrapheDomaine(d))).plusRapide(d.getPoint("P01"), d.getPoint("P14"), CriteresRecherche.aucun());
        assertEquals(5, i.getTroncons().size());
        assertEquals(41.75, i.getDureeTotale(), 0.005);
    }

    @Test
    @DisplayName("I02 Contrôleur et vue console : P01 -> P14")
    void i02() {
        String s = console(dossierTemporaire(), COLLET, "2", "P01", "P14", "n", "0");
        contient(s, "Tufs", "Gentiane", "Grand Collet", "Bergeries", "Grand Paul", "Total : 41,8 min, 5 785 m");
    }

    @Test
    @DisplayName("I03 Fermeture vue par l'usager sans redémarrer")
    void i03() {
        String s = console(dossierTemporaire(), COLLET, avec(CONNEXION, "1", "R05", "2", "0", "2", "P01", "P14", "n", "0"));
        contient(s, "Grand Collet : OUVERT -> FERME", "Claran", "Total : 49,1 min");
    }

    @Test
    @DisplayName("I04 État conservé entre deux lancements")
    void i04() {
        Path dir = dossierTemporaire();
        console(dir, COLLET, avec(CONNEXION, "1", "R05", "2", "0", "0"));
        String s = console(dir, COLLET, "2", "P01", "P14", "n", "0");
        contient(s, "État sauvegardé appliqué", "Total : 49,1 min");
    }

    @Test
    @DisplayName("I05 Erreur de fichier jusqu'à l'écran")
    void i05() {
        String s = console(dossierTemporaire(), "erreurs/e04_piste_qui_monte.txt", "");
        contient(s, "ligne 28 : la piste T4 monte", "Autre fichier de domaine");
    }

    @Test
    @DisplayName("I06 Capacité intégrée au reste (R05 fermé ne reçoit aucune charge)")
    void i06() {
        DomaineSkiable d = collet();
        fermer(d, "R05");
        RapportSaturation r = new AnalyseCapacite(new GrapheDomaine(d)).analyser("R05 fermé", d.getAffluence());
        assertEquals(0, r.getCharge("R05"), 1e-12);
    }

    @Test
    @DisplayName("F01 UC1 Consulter avec filtre")
    void f01() {
        String s = console(dossierTemporaire(), COLLET, "1", "3", "PRE", "1", "2", "MAL", "noire", "0");
        contient(s, "R08  Pré-Rond", "R09  Marmotte", "R10  Marmottons", "Aucun résultat.");
    }

    @Test
    @DisplayName("F02 UC1 Saisie invalide dans le menu")
    void f02() {
        String s = console(dossierTemporaire(), COLLET, "a", "99", "0");
        contient(s, "« a » n'est pas un nombre entier", "choisissez un nombre entre 0 et 6", "Au revoir.");
    }

    @Test
    @DisplayName("F03 UC2 Itinéraire, scénario nominal")
    void f03() {
        String s = console(dossierTemporaire(), COLLET, "2", "P01", "P14", "n", "0");
        contient(s, "piste verte", "piste rouge", "Total : 41,8 min, 5 785 m");
    }

    @Test
    @DisplayName("F04 UC2 Départ = arrivée")
    void f04() {
        String s = console(dossierTemporaire(), COLLET, "2", "P04", "P04", "P01", "n", "0");
        contient(s, "l'arrivée est le point de départ", "Chemin des dames");
    }

    @Test
    @DisplayName("F05 UC2 et UC4 Aucun itinéraire, relance sans critères")
    void f05() {
        String s = console(dossierTemporaire(), COLLET, "2", "P01", "P09", "o", "1", "bleue", "", "", "", "o", "0");
        contient(s, "Aucun itinéraire", "Explication", "La Combe", "Total : 28,9 min");
    }

    @Test
    @DisplayName("F06 UC3 Parcours de glisse")
    void f06() {
        String s = console(dossierTemporaire(), MINI, "3", "FN", "45", "o", "n", "0");
        contient(s, "4 descente(s)", "600 m de dénivelé descendu", "temps de descente : 28,0 min");
    }

    @Test
    @DisplayName("F07 UC3 Retour impossible, parcours sans retour proposé")
    void f07() {
        String s = console(dossierTemporaire(), MINI, avec(CONNEXION, "1", "R1", "2", "6", "3", "A", "45", "o", "n", "o", "0"));
        contient(s, "Aucun parcours ne permet de revenir", "Durée totale : 40,0 min, temps de descente : 30,0 min");
    }

    @Test
    @DisplayName("F08 UC3 Durée invalide")
    void f08() {
        String s = console(dossierTemporaire(), MINI, "3", "FN", "-10", "abc", "45", "o", "n", "0");
        contient(s, "la valeur doit être strictement positive", "« abc » n'est pas un nombre", "4 descente(s)");
    }

    @Test
    @DisplayName("F09 UC4 Critères impossibles (vertes uniquement)")
    void f09() {
        String s = console(dossierTemporaire(), COLLET, "2", "P01", "P09", "o", "1", "verte", "", "", "", "n", "0");
        contient(s, "Aucun itinéraire", "passent par une piste plus difficile que verte");
    }

    @Test
    @DisplayName("F10 UC5 Multicritère, puis poids nuls refusés")
    void f10() {
        String s = console(dossierTemporaire(), COLLET, "4", "P01", "P14", "1", "4", "P01", "P14", "2", "0", "0", "0", "0");
        contient(s, "profil prudent", "La Croix", "profil refusé : tous les poids sont nuls", "Total : 41,8 min");
    }

    @Test
    @DisplayName("F11 UC6 Ouvrir ou fermer, visible dans la consultation")
    void f11() {
        String s = console(dossierTemporaire(), COLLET, avec(CONNEXION, "1", "R05", "2", "6", "1", "3", "SUP", "0"));
        assertTrue(s.lines().anyMatch(l -> l.startsWith("R05") && l.contains("fermée")));
        assertTrue(console(dossierTemporaire(), COLLET, "0").contains("6. Connexion gestionnaire"));
    }

    @Test
    @DisplayName("F12 UC7 Accessibilité après fermeture de R05")
    void f12() {
        String s = console(dossierTemporaire(), COLLET, avec(CONNEXION, "1", "R05", "2", "2", "P01", "0", "0"));
        contient(s, "(P06)", "(P09)", "(P10)", "(P11)", "(P12)", "on ne peut pas revenir) : aucun");
    }

    @Test
    @DisplayName("F13 UC8 Postes de secours (k = 3, 0 et 20)")
    void f13() {
        String s = console(dossierTemporaire(), COLLET, avec(CONNEXION, "3", "3", "3", "0", "3", "20", "0", "0"));
        contient(s, "P11", "Rayon : 7,3 min", "il faut au moins 2 poste(s)", "Rayon : 0,0 min");
    }

    @Test
    @DisplayName("F14 UC9 Charger un domaine (valide, inexistant, faux)")
    void f14() {
        String s = console(dossierTemporaire(), COLLET, "5", D + "fermetures.txt", "5", "absent.txt", "5", D + "erreurs/e04_piste_qui_monte.txt", "0");
        contient(s, "Domaine « Domaine test fermetures » chargé", "fichier introuvable", "ligne 28 : la piste T4 monte");
    }

    @Test
    @DisplayName("F15 Capacité : indicateurs puis doublement du Grand Collet")
    void f15() {
        String s = console(dossierTemporaire(), COLLET, avec(CONNEXION, "4", "", "3", "R05", "0", "0", "0"));
        contient(s, "107 %", "Remontées saturées : Grand Collet", "54 %", "Flot maximal vers Pré-Rond : 3 600 pers/h", "Le domaine chargé n'a pas été modifié.");
    }
}
