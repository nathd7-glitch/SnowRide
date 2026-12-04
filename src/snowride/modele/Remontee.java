package snowride.modele;

/** Remontée mécanique : arc qui monte de la gare de départ à la gare d'arrivée. */
public class Remontee extends Troncon {
    private final TypeRemontee type;
    private double vitesse;
    private double attente;
    private int debit;

    /**
     * @param id identifiant unique
     * @param nom nom de la remontée
     * @param origine gare de départ
     * @param destination gare d'arrivée
     * @param type type de remontée
     * @param longueur longueur en mètres
     * @param vitesse vitesse en m/s
     * @param attente attente moyenne en minutes
     * @param etat état initial
     * @param debit débit en personnes par heure
     */
    public Remontee(String id, String nom, Point origine, Point destination, TypeRemontee type, double longueur,
                    double vitesse, double attente, Etat etat, int debit) {
        super(id, nom, origine, destination, longueur, etat);
        this.type = type;
        this.vitesse = vitesse;
        this.attente = attente;
        this.debit = debit;
        calculerDuree();
    }

    public TypeRemontee getType() { return type; }
    public double getVitesse() { return vitesse; }
    public double getAttente() { return attente; }

    /** @return débit en personnes par heure */
    public int getDebit() { return debit; }

    /** @param debit nouveau débit (stratégies d'amélioration de la capacité) */
    public void setDebit(int debit) { this.debit = debit; }

    /**
     * Change la vitesse et l'attente, puis recalcule la durée (stratégie de remplacement d'une remontée).
     * @param vitesse vitesse en m/s
     * @param attente attente en minutes
     */
    public void setVitesseEtAttente(double vitesse, double attente) {
        this.vitesse = vitesse;
        this.attente = attente;
        calculerDuree();
    }

    /** Durée = longueur / vitesse + attente. */
    public void calculerDuree() {
        duree = getLongueur() / vitesse / 60.0 + attente;
    }

    @Override
    public boolean estDescente() { return false; }
}
