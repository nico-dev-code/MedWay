# MedWay

Modélisation d'un réseau de centres de santé sous forme de graphe (Java, GraphStream),
projet de BUT Informatique.

Un district est un ensemble de centres (maternité, bloc opératoire, nutrition) reliés
par des routes ayant une fiabilité, une distance et une durée. Le programme charge un
district depuis un fichier CSV et affiche le graphe.

État : l'application est complète. Elle charge ou génère des districts, affiche le graphe,
calcule des itinéraires (Dijkstra, selon la durée ou la fiabilité) et des tournées de
véhicules (algorithme glouton, 1 ou 2 camions) via une interface Swing.

## Lancer le programme (Java 21)

    javac -cp "lib/*" -d bin src/MedWay/*.java src/modele/*.java src/vue/*.java
    java -cp "bin:lib/*" MedWay.MedWayApp

Sous Windows, remplace `bin:lib/*` par `bin;lib/*`. Lance les commandes depuis la
racine du projet : le programme lit `graphe5.csv` dans le dossier courant.

## Fichiers

- `src/modele` : District, Centre, Route, Itinéraire…
- `src/vue` : interface (en cours)
- `graphe1.csv` à `graphe5.csv` : réseaux d'exemple
