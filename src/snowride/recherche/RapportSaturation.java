package snowride.recherche;

import snowride.modele.Remontee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Résultat de l'analyse de capacité : charge et taux d'utilisation de chaque remontée, goulots, flots maximaux. */
public class RapportSaturation {
    private final String titre;
    private final double affluence;
    private final Map<Remontee, Double> charges;
    private final Map<Remontee, Double> taux = new LinkedHashMap<>();
    private final List<ResultatFlot> flots;

    /**
     * Crée un rapport de saturation des remontées.
     * @param titre nom de la situation étudiée (situation actuelle ou stratégie)
     * @param affluence affluence utilisée, en trajets par heure
     * @param charges charge estimée de chaque remontée, en personnes par heure
     * @param flots flots maximaux vers les zones étudiées
     */
    public RapportSaturation(String titre, double affluence, Map<Remontee, Double> charges, List<ResultatFlot> flots) {
        this.titre = titre;
        this.affluence = affluence;
        this.charges = charges;
        List<Remontee> l = new ArrayList<>(charges.keySet());
        l.sort((a, b) -> Double.compare(charges.get(b) / b.getDebit(), charges.get(a) / a.getDebit()));
        for (Remontee r : l) taux.put(r, charges.get(r) / r.getDebit());
        this.flots = List.copyOf(flots);
    }

    /**
     * Renvoie le nom de la situation étudiée.
     * @return le nom de la situation étudiée
     */
    public String getTitre() { return titre; }

    /**
     * Renvoie l'affluence utilisée, en trajets par heure.
     * @return l'affluence utilisée, en trajets par heure
     */
    public double getAffluence() { return affluence; }

    /**
     * Renvoie taux d'utilisation (charge / débit) de chaque remontée, du plus fort au plus faible.
     * @return taux d'utilisation (charge / débit) de chaque remontée, du plus fort au plus faible
     */
    public Map<Remontee, Double> getTaux() { return Collections.unmodifiableMap(taux); }

    /**
     * Renvoie son taux d'utilisation, ou 0 si elle n'est pas dans le rapport.
     * @param id identifiant d'une remontée
     * @return son taux d'utilisation, ou 0 si elle n'est pas dans le rapport
     */
    public double getTaux(String id) {
        for (Map.Entry<Remontee, Double> e : taux.entrySet()) if (e.getKey().getId().equals(id)) return e.getValue();
        return 0;
    }

    /**
     * Renvoie sa charge en personnes par heure.
     * @param id identifiant d'une remontée
     * @return sa charge en personnes par heure
     */
    public double getCharge(String id) {
        for (Map.Entry<Remontee, Double> e : charges.entrySet()) if (e.getKey().getId().equals(id)) return e.getValue();
        return 0;
    }

    /**
     * Renvoie remontées saturées (taux d'utilisation supérieur ou égal à 100 %).
     * @return remontées saturées (taux d'utilisation supérieur ou égal à 100 %)
     */
    public List<Remontee> getGoulots() {
        List<Remontee> g = new ArrayList<>();
        for (Map.Entry<Remontee, Double> e : taux.entrySet()) if (e.getValue() >= 1.0 - 1e-9) g.add(e.getKey());
        return g;
    }

    /**
     * Renvoie les flots maximaux calculés.
     * @return les flots maximaux calculés
     */
    public List<ResultatFlot> getFlots() { return flots; }
}
