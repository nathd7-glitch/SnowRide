package snowride.donnees;

import snowride.modele.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.*;

/**
 * Lecture d'un fichier de domaine (format texte à sections, champs séparés par « ; »).
 * Le fichier est lu en une passe ; les lignes de chaque section sont gardées puis traitées dans l'ordre
 * points, pistes, remontées, services, bornes, pour que les références vers les points soient vérifiables.
 */
public class ChargeurDomaine {
    /** Crée un lecteur de fichiers de domaine. */
    public ChargeurDomaine() {
    }

    /** Nombre de champs attendu dans chaque section. */
    private static final Map<String, Integer> CHAMPS = new LinkedHashMap<>();
    static {
        CHAMPS.put("DOMAINE", 2);
        CHAMPS.put("PARAMETRES", 3);
        CHAMPS.put("SECTEURS", 2);
        CHAMPS.put("POINTS", 5);
        CHAMPS.put("PISTES", 8);
        CHAMPS.put("REMONTEES", 10);
        CHAMPS.put("SERVICES", 5);
        CHAMPS.put("BORNES", 2);
    }
    private static final List<String> OBLIGATOIRES = List.of("DOMAINE", "PARAMETRES", "POINTS", "PISTES", "REMONTEES");

    private String fichier;
    private int numeroLigne;
    private final List<String> avertissements = new ArrayList<>();
    private final Set<String> identifiants = new HashSet<>();

    /** Une ligne utile du fichier, avec son numéro. */
    private record Ligne(int no, String[] c) { }

    /**
     * Charge un domaine depuis un fichier.
     * @param chemin chemin du fichier
     * @return le domaine chargé, avec les durées calculées
     * @throws DonneesInvalidesException si le fichier est introuvable, mal formé ou incohérent
     */
    public DomaineSkiable charger(String chemin) throws DonneesInvalidesException {
        fichier = chemin;
        avertissements.clear();
        identifiants.clear();
        List<String> lignes;
        try {
            lignes = Files.readAllLines(Path.of(chemin), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new IncoherenceDonneesException("fichier introuvable : " + chemin, chemin, 0);
        } catch (IOException e) {
            throw new FormatFichierException("lecture impossible : " + e.getMessage(), chemin, 0);
        }
        Map<String, List<Ligne>> sections = new LinkedHashMap<>();
        String section = null;
        numeroLigne = 0;
        for (String brute : lignes) {
            numeroLigne++;
            String l = brute.replace("﻿", "").strip();
            if (l.isEmpty() || l.startsWith("#")) continue;
            if (l.startsWith("[")) {
                section = l.replace("[", "").replace("]", "").strip();
                if (!CHAMPS.containsKey(section)) throw format("section inconnue [" + section + "]");
                sections.putIfAbsent(section, new ArrayList<>());
                continue;
            }
            if (section == null) throw format("donnée en dehors d'une section");
            String[] c = l.split(";", -1);
            for (int i = 0; i < c.length; i++) c[i] = c[i].strip();
            if (c.length != CHAMPS.get(section))
                throw format(c.length + " champs au lieu de " + CHAMPS.get(section) + " dans [" + section + "]");
            sections.get(section).add(new Ligne(numeroLigne, c));
        }
        for (String s : OBLIGATOIRES)
            if (!sections.containsKey(s)) throw new IncoherenceDonneesException("section [" + s + "] manquante", fichier, 0);
        for (String s : CHAMPS.keySet()) sections.putIfAbsent(s, new ArrayList<>());

        List<Ligne> dom = sections.get("DOMAINE");
        DomaineSkiable d = new DomaineSkiable(dom.isEmpty() ? chemin : dom.get(0).c()[1]);
        lireParametres(d, sections.get("PARAMETRES"));
        for (Ligne l : sections.get("SECTEURS")) {
            numeroLigne = l.no();
            nouvelId(l.c()[0]);
            d.ajouterSecteur(new Secteur(l.c()[0], l.c()[1]));
        }
        lirePoints(d, sections.get("POINTS"));
        lirePistes(d, sections.get("PISTES"));
        lireRemontees(d, sections.get("REMONTEES"));
        lireServices(d, sections.get("SERVICES"));
        for (Ligne l : sections.get("BORNES")) {
            numeroLigne = l.no();
            nouvelId(l.c()[0]);
            d.ajouterBorne(new Borne(l.c()[0], point(d, l.c()[1])));
        }
        verifierCoherence(d);
        return d;
    }

    /**
     * Renvoie avertissements non bloquants du dernier chargement.
     * @return avertissements non bloquants du dernier chargement
     */
    public List<String> getAvertissements() { return Collections.unmodifiableList(avertissements); }

    private void lireParametres(DomaineSkiable d, List<Ligne> lignes) throws DonneesInvalidesException {
        for (Ligne l : lignes) {
            numeroLigne = l.no();
            String[] c = l.c();
            switch (c[0]) {
                case "vitesse" -> d.setVitesse(valeur(Niveau.class, c[1], "niveau"), positif(c[2], "vitesse"));
                case "affluence" -> d.setAffluence(positifOuNul(c[2], "affluence"));
                default -> throw format("paramètre « " + c[0] + " » inconnu");
            }
        }
        for (Niveau n : Niveau.values())
            if (!d.getVitesses().containsKey(n))
                throw new IncoherenceDonneesException("vitesse du niveau " + n + " manquante", fichier, 0);
    }

    private void lirePoints(DomaineSkiable d, List<Ligne> lignes) throws DonneesInvalidesException {
        for (Ligne l : lignes) {
            numeroLigne = l.no();
            String[] c = l.c();
            nouvelId(c[0]);
            TypePoint type = valeur(TypePoint.class, c[3], "type de point");
            Secteur s = d.getSecteur(c[4]);
            if (s == null) throw incoherence("secteur " + c[4] + " inconnu");
            d.ajouterPoint(new Point(c[0], c[1], (int) Math.round(positif(c[2], "altitude")), type, s));
        }
    }

    private void lirePistes(DomaineSkiable d, List<Ligne> lignes) throws DonneesInvalidesException {
        for (Ligne l : lignes) {
            numeroLigne = l.no();
            String[] c = l.c();
            nouvelId(c[0]);
            Point dep = point(d, c[2]), arr = point(d, c[3]);
            if (dep == arr) throw incoherence("la piste " + c[0] + " part et arrive au même point");
            Niveau niv = valeur(Niveau.class, c[4], "niveau");
            double lg = positif(c[5], "longueur");
            Etat etat = valeur(Etat.class, c[6], "état");
            boolean damee = ouiNon(c[7]);
            if (arr.getAltitude() >= dep.getAltitude())
                throw incoherence("la piste " + c[0] + " monte (" + dep.getAltitude() + " m -> " + arr.getAltitude() + " m)");
            Piste p = new Piste(c[0], c[1], dep, arr, niv, lg, etat, damee);
            p.calculerDuree(d.getVitesses());
            d.ajouterTroncon(p);
        }
    }

    private void lireRemontees(DomaineSkiable d, List<Ligne> lignes) throws DonneesInvalidesException {
        for (Ligne l : lignes) {
            numeroLigne = l.no();
            String[] c = l.c();
            nouvelId(c[0]);
            Point dep = point(d, c[2]), arr = point(d, c[3]);
            TypeRemontee type = valeur(TypeRemontee.class, c[4], "type de remontée");
            double lg = positif(c[5], "longueur");
            double v = positif(c[6], "vitesse");
            double att = positifOuNul(c[7], "attente");
            Etat etat = valeur(Etat.class, c[8], "état");
            double debit = positif(c[9], "débit");
            if (arr.getAltitude() <= dep.getAltitude())
                throw incoherence("la remontée " + c[0] + " descend (" + dep.getAltitude() + " m -> " + arr.getAltitude() + " m)");
            d.ajouterTroncon(new Remontee(c[0], c[1], dep, arr, type, lg, v, att, etat, (int) Math.round(debit)));
        }
    }

    private void lireServices(DomaineSkiable d, List<Ligne> lignes) throws DonneesInvalidesException {
        for (Ligne l : lignes) {
            numeroLigne = l.no();
            String[] c = l.c();
            nouvelId(c[0]);
            TypeService type = valeur(TypeService.class, c[2], "type de service");
            Point p = point(d, c[3]);
            Etat etat = valeur(Etat.class, c[4], "état");
            d.ajouterService(type == TypeService.POSTE_SECOURS ? new PosteSecours(c[0], c[1], p, etat)
                    : new Service(c[0], c[1], type, p, etat));
        }
    }

    /**
     * Vérifications globales non bloquantes : un point sans arc sortant est un piège possible.
     * @param d domaine chargé
     */
    private void verifierCoherence(DomaineSkiable d) {
        if (d.getTroncons().isEmpty()) avertissements.add("le domaine ne contient aucun tronçon");
        for (Point p : d.getPoints())
            if (p.getSortants().isEmpty() && !d.getTroncons().isEmpty())
                avertissements.add(p.getId() + " n'a aucun arc sortant");
    }

    // ----- outils de lecture

    private void nouvelId(String id) throws IncoherenceDonneesException {
        if (!identifiants.add(id)) throw incoherence("identifiant " + id + " en double");
    }

    private Point point(DomaineSkiable d, String id) throws IncoherenceDonneesException {
        Point p = d.getPoint(id);
        if (p == null) throw incoherence("point " + id + " inconnu");
        return p;
    }

    private double nombre(String v, String quoi) throws FormatFichierException {
        try {
            return Double.parseDouble(v.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw format(quoi + " « " + v + " » n'est pas un nombre");
        }
    }

    private double positif(String v, String quoi) throws DonneesInvalidesException {
        double x = nombre(v, quoi);
        if (x <= 0) throw incoherence(quoi + " doit être strictement positif (" + v + ")");
        return x;
    }

    private double positifOuNul(String v, String quoi) throws DonneesInvalidesException {
        double x = nombre(v, quoi);
        if (x < 0) throw incoherence(quoi + " ne peut pas être négatif (" + v + ")");
        return x;
    }

    private boolean ouiNon(String v) throws FormatFichierException {
        if (v.equalsIgnoreCase("OUI")) return true;
        if (v.equalsIgnoreCase("NON")) return false;
        throw format("valeur « " + v + " » au lieu de OUI ou NON");
    }

    private <E extends Enum<E>> E valeur(Class<E> type, String v, String quoi) throws FormatFichierException {
        try {
            return Enum.valueOf(type, v.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw format(quoi + " « " + v + " » inconnu");
        }
    }

    private FormatFichierException format(String m) { return new FormatFichierException(m, fichier, numeroLigne); }

    private IncoherenceDonneesException incoherence(String m) { return new IncoherenceDonneesException(m, fichier, numeroLigne); }
}
