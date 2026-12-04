package snowride.recherche;

import snowride.modele.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Suite ordonnée de tronçons entre un point de départ et un point d'arrivée. */
public class Itineraire {
    private final Point depart;
    private final Point arrivee;
    private final List<Troncon> troncons;
    private final boolean trouve;
    private String libelle = "";

    /**
     * Crée un itinéraire.
     * @param depart point de départ
     * @param arrivee point d'arrivée
     * @param troncons tronçons dans l'ordre de parcours
     */
    public Itineraire(Point depart, Point arrivee, List<Troncon> troncons) {
        this(depart, arrivee, troncons, true);
    }

    private Itineraire(Point depart, Point arrivee, List<Troncon> troncons, boolean trouve) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.troncons = new ArrayList<>(troncons);
        this.trouve = trouve;
    }

    /**
     * Renvoie un résultat qui signifie « aucun itinéraire ».
     * @param depart départ demandé
     * @param arrivee arrivée demandée
     * @return un résultat qui signifie « aucun itinéraire »
     */
    public static Itineraire aucun(Point depart, Point arrivee) {
        return new Itineraire(depart, arrivee, List.of(), false);
    }

    /**
     * Renvoie le point de départ.
     * @return le point de départ
     */
    public Point getDepart() { return depart; }

    /**
     * Renvoie le point d'arrivée.
     * @return le point d'arrivée
     */
    public Point getArrivee() { return arrivee; }

    /**
     * Renvoie les tronçons dans l'ordre de parcours (lecture seule).
     * @return les tronçons dans l'ordre de parcours (lecture seule)
     */
    public List<Troncon> getTroncons() { return Collections.unmodifiableList(troncons); }

    /**
     * Renvoie vrai si un itinéraire existe (il peut être vide si départ = arrivée).
     * @return vrai si un itinéraire existe (il peut être vide si départ = arrivée)
     */
    public boolean existe() { return trouve; }

    /**
     * Renvoie vrai s'il n'y a aucun tronçon.
     * @return vrai s'il n'y a aucun tronçon
     */
    public boolean estVide() { return troncons.isEmpty(); }

    /**
     * Renvoie durée totale en minutes.
     * @return durée totale en minutes
     */
    public double getDureeTotale() { return troncons.stream().mapToDouble(Troncon::getDuree).sum(); }

    /**
     * Renvoie longueur totale en mètres.
     * @return longueur totale en mètres
     */
    public double getLongueurTotale() { return troncons.stream().mapToDouble(Troncon::getLongueur).sum(); }

    /**
     * Renvoie nombre de remontées empruntées.
     * @return nombre de remontées empruntées
     */
    public int getNbRemontees() { return (int) troncons.stream().filter(t -> !t.estDescente()).count(); }

    /**
     * Renvoie difficulté totale (somme durée × pénalité sur les pistes).
     * @return difficulté totale (somme durée × pénalité sur les pistes)
     */
    public double getDifficulteTotale() { return troncons.stream().mapToDouble(ProfilMulticritere::difficulte).sum(); }

    /**
     * Renvoie niveau de la piste la plus difficile, ou null s'il n'y a aucune piste.
     * @return niveau de la piste la plus difficile, ou null s'il n'y a aucune piste
     */
    public Niveau getNiveauMax() {
        Niveau m = null;
        for (Troncon t : troncons)
            if (t instanceof Piste p && (m == null || !p.getNiveau().auPlus(m))) m = p.getNiveau();
        return m;
    }

    /**
     * Renvoie libellé facultatif (par exemple le nom du profil multicritère).
     * @return libellé facultatif (par exemple le nom du profil multicritère)
     */
    public String getLibelle() { return libelle; }

    /**
     * Change le libellé de l'itinéraire.
     * @param libelle nouveau libellé
     */
    public void setLibelle(String libelle) { this.libelle = libelle; }

    /**
     * Renvoie noms des tronçons séparés par des virgules.
     * @return noms des tronçons séparés par des virgules
     */
    public String noms() {
        List<String> n = new ArrayList<>();
        for (Troncon t : troncons) n.add(t.getNom());
        return String.join(", ", n);
    }

    @Override
    public String toString() { return trouve ? noms() + String.format(" (%.2f min)", getDureeTotale()) : "aucun itinéraire"; }
}
