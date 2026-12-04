package snowride.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sommet du graphe : gare, croisement, bas de piste ou front de neige.
 * Les listes {@code sortants} et {@code entrants} sont les listes d'adjacence du multigraphe orienté.
 */
public class Point {
    private final String id;
    private final String nom;
    private final int altitude;
    private final TypePoint type;
    private final Secteur secteur;
    private int indice = -1;
    private final List<Troncon> sortants = new ArrayList<>();
    private final List<Troncon> entrants = new ArrayList<>();

    /**
     * Crée un point du domaine (sommet du graphe).
     * @param id identifiant unique
     * @param nom nom affiché
     * @param altitude altitude en mètres
     * @param type nature du point
     * @param secteur secteur du point (peut être null)
     */
    public Point(String id, String nom, int altitude, TypePoint type, Secteur secteur) {
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.type = type;
        this.secteur = secteur;
    }

    /**
     * Renvoie l'identifiant.
     * @return l'identifiant
     */
    public String getId() { return id; }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie l'altitude en mètres.
     * @return l'altitude en mètres
     */
    public int getAltitude() { return altitude; }

    /**
     * Renvoie le type.
     * @return le type
     */
    public TypePoint getType() { return type; }

    /**
     * Renvoie le secteur.
     * @return le secteur
     */
    public Secteur getSecteur() { return secteur; }

    /**
     * Renvoie indice du point entre 0 et n-1, utilisé par les tableaux des algorithmes.
     * @return indice du point entre 0 et n-1, utilisé par les tableaux des algorithmes
     */
    public int getIndice() { return indice; }

    void setIndice(int indice) { this.indice = indice; }

    /**
     * Renvoie arcs sortants, dans l'ordre du fichier (lecture seule).
     * @return arcs sortants, dans l'ordre du fichier (lecture seule)
     */
    public List<Troncon> getSortants() { return Collections.unmodifiableList(sortants); }

    /**
     * Renvoie arcs entrants, dans l'ordre du fichier (lecture seule).
     * @return arcs entrants, dans l'ordre du fichier (lecture seule)
     */
    public List<Troncon> getEntrants() { return Collections.unmodifiableList(entrants); }

    void ajouterSortant(Troncon t) { sortants.add(t); }
    void ajouterEntrant(Troncon t) { entrants.add(t); }

    @Override
    public String toString() { return nom + " (" + id + ")"; }
}
