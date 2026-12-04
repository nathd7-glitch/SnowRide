package snowride.controleur;

import snowride.algo.*;
import snowride.donnees.*;
import snowride.modele.*;
import snowride.recherche.*;
import snowride.vue.Format;
import snowride.vue.Vue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

/**
 * Contrôleur (patron MVC) : il lit les choix de l'usager par la vue, appelle les algorithmes et
 * transmet les résultats à la vue. Il ne fait aucun affichage direct et aucun calcul de graphe.
 */
public class Controleur {
    private final Vue vue;
    private final String fichierGestionnaires;
    private final String dossierSauvegardes;
    private final Session session = new Session();
    private final Authentification authentification = new Authentification();

    private DomaineSkiable domaine;
    private String fichierDomaine;
    private GrapheDomaine graphe;
    private Dijkstra dijkstra;
    private RechercheItineraire recherche;
    private RechercheParcours parcours;
    private AnalyseAccessibilite acces;
    private PlacementPostes postes;

    /**
     * Crée le contrôleur de l'application.
     * @param vue vue utilisée (console ou autre)
     * @param fichierGestionnaires fichier des comptes des gestionnaires
     * @param dossierSauvegardes dossier des fichiers d'état
     */
    public Controleur(Vue vue, String fichierGestionnaires, String dossierSauvegardes) {
        this.vue = vue;
        this.fichierGestionnaires = fichierGestionnaires;
        this.dossierSauvegardes = dossierSauvegardes;
    }

    /**
     * Renvoie le domaine chargé (null avant le chargement).
     * @return le domaine chargé (null avant le chargement)
     */
    public DomaineSkiable getDomaine() { return domaine; }

    /**
     * Charge le domaine puis affiche le menu principal jusqu'à ce que l'usager quitte.
     * @param fichier fichier du domaine à charger au démarrage
     */
    public void demarrer(String fichier) {
        try {
            try {
                authentification.charger(fichierGestionnaires);
            } catch (DonneesInvalidesException e) {
                vue.afficherErreur("comptes des gestionnaires non chargés (" + e.getMessage() + ")");
            }
            String f = fichier;
            while (!chargerDomaine(f)) {
                f = vue.lireTexte("Autre fichier de domaine (vide pour quitter)");
                if (f.isEmpty()) return;
            }
            menuPrincipal();
        } catch (NoSuchElementException e) {
            vue.afficherMessage("Fin des saisies.");
        }
        vue.afficherMessage("Au revoir.");
    }

    // ------------------------------------------------------------------ chargement

    /**
     * Charge un domaine et applique son fichier d'état s'il existe.
     * @param fichier fichier du domaine
     * @return vrai si le chargement a réussi
     */
    boolean chargerDomaine(String fichier) {
        ChargeurDomaine ch = new ChargeurDomaine();
        try {
            DomaineSkiable d = ch.charger(fichier);
            for (String a : ch.getAvertissements()) vue.afficherMessage("Avertissement : " + a);
            String etat = fichierEtat(fichier);
            if (Files.exists(Path.of(etat))) {
                for (String a : new SauvegardeEtat().appliquer(d, etat)) vue.afficherMessage("Avertissement : " + a);
                vue.afficherMessage("État sauvegardé appliqué (" + etat + ").");
            }
            installer(d, fichier);
            vue.afficherMessage("Domaine « " + d.getNom() + " » chargé : " + d.getNbPoints() + " points, "
                    + d.getPistes().size() + " tronçons de piste, " + d.getRemontees().size() + " remontées.");
            return true;
        } catch (DonneesInvalidesException e) {
            vue.afficherErreur(Path.of(fichier).getFileName() + ", " + e.getMessage());
            return false;
        }
    }

    private void installer(DomaineSkiable d, String fichier) {
        domaine = d;
        fichierDomaine = fichier;
        graphe = new GrapheDomaine(d);
        dijkstra = new Dijkstra(graphe);
        recherche = new RechercheItineraire(dijkstra);
        parcours = new RechercheParcours(dijkstra);
        acces = new AnalyseAccessibilite(graphe);
        postes = new PlacementPostes(dijkstra);
        session.setBorne(d.getBornes().isEmpty() ? null : d.getBornes().get(0));
    }

    private String fichierEtat(String fichierDomaine) {
        return Path.of(dossierSauvegardes, "etat_" + Path.of(fichierDomaine).getFileName()).toString();
    }

    // ------------------------------------------------------------------ menus

    private void menuPrincipal() {
        while (true) {
            vue.afficherMenu("SnowRide - " + domaine.getNom(), List.of("Consulter le domaine", "Rechercher un itinéraire",
                    "Parcours de glisse", "Itinéraire multicritère", "Charger un autre domaine",
                    session.estGestionnaire() ? "Espace gestionnaire (" + session.getGestionnaire() + ")" : "Connexion gestionnaire"), "Quitter");
            switch (vue.lireEntier("Votre choix", 0, 6)) {
                case 1 -> consulter();
                case 2 -> rechercherItineraire();
                case 3 -> parcoursGlisse();
                case 4 -> multicritere();
                case 5 -> {
                    String f = vue.lireTexte("Fichier du domaine");
                    if (!f.isEmpty()) chargerDomaine(f);
                }
                case 6 -> {
                    if (session.estGestionnaire() || connexion()) menuGestionnaire();
                }
                default -> { return; }
            }
        }
    }

    private boolean connexion() {
        String id = vue.lireTexte("Identifiant");
        String mdp = vue.lireTexte("Mot de passe");
        Gestionnaire g = authentification.connecter(id, mdp);
        if (g == null) {
            vue.afficherErreur("identifiant ou mot de passe incorrect");
            return false;
        }
        session.connecter(g);
        vue.afficherMessage("Connecté : " + g.getNom() + ".");
        return true;
    }

    private void menuGestionnaire() {
        while (session.estGestionnaire()) {
            vue.afficherMenu("Espace gestionnaire", List.of("Ouvrir ou fermer un équipement", "Accessibilité depuis un point",
                    "Postes de secours", "Capacité des remontées et stratégies", "Historique des modifications",
                    "Retour au menu principal"), "Déconnexion");
            switch (vue.lireEntier("Votre choix", 0, 6)) {
                case 1 -> changerEtat();
                case 2 -> accessibilite();
                case 3 -> postesSecours();
                case 4 -> capacite();
                case 5 -> historique();
                case 6 -> { return; }
                default -> {
                    session.deconnecter();
                    vue.afficherMessage("Déconnecté.");
                }
            }
        }
    }

    // ------------------------------------------------------------------ usager

    private void consulter() {
        vue.afficherMenu("Consulter le domaine", List.of("Points", "Pistes", "Remontées", "Services"), "Retour");
        int c = vue.lireEntier("Votre choix", 0, 4);
        if (c == 0) return;
        Secteur s = null;
        if (c != 4) {
            String id = vue.lireTexte("Secteur (" + secteursDisponibles() + ", vide pour tous)").toUpperCase(Locale.ROOT);
            if (!id.isEmpty()) {
                s = domaine.getSecteur(id);
                if (s == null) { vue.afficherErreur("secteur " + id + " inconnu"); return; }
            }
        }
        List<String[]> l = new ArrayList<>();
        switch (c) {
            case 1 -> {
                for (Point p : domaine.getPoints())
                    if (s == null || p.getSecteur() == s)
                        l.add(new String[]{p.getId(), p.getNom(), p.getAltitude() + " m", p.getType().name(), p.getSecteur().getNom()});
                vue.afficherTableau(new String[]{"Id", "Nom", "Altitude", "Type", "Secteur"}, l);
            }
            case 2 -> {
                Niveau n = lireNiveau("Niveau (vide pour tous)");
                for (Piste p : domaine.getPistes())
                    if ((s == null || p.getOrigine().getSecteur() == s) && (n == null || p.getNiveau() == n))
                        l.add(new String[]{p.getId(), p.getNom(), p.getNiveau().name(), Format.entier(p.getLongueur()) + " m",
                                Format.min(p.getDuree()), p.estOuvert() ? "ouverte" : "fermée"});
                vue.afficherTableau(new String[]{"Id", "Piste", "Niveau", "Longueur", "Durée", "État"}, l);
            }
            case 3 -> {
                for (Remontee r : domaine.getRemontees())
                    if (s == null || r.getOrigine().getSecteur() == s)
                        l.add(new String[]{r.getId(), r.getNom(), r.getType().name(), Format.min(r.getDuree()),
                                Format.entier(r.getDebit()) + " pers/h", r.estOuvert() ? "ouverte" : "fermée"});
                vue.afficherTableau(new String[]{"Id", "Remontée", "Type", "Durée", "Débit", "État"}, l);
            }
            default -> {
                for (Service sv : domaine.getServices())
                    l.add(new String[]{sv.getId(), sv.getNom(), sv.getType().name(), sv.getPoint().getNom(), sv.estOuvert() ? "ouvert" : "fermé"});
                vue.afficherTableau(new String[]{"Id", "Service", "Type", "Point", "État"}, l);
            }
        }
    }

    private String secteursDisponibles() {
        List<String> l = new ArrayList<>();
        for (Secteur s : domaine.getSecteurs()) l.add(s.getId() + " = " + s.getNom());
        return String.join(", ", l);
    }

    private void rechercherItineraire() {
        vue.afficherTitre("Rechercher un itinéraire");
        Point dep = lirePoint("Départ", defaut());
        Point arr = lirePoint("Arrivée", null);
        while (arr == dep) {
            vue.afficherErreur("l'arrivée est le point de départ, choisissez une autre arrivée");
            arr = lirePoint("Arrivée", null);
        }
        CriteresRecherche c = vue.lireOuiNon("Définir des critères") ? lireCriteres(true) : CriteresRecherche.aucun();
        Itineraire it = recherche.plusRapide(dep, arr, c);
        vue.afficherItineraire(it);
        if (!it.existe()) expliquerAbsence(dep, arr, c);
    }

    /**
     * Explique pourquoi aucun itinéraire ne respecte les critères et propose une relance sans critères.
     */
    private void expliquerAbsence(Point dep, Point arr, CriteresRecherche c) {
        Itineraire libre = recherche.plusRapide(dep, arr, CriteresRecherche.aucun());
        if (!libre.existe()) {
            vue.afficherMessage("Explication : " + arr.getNom() + " n'est pas accessible depuis " + dep.getNom()
                    + " avec les équipements ouverts actuellement.");
            return;
        }
        if (!c.aDesContraintes()) return;
        Itineraire exclusions = recherche.plusRapide(dep, arr, new CriteresRecherche().niveauMax(c.getNiveauMax()));
        List<String> raisons = new ArrayList<>();
        if (!exclusions.existe() && c.getNiveauMax() != null)
            raisons.add("tous les chemins vers " + arr.getNom() + " passent par une piste plus difficile que " + c.getNiveauMax().name().toLowerCase(Locale.ROOT));
        if (c.getNbRemonteesMax() >= 0) raisons.add("le nombre de remontées est limité à " + c.getNbRemonteesMax());
        if (c.getDureeMax() >= 0) raisons.add("la durée est limitée à " + Format.min(c.getDureeMax()));
        if (!c.getRemonteesEvitees().isEmpty()) raisons.add("des types de remontées sont évités " + c.getRemonteesEvitees());
        vue.afficherMessage("Explication : " + String.join(" ; ", raisons) + ".");
        if (vue.lireOuiNon("Relancer la recherche sans critères")) vue.afficherItineraire(libre);
    }

    private void parcoursGlisse() {
        vue.afficherTitre("Parcours de glisse");
        Point dep = lirePoint("Départ", defaut());
        double duree = vue.lireReelPositif("Durée disponible en minutes", -1);
        boolean retour = vue.lireOuiNon("Revenir au point de départ");
        CriteresRecherche c = vue.lireOuiNon("Définir des critères") ? lireCriteres(false) : CriteresRecherche.aucun();
        ParcoursGlisse p = parcours.rechercher(dep, c, duree, retour);
        if (p == null && retour) {
            vue.afficherMessage("Aucun parcours ne permet de revenir à " + dep.getNom() + " en " + Format.min(duree) + ".");
            if (vue.lireOuiNon("Chercher un parcours sans retour au départ")) p = parcours.rechercher(dep, c, duree, false);
            else return;
        }
        if (p == null) vue.afficherMessage("Aucun parcours de glisse possible en " + Format.min(duree) + " depuis " + dep.getNom() + ".");
        else vue.afficherParcours(p);
    }

    private void multicritere() {
        vue.afficherTitre("Itinéraire multicritère");
        Point dep = lirePoint("Départ", defaut());
        Point arr = lirePoint("Arrivée", null);
        while (arr == dep) {
            vue.afficherErreur("l'arrivée est le point de départ, choisissez une autre arrivée");
            arr = lirePoint("Arrivée", null);
        }
        vue.afficherMenu("Profil", List.of("Comparer les profils rapide, prudent et peu de remontées", "Profil personnalisé"), "Retour");
        int c = vue.lireEntier("Votre choix", 0, 2);
        if (c == 0) return;
        if (c == 1) {
            List<Itineraire> l = recherche.multicritere(dep, arr, CriteresRecherche.aucun(),
                    List.of(ProfilMulticritere.rapide(), ProfilMulticritere.prudent(), ProfilMulticritere.peuDeRemontees()));
            if (l.isEmpty()) vue.afficherItineraire(Itineraire.aucun(dep, arr));
            vue.afficherMessage(l.size() + " itinéraire(s) non dominé(s) :");
            for (Itineraire it : l) vue.afficherItineraire(it);
            return;
        }
        double pd = lirePoids("Poids de la durée"), pf = lirePoids("Poids de la difficulté"), pr = lirePoids("Poids du nombre de remontées");
        try {
            vue.afficherItineraire(recherche.multicritere(dep, arr, CriteresRecherche.aucun(), new ProfilMulticritere("personnalisé", pd, pf, pr)));
        } catch (IllegalArgumentException e) {
            vue.afficherErreur("profil refusé : " + e.getMessage() + ". Recherche sur le critère durée.");
            vue.afficherItineraire(recherche.plusRapide(dep, arr, CriteresRecherche.aucun()));
        }
    }

    // ------------------------------------------------------------------ gestionnaire

    private void changerEtat() {
        vue.afficherTitre("Ouvrir ou fermer un équipement");
        String id = vue.lireTexte("Identifiant de la piste, de la remontée ou du service").toUpperCase(Locale.ROOT);
        Equipement e = domaine.getEquipement(id);
        if (e == null) { vue.afficherErreur("équipement " + id + " inconnu"); return; }
        vue.afficherMessage(e.getNom() + " est actuellement " + (e.estOuvert() ? "ouvert" : "fermé") + ".");
        Etat nouvel = vue.lireEntier("1 = ouvrir, 2 = fermer", 1, 2) == 1 ? Etat.OUVERT : Etat.FERME;
        Point ref = defaut();
        RapportAccessibilite avant = ref == null ? null : acces.analyser(ref);
        Modification m = domaine.changerEtat(id, nouvel, session.getGestionnaire());
        if (m == null) { vue.afficherMessage("Aucun changement : l'équipement est déjà dans cet état."); return; }
        vue.afficherMessage(String.format("%s : %s -> %s, le %s par %s.", e.getNom(), m.getAncienEtat(), m.getNouvelEtat(),
                m.getDateHeure().withNano(0).toString().replace('T', ' '), m.getAuteur()));
        if (ref != null) {
            List<Point> perdus = acces.comparer(avant, acces.analyser(ref));
            if (!perdus.isEmpty()) {
                List<String> n = new ArrayList<>();
                for (Point p : perdus) n.add(p.getNom());
                vue.afficherMessage("Attention, points devenus inaccessibles depuis " + ref.getNom() + " : " + String.join(", ", n));
            }
        }
        try {
            new SauvegardeEtat().enregistrer(domaine, fichierEtat(fichierDomaine));
        } catch (IOException ex) {
            vue.afficherErreur("sauvegarde de l'état impossible : " + ex.getMessage());
        }
    }

    private void accessibilite() {
        vue.afficherTitre("Accessibilité");
        vue.afficherRapport(acces.analyser(lirePoint("Point de référence", defaut())));
    }

    private void postesSecours() {
        vue.afficherTitre("Postes de secours");
        List<Point> existants = domaine.getPostesSecoursOuverts();
        List<String> n = new ArrayList<>();
        for (Point p : existants) n.add(p.getId());
        vue.afficherMessage("Postes existants (ouverts) : " + (n.isEmpty() ? "aucun" : String.join(", ", n)));
        int k = lireEntierStrict("Nombre total de postes souhaité (au moins 1)");
        if (k < Math.max(1, existants.size())) {
            vue.afficherErreur("il faut au moins " + Math.max(1, existants.size()) + " poste(s)");
            return;
        }
        vue.afficherMessage("Algorithme de Gonzalez (les postes existants sont gardés) :");
        vue.afficherPlan(postes.gonzalez(k, existants));
        if (k < domaine.getNbPoints() && domaine.getNbPoints() <= 30) {
            vue.afficherMessage("Contrôle par recherche exhaustive (sans contrainte de postes existants) :");
            vue.afficherPlan(postes.exhaustif(k));
        }
    }

    private void capacite() {
        vue.afficherTitre("Capacité des remontées");
        double aff = vue.lireReelPositif("Affluence de pointe en trajets par heure (vide = " + Format.entier(domaine.getAffluence()) + ")",
                domaine.getAffluence());
        AnalyseCapacite a = new AnalyseCapacite(graphe);
        vue.afficherSaturation(a.analyser("Situation actuelle", aff));
        while (true) {
            vue.afficherMenu("Stratégies d'amélioration", List.of("Augmenter le débit d'une remontée",
                    "Remplacer une remontée par un appareil plus rapide", "Doubler une remontée"), "Retour");
            int c = vue.lireEntier("Votre choix", 0, 3);
            if (c == 0) return;
            String id = vue.lireTexte("Identifiant de la remontée").toUpperCase(Locale.ROOT);
            if (!(domaine.getEquipement(id) instanceof Remontee)) { vue.afficherErreur("remontée " + id + " inconnue"); continue; }
            Strategie s = switch (c) {
                case 1 -> Strategie.augmenterDebit(id, (int) vue.lireReelPositif("Nouveau débit (pers/h)", -1));
                case 2 -> Strategie.remplacer(id, (int) vue.lireReelPositif("Débit du nouvel appareil (pers/h)", -1),
                        vue.lireReelPositif("Vitesse (m/s)", -1), vue.lireReelPositif("Attente (min)", -1));
                default -> Strategie.doubler(id);
            };
            vue.afficherSaturation(AnalyseCapacite.evaluer(domaine, s, aff));
            vue.afficherMessage("Le domaine chargé n'a pas été modifié.");
        }
    }

    private void historique() {
        vue.afficherTitre("Historique des modifications");
        List<String[]> l = new ArrayList<>();
        for (Modification m : domaine.getHistorique())
            l.add(new String[]{m.getDateHeure().withNano(0).toString().replace('T', ' '), m.getEquipement().getId(),
                    m.getEquipement().getNom(), m.getAncienEtat() + " -> " + m.getNouvelEtat(), String.valueOf(m.getAuteur())});
        vue.afficherTableau(new String[]{"Date", "Id", "Équipement", "Changement", "Auteur"}, l);
    }

    // ------------------------------------------------------------------ saisies

    private Point defaut() {
        if (session.getBorne() != null) return session.getBorne().getPoint();
        for (Point p : domaine.getPoints()) if (p.getType() == TypePoint.FRONT_DE_NEIGE) return p;
        return domaine.getPoints().isEmpty() ? null : domaine.getPoints().iterator().next();
    }

    private Point lirePoint(String question, Point defaut) {
        while (true) {
            String s = vue.lireTexte(question + " (identifiant, ? pour la liste" + (defaut != null ? ", vide = " + defaut.getId() : "") + ")");
            if (s.isEmpty() && defaut != null) return defaut;
            if (s.equals("?")) {
                List<String[]> l = new ArrayList<>();
                for (Point p : domaine.getPoints()) l.add(new String[]{p.getId(), p.getNom(), p.getSecteur().getNom()});
                vue.afficherTableau(new String[]{"Id", "Nom", "Secteur"}, l);
                continue;
            }
            Point p = domaine.getPoint(s.toUpperCase(Locale.ROOT));
            if (p == null) p = domaine.getPoint(s);
            if (p != null) return p;
            vue.afficherErreur("point « " + s + " » inconnu");
        }
    }

    private Niveau lireNiveau(String question) {
        while (true) {
            String s = vue.lireTexte(question + " (verte, bleue, rouge, noire)").toUpperCase(Locale.ROOT);
            if (s.isEmpty()) return null;
            try {
                return Niveau.valueOf(s);
            } catch (IllegalArgumentException e) {
                vue.afficherErreur("niveau « " + s + " » inconnu");
            }
        }
    }

    private CriteresRecherche lireCriteres(boolean complet) {
        CriteresRecherche c = new CriteresRecherche();
        if (complet && vue.lireEntier("Optimiser 1 = la durée, 2 = la distance", 1, 2) == 2) c.optimiser(Optimisation.DISTANCE);
        c.niveauMax(lireNiveau("Niveau maximal (vide = tous)"));
        while (true) {
            String s = vue.lireTexte("Types de remontées à éviter (" + String.join(", ", noms(TypeRemontee.values())) + ", séparés par des virgules, vide = aucun)");
            if (s.isEmpty()) break;
            try {
                for (String t : s.split(",")) c.eviter(TypeRemontee.valueOf(t.strip().toUpperCase(Locale.ROOT)));
                break;
            } catch (IllegalArgumentException e) {
                vue.afficherErreur("type de remontée inconnu dans « " + s + " »");
            }
        }
        if (complet) {
            String k = vue.lireTexte("Nombre maximal de remontées (vide = sans limite)");
            while (!k.isEmpty() && !k.matches("\\d+")) {
                vue.afficherErreur("« " + k + " » n'est pas un entier positif ou nul");
                k = vue.lireTexte("Nombre maximal de remontées (vide = sans limite)");
            }
            if (!k.isEmpty()) c.nbRemonteesMax(Integer.parseInt(k));
            double d = vue.lireReelPositif("Durée maximale en minutes (vide = sans limite)", 0);
            if (d > 0) c.dureeMax(d);
        }
        return c;
    }

    private static List<String> noms(Enum<?>[] v) {
        List<String> l = new ArrayList<>();
        for (Enum<?> e : v) l.add(e.name().toLowerCase(Locale.ROOT));
        return l;
    }

    private double lirePoids(String question) {
        while (true) {
            String s = vue.lireTexte(question + " (nombre positif ou nul)");
            try {
                double v = Double.parseDouble(s.replace(',', '.'));
                if (v >= 0) return v;
            } catch (NumberFormatException e) {
                // redemander
            }
            vue.afficherErreur("« " + s + " » n'est pas un poids valide");
        }
    }

    private int lireEntierStrict(String question) {
        return vue.lireEntier(question, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }
}
