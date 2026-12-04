package snowride.vue;

import snowride.recherche.*;

import java.util.List;

/**
 * Interface de la vue (patron MVC). Le contrôleur ne connaît que cette interface :
 * on peut remplacer la console par une interface graphique sans modifier le contrôleur ni le modèle.
 */
public interface Vue {
    /** @param titre titre d'un écran */
    void afficherTitre(String titre);

    /**
     * Affiche un menu numéroté à partir de 1, l'option 0 étant toujours la dernière.
     * @param titre titre du menu
     * @param options libellés des options 1 à n
     * @param option0 libellé de l'option 0 (quitter, retour...)
     */
    void afficherMenu(String titre, List<String> options, String option0);

    /**
     * Lit un entier compris entre min et max ; redemande tant que la saisie est invalide.
     * @param question question posée
     * @param min valeur minimale
     * @param max valeur maximale
     * @return l'entier saisi
     */
    int lireEntier(String question, int min, int max);

    /**
     * Lit un réel strictement positif ; une ligne vide renvoie la valeur par défaut.
     * @param question question posée
     * @param defaut valeur renvoyée pour une ligne vide (négative = saisie obligatoire)
     * @return le réel saisi
     */
    double lireReelPositif(String question, double defaut);

    /**
     * @param question question posée
     * @return le texte saisi, sans espaces autour (chaîne vide possible)
     */
    String lireTexte(String question);

    /**
     * @param question question fermée
     * @return vrai pour « o », faux pour « n »
     */
    boolean lireOuiNon(String question);

    /** @param message message d'information */
    void afficherMessage(String message);

    /** @param message message d'erreur */
    void afficherErreur(String message);

    /**
     * Affiche un tableau aligné.
     * @param entetes titres des colonnes
     * @param lignes contenu
     */
    void afficherTableau(String[] entetes, List<String[]> lignes);

    /** @param i itinéraire à afficher étape par étape */
    void afficherItineraire(Itineraire i);

    /** @param p parcours de glisse à afficher */
    void afficherParcours(ParcoursGlisse p);

    /** @param r rapport d'accessibilité */
    void afficherRapport(RapportAccessibilite r);

    /** @param p plan des postes de secours */
    void afficherPlan(PlanPostesSecours p);

    /** @param r rapport de saturation des remontées */
    void afficherSaturation(RapportSaturation r);
}
