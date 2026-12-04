package snowride.controleur;

import snowride.modele.Borne;
import snowride.modele.Gestionnaire;

/** Session d'utilisation : borne utilisée et gestionnaire connecté (s'il y en a un). */
public class Session {
    private Borne borne;
    private Gestionnaire gestionnaire;

    public Borne getBorne() { return borne; }
    public void setBorne(Borne borne) { this.borne = borne; }

    /** @return le gestionnaire connecté, ou null */
    public Gestionnaire getGestionnaire() { return gestionnaire; }
    public void connecter(Gestionnaire g) { this.gestionnaire = g; }
    public void deconnecter() { this.gestionnaire = null; }

    /** @return vrai si un gestionnaire est connecté */
    public boolean estGestionnaire() { return gestionnaire != null; }
}
