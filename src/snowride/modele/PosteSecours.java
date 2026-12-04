package snowride.modele;

/** Poste de secours : service particulier utilisé par l'extension « postes de secours ». */
public class PosteSecours extends Service {
    /**
     * Crée un poste de secours.
     * @param id identifiant unique
     * @param nom nom du poste
     * @param point point du poste
     * @param etat état initial
     */
    public PosteSecours(String id, String nom, Point point, Etat etat) {
        super(id, nom, TypeService.POSTE_SECOURS, point, etat);
    }
}
