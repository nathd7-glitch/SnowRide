package snowride.donnees;

/** Erreur de forme : section inconnue, nombre de champs, nombre illisible, valeur d'énumération inconnue. */
public class FormatFichierException extends DonneesInvalidesException {
    /** Numéro de version pour la sérialisation. */
    private static final long serialVersionUID = 1L;

    /**
     * Crée une erreur de forme dans un fichier.
     * @param message description
     * @param fichier fichier concerné
     * @param ligne numéro de ligne
     */
    public FormatFichierException(String message, String fichier, int ligne) {
        super(message, fichier, ligne);
    }
}
