package snowride.donnees;

/**
 * Erreur dans un fichier de données. Exception vérifiée : le contrôleur doit l'attraper
 * et afficher un message clair avec le fichier et le numéro de ligne.
 */
public class DonneesInvalidesException extends Exception {
    private final String fichier;
    private final int ligne;

    /**
     * @param message description de l'erreur
     * @param fichier fichier concerné
     * @param ligne numéro de ligne (0 si l'erreur ne concerne pas une ligne précise)
     */
    public DonneesInvalidesException(String message, String fichier, int ligne) {
        super(ligne > 0 ? "ligne " + ligne + " : " + message : message);
        this.fichier = fichier;
        this.ligne = ligne;
    }

    public String getFichier() { return fichier; }

    /** @return numéro de ligne, ou 0 */
    public int getLigne() { return ligne; }
}
