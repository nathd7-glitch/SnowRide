package snowride.modele;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Compte d'un gestionnaire du domaine. Le mot de passe n'est jamais conservé en clair (hypothèse H6). */
public class Gestionnaire {
    private final String identifiant;
    private final String empreinteMdp;
    private final String nom;

    /**
     * Crée un compte de gestionnaire.
     * @param identifiant identifiant de connexion
     * @param empreinteMdp empreinte SHA-256 du mot de passe, en hexadécimal
     * @param nom nom affiché
     */
    public Gestionnaire(String identifiant, String empreinteMdp, String nom) {
        this.identifiant = identifiant;
        this.empreinteMdp = empreinteMdp;
        this.nom = nom;
    }

    /**
     * Renvoie l'identifiant de connexion.
     * @return l'identifiant de connexion
     */
    public String getIdentifiant() { return identifiant; }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie vrai si l'empreinte du mot de passe saisi est celle du compte.
     * @param mdp mot de passe saisi
     * @return vrai si l'empreinte du mot de passe saisi est celle du compte
     */
    public boolean verifier(String mdp) {
        return mdp != null && empreinteMdp.equalsIgnoreCase(empreinte(mdp));
    }

    /**
     * Renvoie empreinte SHA-256 en hexadécimal minuscule.
     * @param texte texte à hacher
     * @return empreinte SHA-256 en hexadécimal minuscule
     */
    public static String empreinte(String texte) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texte.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    @Override
    public String toString() { return identifiant; }
}
