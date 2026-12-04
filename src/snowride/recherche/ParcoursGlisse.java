package snowride.recherche;

import snowride.modele.*;

import java.util.List;

/** Parcours de glisse : itinéraire qui maximise le temps passé à descendre dans une durée donnée. */
public class ParcoursGlisse extends Itineraire {
    private final boolean retourAuDepart;
    private final boolean exact;

    /**
     * @param depart point de départ
     * @param arrivee point d'arrivée (le départ si retour demandé)
     * @param troncons tronçons dans l'ordre
     * @param retourAuDepart vrai si le parcours doit finir au départ
     * @param exact vrai si le résultat vient de l'exploration complète, faux s'il vient du glouton
     */
    public ParcoursGlisse(Point depart, Point arrivee, List<Troncon> troncons, boolean retourAuDepart, boolean exact) {
        super(depart, arrivee, troncons);
        this.retourAuDepart = retourAuDepart;
        this.exact = exact;
    }

    public boolean isRetourAuDepart() { return retourAuDepart; }

    /** @return vrai si le parcours est optimal (exploration complète), faux pour le glouton */
    public boolean isExact() { return exact; }

    /** @return nombre de tronçons de piste descendus */
    public int getNbDescentes() { return (int) getTroncons().stream().filter(Troncon::estDescente).count(); }

    /** @return temps passé à descendre, en minutes */
    public double getTempsDescente() {
        return getTroncons().stream().filter(Troncon::estDescente).mapToDouble(Troncon::getDuree).sum();
    }

    /** @return dénivelé total descendu, en mètres */
    public int getDeniveleDescendu() {
        return getTroncons().stream().filter(Troncon::estDescente).mapToInt(Troncon::getDenivele).sum();
    }
}
