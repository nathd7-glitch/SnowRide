package snowride.controleur;

import snowride.vue.VueConsole;

/** Point d'entrée de SnowRide. */
public final class Main {
    private Main() { }

    /**
     * Lance l'application en mode console.
     * @param args args[0] (facultatif) : fichier du domaine à charger, par défaut donnees/collet_allevard.txt
     */
    public static void main(String[] args) {
        String fichier = args.length > 0 ? args[0] : "donnees/collet_allevard.txt";
        new Controleur(new VueConsole(), "donnees/gestionnaires.txt", "sauvegardes").demarrer(fichier);
    }
}
