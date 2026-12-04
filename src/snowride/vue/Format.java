package snowride.vue;

import java.util.Locale;

/** Mise en forme des nombres pour l'affichage (virgule décimale, espace entre les milliers). */
public final class Format {
    private Format() { }

    /**
     * Renvoie par exemple « 41,8 min ».
     * @param minutes durée en minutes
     * @return par exemple « 41,8 min »
     */
    public static String min(double minutes) {
        return String.format(Locale.FRANCE, "%.1f min", minutes);
    }

    /**
     * Renvoie entier arrondi avec une espace entre les milliers, par exemple « 5 785 ».
     * @param x nombre
     * @return entier arrondi avec une espace entre les milliers, par exemple « 5 785 »
     */
    public static String entier(double x) {
        if (Double.isInfinite(x)) return "illimité";
        return String.format(Locale.FRANCE, "%,d", Math.round(x)).replace(' ', ' ').replace(' ', ' ');
    }

    /**
     * Renvoie pourcentage arrondi, par exemple « 107 % ».
     * @param taux taux entre 0 et 1 (ou plus)
     * @return pourcentage arrondi, par exemple « 107 % »
     */
    public static String pourcent(double taux) {
        return Math.round(taux * 100) + " %";
    }
}
