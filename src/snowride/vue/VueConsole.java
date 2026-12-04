package snowride.vue;

import snowride.modele.*;
import snowride.recherche.*;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Vue en mode console. Les flux d'entrée et de sortie sont paramétrables pour les tests d'intégration. */
public class VueConsole implements Vue {
    private final Scanner scanner;
    private final PrintStream out;

    /** Vue sur le clavier et l'écran. */
    public VueConsole() {
        this(System.in, new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
    }

    /**
     * Crée une vue console.
     * @param in flux d'entrée (clavier ou texte préparé pour un test)
     * @param out flux de sortie
     */
    public VueConsole(InputStream in, PrintStream out) {
        this.scanner = new Scanner(in, "UTF-8");
        this.out = out;
    }

    private String ligne() {
        if (!scanner.hasNextLine()) throw new NoSuchElementException("fin des saisies");
        return scanner.nextLine().strip();
    }

    @Override
    public void afficherTitre(String titre) {
        out.println();
        out.println("=== " + titre + " ===");
    }

    @Override
    public void afficherMenu(String titre, List<String> options, String option0) {
        afficherTitre(titre);
        for (int i = 0; i < options.size(); i++) out.println("  " + (i + 1) + ". " + options.get(i));
        out.println("  0. " + option0);
    }

    @Override
    public int lireEntier(String question, int min, int max) {
        while (true) {
            out.print(question + " : ");
            String s = ligne();
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
                afficherErreur("choisissez un nombre entre " + min + " et " + max);
            } catch (NumberFormatException e) {
                afficherErreur("« " + s + " » n'est pas un nombre entier");
            }
        }
    }

    @Override
    public double lireReelPositif(String question, double defaut) {
        while (true) {
            out.print(question + " : ");
            String s = ligne();
            if (s.isEmpty() && defaut >= 0) return defaut;
            try {
                double v = Double.parseDouble(s.replace(',', '.'));
                if (v > 0) return v;
                afficherErreur("la valeur doit être strictement positive");
            } catch (NumberFormatException e) {
                afficherErreur("« " + s + " » n'est pas un nombre");
            }
        }
    }

    @Override
    public String lireTexte(String question) {
        out.print(question + " : ");
        return ligne();
    }

    @Override
    public boolean lireOuiNon(String question) {
        while (true) {
            out.print(question + " (o/n) : ");
            String s = ligne().toLowerCase(Locale.ROOT);
            if (s.equals("o") || s.equals("oui")) return true;
            if (s.equals("n") || s.equals("non")) return false;
            afficherErreur("répondez o ou n");
        }
    }

    @Override
    public void afficherMessage(String message) { out.println(message); }

    @Override
    public void afficherErreur(String message) { out.println("Erreur : " + message); }

    @Override
    public void afficherTableau(String[] entetes, List<String[]> lignes) {
        if (lignes.isEmpty()) {
            out.println("Aucun résultat.");
            return;
        }
        int[] l = new int[entetes.length];
        for (int i = 0; i < entetes.length; i++) l[i] = entetes[i].length();
        for (String[] r : lignes) for (int i = 0; i < r.length; i++) l[i] = Math.max(l[i], r[i].length());
        StringBuilder sep = new StringBuilder();
        for (int x : l) sep.append("-".repeat(x)).append("  ");
        out.println(rang(entetes, l));
        out.println(sep.toString().stripTrailing());
        for (String[] r : lignes) out.println(rang(r, l));
    }

    private static String rang(String[] r, int[] l) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < r.length; i++) sb.append(String.format("%-" + l[i] + "s  ", r[i]));
        return sb.toString().stripTrailing();
    }

    private static String detail(Troncon t) {
        if (t instanceof Piste p) return "piste " + p.getNiveau().name().toLowerCase(Locale.ROOT);
        return ((Remontee) t).getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private void etapes(List<Troncon> troncons) {
        List<String[]> l = new ArrayList<>();
        int k = 1;
        for (Troncon t : troncons)
            l.add(new String[]{String.valueOf(k++), t.getNom(), detail(t), t.getOrigine().getNom() + " -> " + t.getDestination().getNom(), Format.min(t.getDuree())});
        afficherTableau(new String[]{"#", "Tronçon", "Type", "De -> à", "Durée"}, l);
    }

    @Override
    public void afficherItineraire(Itineraire i) {
        if (!i.existe()) {
            out.println("Aucun itinéraire de " + i.getDepart().getNom() + " à " + i.getArrivee().getNom() + ".");
            return;
        }
        out.println("Itinéraire " + i.getDepart().getNom() + " -> " + i.getArrivee().getNom()
                + (i.getLibelle().isEmpty() ? "" : " (profil " + i.getLibelle() + ")"));
        if (i.estVide()) {
            out.println("Vous êtes déjà à l'arrivée : 0 min.");
            return;
        }
        etapes(i.getTroncons());
        Niveau n = i.getNiveauMax();
        out.println("Total : " + Format.min(i.getDureeTotale()) + ", " + Format.entier(i.getLongueurTotale()) + " m, "
                + i.getNbRemontees() + " remontée(s), piste la plus difficile : " + (n == null ? "aucune" : n.name().toLowerCase(Locale.ROOT)));
    }

    @Override
    public void afficherParcours(ParcoursGlisse p) {
        out.println("Parcours de glisse depuis " + p.getDepart().getNom() + (p.isRetourAuDepart() ? " avec retour au départ" : " sans retour")
                + switch (p.getMethode()) {
                    case EXPLORATION_COMPLETE -> "";
                    case PROGRAMMATION_DYNAMIQUE -> String.format(Locale.FRANCE, " (programmation dynamique, optimal au pas de %.2f min près)", p.getPas());
                    case GLOUTON -> " (solution approchée, méthode gloutonne)";
                });
        etapes(p.getTroncons());
        out.println("Durée totale : " + Format.min(p.getDureeTotale()) + ", temps de descente : " + Format.min(p.getTempsDescente())
                + ", " + p.getNbDescentes() + " descente(s), " + Format.entier(p.getDeniveleDescendu()) + " m de dénivelé descendu");
    }

    @Override
    public void afficherRapport(RapportAccessibilite r) {
        out.println("Référence : " + r.getReference().getNom());
        out.println("Points inaccessibles : " + (r.getInaccessibles().isEmpty() ? "aucun" : liste(r.getInaccessibles())));
        out.println("Points pièges (on y arrive mais on ne peut pas revenir) : " + (r.getPieges().isEmpty() ? "aucun" : liste(r.getPieges())));
    }

    private static String liste(List<Point> pts) {
        List<String> l = new ArrayList<>();
        for (Point p : pts) l.add(p.getNom() + " (" + p.getId() + ")");
        return String.join(", ", l);
    }

    @Override
    public void afficherPlan(PlanPostesSecours p) {
        List<String[]> l = new ArrayList<>();
        int k = 1;
        for (Point x : p.getPostes()) l.add(new String[]{String.valueOf(k++), x.getId(), x.getNom()});
        afficherTableau(new String[]{"#", "Point", "Nom"}, l);
        out.println("Rayon : " + Format.min(p.getRayon()) + " au plus entre un point et le poste le plus proche (point le plus éloigné : "
                + p.getPlusEloigne().getNom() + ")");
    }

    @Override
    public void afficherSaturation(RapportSaturation r) {
        out.println(r.getTitre() + " - affluence " + Format.entier(r.getAffluence()) + " trajets/h");
        List<String[]> l = new ArrayList<>();
        for (Map.Entry<Remontee, Double> e : r.getTaux().entrySet()) {
            Remontee x = e.getKey();
            l.add(new String[]{x.getId(), x.getNom(), x.estOuvert() ? "ouverte" : "fermée", Format.entier(x.getDebit()),
                    Format.entier(r.getCharge(x.getId())), Format.pourcent(e.getValue())});
        }
        afficherTableau(new String[]{"Id", "Remontée", "État", "Débit (pers/h)", "Charge (pers/h)", "Taux"}, l);
        List<String> g = new ArrayList<>();
        for (Remontee x : r.getGoulots()) g.add(x.getNom());
        out.println("Remontées saturées : " + (g.isEmpty() ? "aucune" : String.join(", ", g)));
        for (ResultatFlot f : r.getFlots()) {
            List<String> c = new ArrayList<>();
            for (Remontee x : f.getCoupe()) c.add(x.getNom());
            out.println("Flot maximal vers " + f.getNom() + " : " + Format.entier(f.getValeur()) + " pers/h"
                    + (c.isEmpty() ? "" : ", goulot : " + String.join(", ", c)));
        }
    }
}
