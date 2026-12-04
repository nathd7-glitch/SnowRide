package snowride.donnees;

import snowride.modele.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Sauvegarde de l'état des équipements (hypothèse H17). Le fichier du domaine n'est jamais modifié :
 * on écrit un fichier séparé qui ne contient que les équipements dont l'état diffère du fichier du domaine.
 */
public class SauvegardeEtat {
    /** Crée le service de sauvegarde de l'état. */
    public SauvegardeEtat() {
    }

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Écrit le fichier d'état.
     * @param d domaine
     * @param chemin fichier d'état à écrire
     * @throws IOException si l'écriture échoue
     */
    public void enregistrer(DomaineSkiable d, String chemin) throws IOException {
        List<String> l = new ArrayList<>();
        l.add("# Sauvegarde de l'état du domaine " + d.getNom() + ". Seuls les équipements dont l'état diffère du fichier du domaine sont listés.");
        l.add("# id;etat;date et heure de la modification;gestionnaire");
        for (Equipement e : d.getEquipements()) {
            if (e.getEtat() == e.getEtatInitial()) continue;
            String auteur = "";
            for (Modification m : d.getHistorique())
                if (m.getEquipement() == e && m.getAuteur() != null) auteur = m.getAuteur().getIdentifiant();
            LocalDateTime date = e.getDerniereMaj() != null ? e.getDerniereMaj() : LocalDateTime.now();
            l.add(e.getId() + ";" + e.getEtat() + ";" + date.format(FORMAT) + ";" + auteur);
        }
        Path p = Path.of(chemin);
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        Files.write(p, l, StandardCharsets.UTF_8);
    }

    /**
     * Applique un fichier d'état à un domaine qui vient d'être chargé.
     * Les lignes qui citent un équipement inconnu sont ignorées avec un avertissement.
     * @param d domaine
     * @param chemin fichier d'état
     * @return les avertissements
     * @throws DonneesInvalidesException si une ligne est mal formée
     */
    public List<String> appliquer(DomaineSkiable d, String chemin) throws DonneesInvalidesException {
        List<String> avert = new ArrayList<>();
        List<String> lignes;
        try {
            lignes = Files.readAllLines(Path.of(chemin), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IncoherenceDonneesException("fichier d'état introuvable : " + chemin, chemin, 0);
        }
        int no = 0;
        for (String brute : lignes) {
            no++;
            String l = brute.strip();
            if (l.isEmpty() || l.startsWith("#")) continue;
            String[] c = l.split(";", -1);
            if (c.length < 2) throw new FormatFichierException(c.length + " champ au lieu de 4", chemin, no);
            Equipement e = d.getEquipement(c[0].strip());
            if (e == null) {
                avert.add("ligne " + no + " : équipement " + c[0].strip() + " inconnu, ligne ignorée");
                continue;
            }
            Etat etat;
            try {
                etat = Etat.valueOf(c[1].strip());
            } catch (IllegalArgumentException ex) {
                throw new FormatFichierException("état « " + c[1].strip() + " » inconnu", chemin, no);
            }
            e.setEtat(etat);
        }
        return avert;
    }
}
