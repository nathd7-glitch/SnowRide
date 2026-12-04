package snowride;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Génère un grand domaine fictif pour le test de performance L10 : une grille de 20 rangées de 25 points
 * (500 points). Chaque point a deux pistes vers la rangée du dessous et, à partir de la troisième rangée,
 * une remontée vers deux rangées plus haut : le graphe est fortement connexe. Graine fixe : fichier reproductible.
 */
public final class GenerateurDomaine {
    private GenerateurDomaine() { }

    /**
     * @param args args[0] : fichier à écrire (par défaut donnees/tests/genere_500.txt)
     * @throws IOException si l'écriture échoue
     */
    public static void main(String[] args) throws IOException {
        generer(args.length > 0 ? args[0] : "donnees/tests/genere_500.txt", 20, 25, 2026);
    }

    /**
     * @param fichier fichier à écrire
     * @param rangees nombre de rangées
     * @param colonnes nombre de colonnes
     * @param graine graine du générateur aléatoire
     * @throws IOException si l'écriture échoue
     */
    public static void generer(String fichier, int rangees, int colonnes, long graine) throws IOException {
        Random r = new Random(graine);
        String[] niv = {"VERTE", "BLEUE", "ROUGE", "NOIRE"};
        List<String> l = new ArrayList<>(List.of("# Domaine généré (test de performance L10), " + rangees * colonnes + " points.", "",
                "[DOMAINE]", "nom;Domaine généré " + rangees * colonnes, "", "[PARAMETRES]", "vitesse;VERTE;12", "vitesse;BLEUE;15",
                "vitesse;ROUGE;18", "vitesse;NOIRE;20", "affluence;trajets_par_heure;5000", "", "[SECTEURS]", "S1;Secteur unique", "", "[POINTS]"));
        for (int i = 0; i < rangees; i++)
            for (int j = 0; j < colonnes; j++)
                l.add(id(i, j) + ";Point " + i + "-" + j + ";" + (3000 - 100 * i) + ";"
                        + (i == rangees - 1 && j % 5 == 0 ? "FRONT_DE_NEIGE" : "CROISEMENT") + ";S1");
        l.add("");
        l.add("[PISTES]");
        int k = 0;
        for (int i = 0; i < rangees - 1; i++)
            for (int j = 0; j < colonnes; j++)
                for (int dj = 0; dj <= 1; dj++)
                    l.add("T" + (++k) + ";Piste " + k + ";" + id(i, j) + ";" + id(i + 1, (j + dj) % colonnes) + ";"
                            + niv[r.nextInt(4)] + ";" + (300 + r.nextInt(900)) + ";OUVERT;OUI");
        l.add("");
        l.add("[REMONTEES]");
        k = 0;
        for (int i = 2; i < rangees; i++)
            for (int j = 0; j < colonnes; j++)
                l.add("R" + (++k) + ";Remontée " + k + ";" + id(i, j) + ";" + id(i - 2, j) + ";TELESKI;" + (400 + r.nextInt(600))
                        + ";3.0;1;OUVERT;" + (600 + 100 * r.nextInt(10)));
        Path p = Path.of(fichier);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, l, StandardCharsets.UTF_8);
    }

    private static String id(int i, int j) { return String.format("G%02d_%02d", i, j); }
}
