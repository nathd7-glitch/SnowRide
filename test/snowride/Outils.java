package snowride;

import snowride.algo.*;
import snowride.controleur.Controleur;
import snowride.donnees.ChargeurDomaine;
import snowride.donnees.DonneesInvalidesException;
import snowride.modele.*;
import snowride.vue.VueConsole;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Outils communs aux classes de tests : chargement des jeux de données et exécution scriptée de la console. */
public final class Outils {
    private Outils() { }

    /** Dossier des jeux de données (le dossier de travail est la racine du projet). */
    public static final String D = "donnees/";

    /**
     * @param fichier nom du fichier dans donnees/
     * @return le domaine chargé
     */
    public static DomaineSkiable charger(String fichier) {
        try {
            return new ChargeurDomaine().charger(D + fichier);
        } catch (DonneesInvalidesException e) {
            throw new AssertionError("chargement de " + fichier + " impossible : " + e.getMessage(), e);
        }
    }

    /** @return mini_exemple.txt */
    public static DomaineSkiable mini() { return charger("mini_exemple.txt"); }

    /** @return collet_allevard.txt */
    public static DomaineSkiable collet() { return charger("collet_allevard.txt"); }

    /** @return fermetures.txt */
    public static DomaineSkiable fermetures() { return charger("fermetures.txt"); }

    /**
     * @param d domaine
     * @param ids équipements à fermer
     */
    public static void fermer(DomaineSkiable d, String... ids) {
        for (String id : ids) d.changerEtat(id, Etat.FERME, null);
    }

    /**
     * @param d domaine
     * @return recherche d'itinéraires sur ce domaine
     */
    public static RechercheItineraire recherche(DomaineSkiable d) { return new RechercheItineraire(new Dijkstra(new GrapheDomaine(d))); }

    /**
     * @param d domaine
     * @return recherche de parcours sur ce domaine
     */
    public static RechercheParcours parcours(DomaineSkiable d) { return new RechercheParcours(new Dijkstra(new GrapheDomaine(d))); }

    /**
     * @param ts tronçons
     * @return identifiants séparés par des virgules
     */
    public static String ids(List<? extends Troncon> ts) {
        List<String> l = new ArrayList<>();
        for (Troncon t : ts) l.add(t.getId());
        return String.join(",", l);
    }

    /**
     * @param ts tronçons
     * @return noms séparés par des virgules
     */
    public static String noms(List<? extends Troncon> ts) {
        List<String> l = new ArrayList<>();
        for (Troncon t : ts) l.add(t.getNom());
        return String.join(", ", l);
    }

    /**
     * @param ps points
     * @return identifiants séparés par des virgules
     */
    public static String pts(List<Point> ps) {
        List<String> l = new ArrayList<>();
        for (Point p : ps) l.add(p.getId());
        return String.join(",", l);
    }

    /**
     * Exécute la console avec des saisies écrites à l'avance et renvoie tout ce qui a été affiché.
     * @param sauvegardes dossier des fichiers d'état (temporaire pour ne pas toucher au vrai)
     * @param fichier fichier du domaine
     * @param saisies lignes tapées par l'usager
     * @return la sortie de la console
     */
    public static String console(Path sauvegardes, String fichier, String... saisies) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String in = String.join("\n", saisies) + "\n";
        VueConsole v = new VueConsole(new ByteArrayInputStream(in.getBytes(StandardCharsets.UTF_8)), new PrintStream(out, true, StandardCharsets.UTF_8));
        new Controleur(v, D + "gestionnaires.txt", sauvegardes.toString()).demarrer(D + fichier);
        return out.toString(StandardCharsets.UTF_8);
    }

    /** @return un dossier temporaire vide */
    public static Path dossierTemporaire() {
        try {
            return Files.createTempDirectory("snowride");
        } catch (IOException e) {
            throw new AssertionError(e);
        }
    }
}
