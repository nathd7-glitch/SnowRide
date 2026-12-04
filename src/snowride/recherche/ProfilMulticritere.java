package snowride.recherche;

import snowride.modele.*;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * Profil de la recherche multicritère : un poids par critère. Le coût d'un tronçon est la somme pondérée
 * des critères, chacun divisé par sa valeur maximale sur le domaine (normalisation) pour pouvoir les additionner.
 */
public class ProfilMulticritere {
    private final String nom;
    private final Map<Critere, Double> poids = new EnumMap<>(Critere.class);
    private double dureeMaxDomaine = 1;
    private double difficulteMaxDomaine = 1;

    /**
     * Crée un profil multicritère.
     * @param nom nom du profil
     * @param pDuree poids de la durée
     * @param pDifficulte poids de la difficulté
     * @param pRemontees poids du nombre de remontées
     * @throws IllegalArgumentException si un poids est négatif ou si tous les poids sont nuls
     */
    public ProfilMulticritere(String nom, double pDuree, double pDifficulte, double pRemontees) {
        if (pDuree < 0 || pDifficulte < 0 || pRemontees < 0) throw new IllegalArgumentException("un poids ne peut pas être négatif");
        if (pDuree + pDifficulte + pRemontees == 0) throw new IllegalArgumentException("tous les poids sont nuls");
        this.nom = nom;
        poids.put(Critere.DUREE, pDuree);
        poids.put(Critere.DIFFICULTE, pDifficulte);
        poids.put(Critere.REMONTEES, pRemontees);
    }

    /**
     * Renvoie profil « rapide » : durée seule.
     * @return profil « rapide » : durée seule
     */
    public static ProfilMulticritere rapide() { return new ProfilMulticritere("rapide", 1, 0, 0); }

    /**
     * Renvoie profil « prudent » : durée et difficulté (poids 3).
     * @return profil « prudent » : durée et difficulté (poids 3)
     */
    public static ProfilMulticritere prudent() { return new ProfilMulticritere("prudent", 1, 3, 0); }

    /**
     * Renvoie profil « peu de remontées » : durée et nombre de remontées (poids 2).
     * @return profil « peu de remontées » : durée et nombre de remontées (poids 2)
     */
    public static ProfilMulticritere peuDeRemontees() { return new ProfilMulticritere("peu de remontées", 1, 0, 2); }

    /**
     * Renvoie le nom.
     * @return le nom
     */
    public String getNom() { return nom; }

    /**
     * Renvoie poids du critère.
     * @param c critère
     * @return poids du critère
     */
    public double getPoids(Critere c) { return poids.get(c); }

    /**
     * Calcule les valeurs maximales des critères sur le domaine. À appeler avant {@link #cout(Troncon)}.
     * @param troncons tous les tronçons du domaine
     */
    public void normaliser(Collection<Troncon> troncons) {
        dureeMaxDomaine = 0;
        difficulteMaxDomaine = 0;
        for (Troncon t : troncons) {
            dureeMaxDomaine = Math.max(dureeMaxDomaine, t.getDuree());
            if (t instanceof Piste p) difficulteMaxDomaine = Math.max(difficulteMaxDomaine, p.getDifficulte());
        }
        if (dureeMaxDomaine == 0) dureeMaxDomaine = 1;
        if (difficulteMaxDomaine == 0) difficulteMaxDomaine = 1;
    }

    /**
     * Renvoie difficulté du tronçon (0 pour une remontée).
     * @param t tronçon
     * @return difficulté du tronçon (0 pour une remontée)
     */
    public static double difficulte(Troncon t) {
        return t instanceof Piste p ? p.getDifficulte() : 0;
    }

    /**
     * Renvoie coût normalisé et pondéré du tronçon.
     * @param t tronçon
     * @return coût normalisé et pondéré du tronçon
     */
    public double cout(Troncon t) {
        return poids.get(Critere.DUREE) * t.getDuree() / dureeMaxDomaine
                + poids.get(Critere.DIFFICULTE) * difficulte(t) / difficulteMaxDomaine
                + poids.get(Critere.REMONTEES) * (t.estDescente() ? 0 : 1);
    }

    @Override
    public String toString() { return nom; }
}
