package snowride.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domaine skiable : il contient le multigraphe (points et tronçons) et les autres données du fichier.
 * Les points sont rangés dans une table de hachage par identifiant (accès en O(1)) et numérotés
 * de 0 à n-1 dans l'ordre d'ajout, pour les tableaux des algorithmes.
 */
public class DomaineSkiable {
    private final String nom;
    private final Map<String, Point> points = new LinkedHashMap<>();
    private final Map<String, Equipement> equipements = new LinkedHashMap<>();
    private final List<Troncon> troncons = new ArrayList<>();
    private final Map<String, Secteur> secteurs = new LinkedHashMap<>();
    private final List<Borne> bornes = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private final Map<Niveau, Double> vitesses = new EnumMap<>(Niveau.class);
    private final List<Modification> historique = new ArrayList<>();
    private double affluence;

    /**
     * Crée un domaine skiable vide.
     * @param nom nom du domaine
     */
    public DomaineSkiable(String nom) {
        this.nom = nom;
    }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Ajoute un point et lui donne l'indice suivant.
     * @param p point à ajouter
     */
    public void ajouterPoint(Point p) {
        p.setIndice(points.size());
        points.put(p.getId(), p);
    }

    /**
     * Ajoute un tronçon et met à jour les listes d'arcs sortants et entrants de ses extrémités.
     * @param t tronçon à ajouter
     */
    public void ajouterTroncon(Troncon t) {
        troncons.add(t);
        equipements.put(t.getId(), t);
        t.getOrigine().ajouterSortant(t);
        t.getDestination().ajouterEntrant(t);
    }

    /**
     * Ajoute un secteur.
     * @param s secteur à ajouter
     */
    public void ajouterSecteur(Secteur s) { secteurs.put(s.getId(), s); }

    /**
     * Ajoute un service.
     * @param s service à ajouter
     */
    public void ajouterService(Service s) {
        services.add(s);
        equipements.put(s.getId(), s);
    }

    /**
     * Ajoute une borne.
     * @param b borne à ajouter
     */
    public void ajouterBorne(Borne b) { bornes.add(b); }

    /**
     * Fixe la vitesse moyenne de descente d'un niveau.
     * @param n niveau
     * @param kmh vitesse moyenne de descente en km/h
     */
    public void setVitesse(Niveau n, double kmh) { vitesses.put(n, kmh); }

    /**
     * Renvoie vitesses moyennes de descente par niveau.
     * @return vitesses moyennes de descente par niveau
     */
    public Map<Niveau, Double> getVitesses() { return Collections.unmodifiableMap(vitesses); }

    /**
     * Renvoie affluence de pointe en trajets par heure (0 si non renseignée).
     * @return affluence de pointe en trajets par heure (0 si non renseignée)
     */
    public double getAffluence() { return affluence; }

    /**
     * Fixe l'affluence de pointe.
     * @param affluence affluence de pointe en trajets par heure
     */
    public void setAffluence(double affluence) { this.affluence = affluence; }

    /**
     * Renvoie le point, ou null s'il n'existe pas.
     * @param id identifiant du point
     * @return le point, ou null s'il n'existe pas
     */
    public Point getPoint(String id) { return points.get(id); }

    /**
     * Renvoie l'équipement, ou null s'il n'existe pas.
     * @param id identifiant d'un tronçon ou d'un service
     * @return l'équipement, ou null s'il n'existe pas
     */
    public Equipement getEquipement(String id) { return equipements.get(id); }

    /**
     * Renvoie le secteur ou null.
     * @param id identifiant du secteur
     * @return le secteur ou null
     */
    public Secteur getSecteur(String id) { return secteurs.get(id); }

    /**
     * Renvoie les points dans l'ordre de leurs indices.
     * @return les points dans l'ordre de leurs indices
     */
    public Collection<Point> getPoints() { return Collections.unmodifiableCollection(points.values()); }

    /**
     * Renvoie tous les tronçons (pistes et remontées) dans l'ordre du fichier.
     * @return tous les tronçons (pistes et remontées) dans l'ordre du fichier
     */
    public List<Troncon> getTroncons() { return Collections.unmodifiableList(troncons); }

    /**
     * Renvoie tous les équipements dans l'ordre du fichier.
     * @return tous les équipements dans l'ordre du fichier
     */
    public Collection<Equipement> getEquipements() { return Collections.unmodifiableCollection(equipements.values()); }

    /**
     * Renvoie les secteurs.
     * @return les secteurs
     */
    public Collection<Secteur> getSecteurs() { return Collections.unmodifiableCollection(secteurs.values()); }

    /**
     * Renvoie les services.
     * @return les services
     */
    public List<Service> getServices() { return Collections.unmodifiableList(services); }

    /**
     * Renvoie les bornes.
     * @return les bornes
     */
    public List<Borne> getBornes() { return Collections.unmodifiableList(bornes); }

    /**
     * Renvoie nombre de points n.
     * @return nombre de points n
     */
    public int getNbPoints() { return points.size(); }

    /**
     * Renvoie les remontées dans l'ordre du fichier.
     * @return les remontées dans l'ordre du fichier
     */
    public List<Remontee> getRemontees() {
        List<Remontee> l = new ArrayList<>();
        for (Troncon t : troncons) if (t instanceof Remontee r) l.add(r);
        return l;
    }

    /**
     * Renvoie les tronçons de piste dans l'ordre du fichier.
     * @return les tronçons de piste dans l'ordre du fichier
     */
    public List<Piste> getPistes() {
        List<Piste> l = new ArrayList<>();
        for (Troncon t : troncons) if (t instanceof Piste p) l.add(p);
        return l;
    }

    /**
     * Renvoie les postes de secours ouverts, dans l'ordre du fichier.
     * @return les postes de secours ouverts, dans l'ordre du fichier
     */
    public List<Point> getPostesSecoursOuverts() {
        List<Point> l = new ArrayList<>();
        for (Service s : services)
            if (s.getType() == TypeService.POSTE_SECOURS && s.estOuvert() && !l.contains(s.getPoint())) l.add(s.getPoint());
        return l;
    }

    /**
     * Renvoie historique des changements d'état, du plus ancien au plus récent.
     * @return historique des changements d'état, du plus ancien au plus récent
     */
    public List<Modification> getHistorique() { return Collections.unmodifiableList(historique); }

    /**
     * Ouvre ou ferme un équipement et garde une trace horodatée du changement.
     * @param id identifiant de l'équipement
     * @param e nouvel état
     * @param g gestionnaire qui fait le changement
     * @return la modification enregistrée, ou null si l'équipement était déjà dans cet état
     * @throws IllegalArgumentException si l'identifiant est inconnu
     */
    public Modification changerEtat(String id, Etat e, Gestionnaire g) {
        Equipement eq = equipements.get(id);
        if (eq == null) throw new IllegalArgumentException("équipement " + id + " inconnu");
        if (eq.getEtat() == e) return null;
        Etat ancien = eq.getEtat();
        eq.setEtat(e);
        Modification m = new Modification(LocalDateTime.now(), eq, ancien, e, g);
        historique.add(m);
        return m;
    }

    /**
     * Copie complète et indépendante du domaine, utilisée pour tester une stratégie
     * (par exemple doubler une remontée) sans modifier le domaine chargé.
     * @return une copie avec les mêmes états courants
     */
    public DomaineSkiable copie() {
        DomaineSkiable d = new DomaineSkiable(nom);
        d.vitesses.putAll(vitesses);
        d.affluence = affluence;
        for (Secteur s : secteurs.values()) d.ajouterSecteur(s);
        for (Point p : points.values())
            d.ajouterPoint(new Point(p.getId(), p.getNom(), p.getAltitude(), p.getType(), p.getSecteur()));
        for (Troncon t : troncons) {
            Point o = d.getPoint(t.getOrigine().getId()), a = d.getPoint(t.getDestination().getId());
            Troncon c;
            if (t instanceof Piste p) {
                Piste np = new Piste(p.getId(), p.getNom(), o, a, p.getNiveau(), p.getLongueur(), p.getEtatInitial(), p.estDamee());
                np.calculerDuree(vitesses);
                c = np;
            } else {
                Remontee r = (Remontee) t;
                c = new Remontee(r.getId(), r.getNom(), o, a, r.getType(), r.getLongueur(), r.getVitesse(), r.getAttente(),
                        r.getEtatInitial(), r.getDebit());
            }
            if (c.getEtat() != t.getEtat()) c.setEtat(t.getEtat());
            d.ajouterTroncon(c);
        }
        for (Service s : services) {
            Point p = d.getPoint(s.getPoint().getId());
            Service c = s instanceof PosteSecours ? new PosteSecours(s.getId(), s.getNom(), p, s.getEtatInitial())
                    : new Service(s.getId(), s.getNom(), s.getType(), p, s.getEtatInitial());
            if (c.getEtat() != s.getEtat()) c.setEtat(s.getEtat());
            d.ajouterService(c);
        }
        for (Borne b : bornes) d.ajouterBorne(new Borne(b.getId(), d.getPoint(b.getPoint().getId())));
        return d;
    }
}
