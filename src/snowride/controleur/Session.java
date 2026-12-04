package snowride.controleur;

import snowride.modele.Borne;
import snowride.modele.Gestionnaire;

/** Session d'utilisation : borne utilisée et gestionnaire connecté (s'il y en a un). */
public class Session {
    /** Crée une session sans borne ni gestionnaire connecté. */
    public Session() {
    }

    private Borne borne;
    private Gestionnaire gestionnaire;

    /**
     * Renvoie la borne utilisée, ou null.
     * @return la borne utilisée, ou null
     */
    public Borne getBorne() { return borne; }

    /**
     * Choisit la borne utilisée.
     * @param borne borne
     */
    public void setBorne(Borne borne) { this.borne = borne; }

    /**
     * Renvoie le gestionnaire connecté, ou null.
     * @return le gestionnaire connecté, ou null
     */
    public Gestionnaire getGestionnaire() { return gestionnaire; }

    /**
     * Enregistre le gestionnaire connecté.
     * @param g gestionnaire
     */
    public void connecter(Gestionnaire g) { this.gestionnaire = g; }

    /**
     * Déconnecte le gestionnaire.
     */
    public void deconnecter() { this.gestionnaire = null; }

    /**
     * Renvoie vrai si un gestionnaire est connecté.
     * @return vrai si un gestionnaire est connecté
     */
    public boolean estGestionnaire() { return gestionnaire != null; }
}
