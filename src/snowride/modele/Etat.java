package snowride.modele;

/** État d'un équipement du domaine (piste, remontée ou service). */
public enum Etat {
    /** L'équipement peut être utilisé. */
    OUVERT,
    /** L'équipement est fermé : il est ignoré par tous les algorithmes. */
    FERME
}
