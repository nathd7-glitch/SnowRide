package snowride.donnees;

/** Erreur de sens : section obligatoire absente, identifiant en double, point inconnu, piste qui monte, valeur négative... */
public class IncoherenceDonneesException extends DonneesInvalidesException {
    /** Numéro de version pour la sérialisation. */
    private static final long serialVersionUID = 1L;

    /**
     * Crée une erreur de cohérence dans un fichier.
     * @param message description
     * @param fichier fichier concerné
     * @param ligne numéro de ligne (0 si l'erreur porte sur tout le fichier)
     */
    public IncoherenceDonneesException(String message, String fichier, int ligne) {
        super(message, fichier, ligne);
    }
}
