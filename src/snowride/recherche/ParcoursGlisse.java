package snowride.recherche;

import snowride.modele.*;

import java.util.List;

/** Parcours de glisse : itinéraire qui maximise le temps passé à descendre dans une durée donnée. */
public class ParcoursGlisse extends Itineraire {
    /** Méthode qui a produit le parcours. */
    public enum Methode {
        /** exploration complète en profondeur : optimum exact */
        EXPLORATION_COMPLETE,
        /** programmation dynamique sur le temps découpé en pas : optimum au pas de temps près */
        PROGRAMMATION_DYNAMIQUE,
        /** méthode gloutonne : parcours valide mais pas forcément optimal */
        GLOUTON
    }

    private final boolean retourAuDepart;
    private final Methode methode;
    private final double pas;

    /**
     * Crée un parcours de glisse.
     * @param depart point de départ
     * @param arrivee point d'arrivée (le départ si retour demandé)
     * @param troncons tronçons dans l'ordre
     * @param retourAuDepart vrai si le parcours doit finir au départ
     * @param methode méthode qui a produit le parcours
     * @param pas pas de temps en minutes (programmation dynamique), 0 sinon
     */
    public ParcoursGlisse(Point depart, Point arrivee, List<Troncon> troncons, boolean retourAuDepart, Methode methode, double pas) {
        super(depart, arrivee, troncons);
        this.retourAuDepart = retourAuDepart;
        this.methode = methode;
        this.pas = pas;
    }

    /**
     * Renvoie vrai si le parcours doit finir au point de départ.
     * @return vrai si le parcours doit finir au point de départ
     */
    public boolean isRetourAuDepart() { return retourAuDepart; }

    /**
     * Renvoie vrai si le parcours est optimal (exploration complète ou programmation dynamique), faux pour le glouton.
     * @return vrai si le parcours est optimal (exploration complète ou programmation dynamique), faux pour le glouton
     */
    public boolean isExact() { return methode != Methode.GLOUTON; }

    /**
     * Renvoie méthode qui a produit le parcours.
     * @return méthode qui a produit le parcours
     */
    public Methode getMethode() { return methode; }

    /**
     * Renvoie pas de temps de la programmation dynamique en minutes (0 pour les autres méthodes).
     * @return pas de temps de la programmation dynamique en minutes (0 pour les autres méthodes)
     */
    public double getPas() { return pas; }

    /**
     * Renvoie nombre de tronçons de piste descendus.
     * @return nombre de tronçons de piste descendus
     */
    public int getNbDescentes() { return (int) getTroncons().stream().filter(Troncon::estDescente).count(); }

    /**
     * Renvoie temps passé à descendre, en minutes.
     * @return temps passé à descendre, en minutes
     */
    public double getTempsDescente() {
        return getTroncons().stream().filter(Troncon::estDescente).mapToDouble(Troncon::getDuree).sum();
    }

    /**
     * Renvoie dénivelé total descendu, en mètres.
     * @return dénivelé total descendu, en mètres
     */
    public int getDeniveleDescendu() {
        return getTroncons().stream().filter(Troncon::estDescente).mapToInt(Troncon::getDenivele).sum();
    }
}
