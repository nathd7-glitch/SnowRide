package snowride.donnees;

import snowride.modele.Gestionnaire;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Comptes des gestionnaires, lus dans un fichier « identifiant;empreinte SHA-256;nom ». */
public class Authentification {
    /** Crée un gestionnaire de comptes vide ; les comptes sont lus par {@link #charger(String)}. */
    public Authentification() {
    }

    private final Map<String, Gestionnaire> comptes = new HashMap<>();

    /**
     * Lit les comptes des gestionnaires.
     * @param chemin fichier des comptes
     * @throws DonneesInvalidesException si le fichier est introuvable ou mal formé
     */
    public void charger(String chemin) throws DonneesInvalidesException {
        comptes.clear();
        try {
            int no = 0;
            for (String brute : Files.readAllLines(Path.of(chemin), StandardCharsets.UTF_8)) {
                no++;
                String l = brute.strip();
                if (l.isEmpty() || l.startsWith("#")) continue;
                String[] c = l.split(";", -1);
                if (c.length != 3) throw new FormatFichierException(c.length + " champs au lieu de 3", chemin, no);
                comptes.put(c[0].strip(), new Gestionnaire(c[0].strip(), c[1].strip(), c[2].strip()));
            }
        } catch (IOException e) {
            throw new IncoherenceDonneesException("fichier introuvable : " + chemin, chemin, 0);
        }
    }

    /**
     * Renvoie le gestionnaire connecté, ou null si l'identifiant ou le mot de passe est faux.
     * @param id identifiant saisi
     * @param mdp mot de passe saisi
     * @return le gestionnaire connecté, ou null si l'identifiant ou le mot de passe est faux
     * (le même résultat dans les deux cas, pour ne pas révéler les identifiants existants)
     */
    public Gestionnaire connecter(String id, String mdp) {
        Gestionnaire g = comptes.get(id);
        return g != null && g.verifier(mdp) ? g : null;
    }
}
