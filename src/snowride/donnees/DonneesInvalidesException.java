package snowride.donnees;

/**
 * Erreur dans un fichier de données. Exception vérifiée : le contrôleur doit l'attraper
 * et afficher un message clair avec le fichier et le numéro de ligne.
 */
public class DonneesInvalidesException extends Exception {
    /** Numéro de version pour la sérialisation. */
    private static final long serialVersionUID = 1L;

    /** Fichier concerné. */
    private final String fichier;
    /** Numéro de ligne, ou 0. */
    private final int ligne;

    /**
     * Crée une erreur de données.
     * @param message description de l'erreur
     * @param fichier fichier concerné
     * @param ligne numéro de ligne (0 si l'erreur ne concerne pas une ligne précise)
     */
    public DonneesInvalidesException(String message, String fichier, int ligne) {
        super(ligne > 0 ? "ligne " + ligne + " : " + message : message);
        this.fichier = fichier;
        this.ligne = ligne;
    }

    /**
     * Renvoie le fichier concerné.
     * @return le fichier concerné
     */
    public String getFichier() { return fichier; }

    /**
     * Renvoie numéro de ligne, ou 0.
     * @return numéro de ligne, ou 0
     */
    public int getLigne() { return ligne; }
}
