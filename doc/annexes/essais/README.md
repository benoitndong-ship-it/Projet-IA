# Annexe : essais abandonnés

Ce dossier rassemble le code que nous avons écrit puis retiré du programme final. Il sert d'annexe au plan de développement.

- Ce code **n'est pas compilé** avec le robot. Il est gardé pour montrer le travail fait et expliquer nos choix.
- Le code de référence reste `PROJECT@IA/src/robot`.
- Deux classes ont été renommées pour ne pas être confondues avec les classes finales : `Attrapeur` → `AttrapeurParPaliers`, `Pince` → `PinceButee`. Le reste du code est d'origine.
- Certains essais dépendent d'anciennes versions des autres classes. Ils ne compilent donc plus tels quels.

## Récapitulatif

| N° | Essai | Fichiers | Période | Temps passé |
| --- | --- | --- | --- | --- |
| 1 | Affichage des capteurs sur le PC | `Graph.java`, `BarChart.java` | 28 sept. – 5 oct. | à compléter |
| 2 | Scan 360 envoyé au PC par Wi-Fi | `Scan360.java`, `PcScanReceiver.java` | 28 oct. – 10 nov. | à compléter |
| 3 | Scan piloté depuis le PC | `Scanner.java` | à compléter | à compléter |
| 4 | Qualif « en brut » (carte seule) | `Qualif.java`, `QualifDroite.java` | à compléter | à compléter |
| 5 | Approche du palet par paliers | `AttrapeurParPaliers.java` | à compléter | à compléter |
| 6 | Réglage automatique de la pince | `PinceButee.java` | à compléter | à compléter |
| 7 | Match avec départ au centre | `Match.java`, `MatchCentre.java`, `VerifMatch.java` | début déc. | à compléter |
| 8 | Classes rangées en sous-dossiers | pas de code gardé | 27 nov. – 1er déc. | à compléter |
| 9 | Essais sans fichier gardé | — | nov. – déc. | à compléter |

Les dates viennent de l'historique GitHub quand elles y figurent.

---

## 1. Affichage des capteurs sur le PC

**Fichiers** : `Graph.java`, `BarChart.java` (ajoutés le 28 sept., supprimés le 28 oct.).

**Ce que ça faisait** : le PC interroge la brique à distance → lit la distance aux ultrasons → l'affiche en temps réel, en courbe (`Graph`) ou en barre de 0 à 1 m (`BarChart`). Les réglages étaient dans `graph.properties` et `chart.properties`.

**Pourquoi abandonné** : à compléter. C'était un outil pour découvrir les capteurs. Il ne pouvait pas servir en match, où le robot ne doit recevoir aucune information extérieure.

**Ce qui en reste** : l'idée de regarder les mesures du capteur. Elle est devenue `Capteurs direct` dans le menu de `Main`, puis le fichier `scan.csv`.

## 2. Scan 360 envoyé au PC par Wi-Fi

**Fichiers** : `Scan360.java` (version du 28 oct.), `PcScanReceiver.java` (28 oct. – 10 nov.).

**Ce que ça faisait** : lancer `PcScanReceiver` sur le PC → lancer `Scan360` sur la brique → le robot tourne de 360° par pas de 10° → il envoie chaque mesure au PC (port 5555) → le PC les enregistre dans un fichier CSV.

**Pourquoi abandonné** : à compléter. Le robot a ensuite écrit ses mesures directement sur la brique (`scan.csv`). Cela évite de dépendre du Wi-Fi.

**Ce qui en reste** : `RecepteurScan` dans le code final, qui fait le même travail côté PC. Aucune classe du robot ne lui envoie plus de données.

## 3. Scan piloté depuis le PC

**Fichier** : `Scanner.java`.

**Ce que ça faisait** : le PC pilote le moteur et le capteur de la brique à distance → le robot balaie 360° → les mesures entre 3 cm et 1 m sont regroupées en « détections » (angle, distance).

**Pourquoi abandonné** : à compléter. Le programme tourne sur le PC, alors qu'en match il doit tourner sur la brique.

**Ce qui en reste** : l'idée de regrouper les mesures proches en un objet. Elle est devenue la détection des creux dans `Attrapeur`.

## 4. Qualif « en brut » (carte seule)

**Fichiers** : `Qualif.java`, `QualifDroite.java`.

**Ce que ça faisait** : seul le premier palet est scanné. Ensuite, tous les trajets sont calculés sur la carte, sans aucun capteur. Pour chaque palet : longer le couloir → se tourner vers le palet → ouvrir la pince → avancer → fermer → rejoindre le couloir en diagonale → rouler jusqu'à l'en-but → lâcher → reculer → demi-tour.

**Pourquoi abandonné** : le robot ne roule pas droit, il dérive. Sans capteur, l'erreur s'accumule à chaque trajet et les palets sont manqués. Nous n'avons gardé « en dur » que le premier palet : il est juste devant, le robot va tout droit pour l'attraper, puis passe par un couloir pour marquer. Le professeur nous a aussi conseillé de nous appuyer d'abord sur la vue (ultrasons). Il valorise l'usage des capteurs plutôt qu'un programme codé en dur.

**Ce qui en reste** : les couloirs, la diagonale vers un couloir et l'ordre des palets, repris dans `Competences` et `QualifCapteurs`.

## 5. Approche du palet par paliers

**Fichier** : `AttrapeurParPaliers.java` (classe `Attrapeur` d'origine).

**Ce que ça faisait** : balayer pour trouver le palet → avancer d'un palier → balayer de nouveau pour corriger la visée → recommencer jusqu'à être assez près → ouvrir la pince → avancer → fermer. Le cône du capteur fait environ 30° : à 60 cm, la direction du palet n'est connue qu'à 16 cm près. D'où l'idée de corriger en se rapprochant.

**Pourquoi abandonné** : trop lent. Chaque palier demandait un nouvel arrêt et un nouveau balayage. Il a été remplacé par un scan continu pendant la rotation, avec l'angle lu sur les roues et corrigé du retard du capteur (244 ms).

**Ce qui en reste** : `balayer`, `plusProche` et la classe `Candidat`, réécrits dans `Attrapeur`.

## 6. Réglage automatique de la pince

**Fichier** : `PinceButee.java` (classe `Pince` d'origine).

**Ce que ça faisait** :
- **fermer** : pousser lentement jusqu'à la butée → s'arrêter quand le compteur du moteur ne bouge plus → reposer le zéro à cet endroit ;
- **ouvrir** : pousser jusqu'à la butée d'ouverture → revenir de 40° pour ne pas forcer dessus.

L'idée : la pince se recale toute seule, quelle que soit sa position au lancement.

**Pourquoi abandonné** : cet essai devait régler un problème de pince. Il ne l'a pas réglé et en a créé d'autres. Par exemple, une pince coincée contre la butée mettait plus de 150 ms à repartir et était prise pour bloquée. Après plusieurs heures dessus, nous sommes revenus à la version simple.

**Ce qui en reste** : dans la `Pince` finale, `mesurerOuvertureMax()` (jamais appelée) et la constante `MARGE_BUTEE`. La pince finale va simplement à des positions fixes, avec le zéro pris au lancement (pince fermée).

## 7. Match avec départ au centre

**Fichiers** : `Match.java`, `MatchCentre.java`, `VerifMatch.java`.

**Ce que ça faisait** :
- `Match` : prendre le palet de départ → marquer → puis les lignes X = 210, 150, 90, le palet le plus proche d'abord. Il acceptait les trois départs : Y = 50, 100 (centre) ou 150.
- `MatchCentre` : lançait `Match` depuis le R du centre (Y = 100).
- `VerifMatch` : contrôles avant match (batterie, bouton, ouverture et fermeture de la pince), puis remise du robot en position de départ.

**Pourquoi abandonné** : le professeur nous a conseillé de partir sur un côté pour ne pas croiser le robot adverse. Nous avons donc gardé seulement `MatchDroite` et `MatchGauche`. Pour `VerifMatch`, nous avons préféré une vérification à la main avant chaque match.

**Avec le recul, c'était une erreur.** En match, après un temps mort, nous avons dû repartir du centre avec le programme « droite ». La carte du robot était décalée de 50 cm et il cherchait les palets au mauvais endroit. `MatchCentre` nous aurait sans doute aidés.

**Ce qui en reste** : la carte des palets et leurs états (à prendre, marqué, absent, perdu), repris dans `QualifCapteurs`.

## 8. Classes rangées en sous-dossiers

**Pas de code gardé.**

**Ce que ça faisait** : ranger les classes en packages selon leur rôle :
- `robot.materiel` : `Pince`, `Capteurs`, `Deplacement` ;
- `robot.competences` : `Competences`, `Attrapeur`, `Journal`, `ArretUrgence` ;
- `robot.strategies` : `QualifCapteurs` ;
- `robot.reglages` : `TestRetard`, `Scan360`, `ReglagePince`.

Un autre essai a eu lieu le 1er décembre sur GitHub : `Capteurs` et `QualifCapteurs` sont passés dans un package `robot.capteurs`. `QualifCapteurs` est revenu dans `robot` le jour même.

**Pourquoi abandonné** : à quelques jours de la compétition, nous avons eu peur de créer des bugs. Nous avons préféré garder toutes les classes dans `robot`.

## 9. Essais sans fichier gardé

| Essai | Ce que ça faisait | Pourquoi abandonné |
| --- | --- | --- |
| Correction de la dérive | Le robot dérive vers la gauche. Le professeur nous a proposé de faire tourner une roue un peu moins vite. | Pas assez de temps pour le régler avant les matchs. Dans un match, en allant marquer le premier palet, le robot a poussé avec ses roues le 2e palet jusqu'à la cage adverse. |
| Croiser carte et scan (« fusion ») | Combiner la position calculée et ce que voit le scan pour se situer. | Le robot faisait des virages ou des scans absurdes. Retiré. |
| Repère sur le mur proche | Se recaler sur le mur latéral le plus proche. | Mêmes virages absurdes. Retiré. |
| Détection jusqu'à 90 cm | Voir les palets de plus loin. | Les palets 2 et 4 n'étaient plus détectés. Retour à 70 cm. |
| Contournement : retenter ou changer de couloir | Après un robot adverse, réessayer ou passer par un autre couloir. | Abandonné, raison à compléter. Gardé : attendre 2 s, puis contourner du côté libre. |

## Ce qui nous a manqué

Aucun de nos programmes ne savait jouer sur un terrain en désordre : palets déplacés, déjà pris ou éparpillés. Tous partaient d'une carte connue à l'avance. Nous ne nous sommes pas assez demandé comment se passerait un vrai match.
