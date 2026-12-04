package snowride.recherche;

import snowride.modele.Remontee;

import java.util.List;

/** Flot maximal entre des sources et des puits, avec les remontées de la coupe minimale (goulots). */
public class ResultatFlot {
    private final String nom;
    private final double valeur;
    private final List<Remontee> coupe;

    /**
     * Crée le résultat d'un calcul de flot.
     * @param nom nom de la zone de destination
     * @param valeur flot maximal en personnes par heure (infini si aucune remontée ne limite)
     * @param coupe remontées de la coupe minimale
     */
    public ResultatFlot(String nom, double valeur, List<Remontee> coupe) {
        this.nom = nom;
        this.valeur = valeur;
        this.coupe = List.copyOf(coupe);
    }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie la valeur du flot en personnes par heure.
     * @return la valeur du flot en personnes par heure
     */
    public double getValeur() { return valeur; }

    /**
     * Renvoie les remontées de la coupe minimale.
     * @return les remontées de la coupe minimale
     */
    public List<Remontee> getCoupe() { return coupe; }
}
