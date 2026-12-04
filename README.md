# SnowRide - Le Collet d'Allevard

Projet de théorie des graphes, ING2 ECE Paris, 2026-2027. Équipe : Dieulouard, Elgrably, Cadoux.

## Organisation

| Dossier | Contenu |
|---|---|
| `src/snowride/modele` | domaine skiable, points, tronçons (pistes, remontées), services, gestionnaires |
| `src/snowride/donnees` | lecture des fichiers, sauvegarde de l'état, comptes, exceptions |
| `src/snowride/algo` | graphe, Dijkstra, itinéraires, parcours de glisse, accessibilité, postes de secours, capacité |
| `src/snowride/recherche` | critères et objets résultats |
| `src/snowride/controleur` | contrôleur MVC, session, `Main` |
| `src/snowride/vue` | interface `Vue` et vue console |
| `test/snowride` | 115 tests JUnit 5 : les 105 du plan de tests du livrable 4, plus 10 tests ajoutés (A25, A26, D01 à D08) |
| `donnees` | domaines réels (Collet d'Allevard, Chamrousse) et fictifs (mini exemple, fermetures, cas limites), fichiers faux, comptes, état |
| `lib` | JUnit 5 (`junit-platform-console-standalone`) |
| `doc/javadoc` | javadoc générée (aucun avertissement avec `-Xdoclint:all`) |

## Lancer le programme

Dans VS Code : ouvrir le dossier `SnowRide`, puis Exécuter et déboguer > « SnowRide (Collet d'Allevard) ».

En ligne de commande, depuis le dossier `SnowRide` :

```
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin snowride.controleur.Main donnees/collet_allevard.txt
```

Autre domaine réel : `java -cp bin snowride.controleur.Main donnees/chamrousse.txt`.

Comptes gestionnaires : `pisteur1` / `neige2026`, `secours1` / `secours2026`.

## Lancer les tests

Dans VS Code : vue Testing (fiole), bouton « Run Tests ».

En ligne de commande :

```
javac -encoding UTF-8 -cp lib/junit-platform-console-standalone.jar -d bin $(find src test -name "*.java")
java -jar lib/junit-platform-console-standalone.jar -cp bin --scan-classpath
```

Les tests doivent être lancés depuis la racine du projet (chemins `donnees/...`).
