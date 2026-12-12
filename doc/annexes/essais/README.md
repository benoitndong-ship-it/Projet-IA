# Annexe : essais abandonnés

Ce dossier rassemble le code que nous avons écrit puis retiré du programme final. Il sert d'annexe au plan de développement.

- Ce code **n'est pas compilé** avec le robot. Il est gardé pour montrer le travail fait et expliquer nos choix.
- Le code de référence reste `PROJECT@IA/src/robot`.
- La classe `Attrapeur` d'origine a été renommée `AttrapeurParPaliers` pour ne pas être confondue avec la classe finale. Le reste du code est d'origine.
- Certains essais dépendent d'anciennes versions des autres classes. Ils ne compilent donc plus tels quels.

## Récapitulatif

| N° | Essai | Fichiers | Période | Temps passé |
| --- | --- | --- | --- | --- |
| 1 | Affichage des capteurs sur le PC | `Graph.java`, `BarChart.java` | 28 sept. – 5 oct. | 2 à 3 h |
| 2 | Scan 360 envoyé au PC par Wi-Fi | `Scan360.java`, `PcScanReceiver.java`, `RecepteurScan.java` | 28 oct. – 7 déc. | compris dans les 8 à 12 h du scan |
| 3 | Scan piloté depuis le PC | `Scanner.java` | octobre | compris dans les 8 à 12 h du scan |
| 4 | Qualif « en brut » (carte seule) | `Qualif.java`, `QualifDroite.java` | novembre | presque rien : jamais mise en œuvre |
| 5 | Approche du palet par paliers | `AttrapeurParPaliers.java` | novembre | 2 h |
| 6 | Réglage automatique de la pince | aucun (supprimé) | novembre | 6 h (2 h pour l'écrire, 4 h de réparation sans succès) |
| 7 | Match avec départ au centre | `Match.java`, `MatchCentre.java`, `VerifMatch.java` | début déc. | 2 h |
| 8 | Classes rangées en sous-dossiers | pas de code gardé | 27 nov. – 1er déc. | 2 h |
| 9 | Essais sans fichier gardé | — | nov. – déc. | 1 h pour la dérive, le reste non chiffré |

Les dates viennent de l'historique GitHub quand elles y figurent.

---

## 1. Affichage des capteurs sur le PC

**Fichiers** : `Graph.java`, `BarChart.java` (ajoutés le 28 sept., supprimés le 28 oct.).

**Ce que ça faisait** : le PC interroge la brique à distance → lit la distance aux ultrasons → l'affiche en temps réel, en courbe (`Graph`) ou en barre de 0 à 1 m (`BarChart`). Les réglages étaient dans `graph.properties` et `chart.properties`.

**Pourquoi abandonné** : c'était un outil pour découvrir les capteurs. Il nous a montré la vraie difficulté : reconnaître un palet, ou un mur, dans les variations de distance. Il ne pouvait pas servir en match, où le robot ne doit recevoir aucune information extérieure.

**Ce qui en reste** : l'idée de regarder les mesures du capteur. Elle est devenue `Capteurs direct` dans le menu de `Main`, puis le fichier `scan.csv`.

## 2. Scan 360 envoyé au PC par Wi-Fi

**Fichiers** : `Scan360.java` (version du 28 oct.), `PcScanReceiver.java` (28 oct. – 10 nov.), `RecepteurScan.java` (16 nov. – 7 déc.).

**Qui** : essai mené par Lala Aicha.

**Ce que ça devait faire** : envoyer automatiquement chaque scan du robot vers l'ordinateur, pour l'analyser sans manipulation. Lancer le récepteur sur le PC → lancer le scan sur la brique → le robot tourne de 360° par pas de 10° → il envoie chaque mesure au PC par Wi-Fi (port 5555) → le PC les ajoute à un fichier CSV.

**Ce qui s'est passé** :
- 28 octobre : première version. `Scan360` (sur la brique) envoie les mesures, `PcScanReceiver` (sur le PC) les reçoit. L'adresse du PC est écrite en dur dans le code, avec une valeur d'exemple à remplacer.
- 10 novembre : `PcScanReceiver` est supprimé.
- 16 novembre : `RecepteurScan` le remplace côté PC. Mais à partir de cette date, le scan du robot n'envoie plus rien : les deux côtés n'ont plus jamais été reliés.

**Pourquoi abandonné** : l'envoi automatique devait simplifier l'analyse du scan. Nous n'avons pas réussi à le faire marcher, et nous y avons perdu du temps. À la place, le robot écrit ses mesures dans `scan.csv` sur la brique, et nous allions chercher ce fichier depuis l'ordinateur. C'était plus simple et ça marchait. `RecepteurScan` est resté dans le code final sans servir ; il a été retiré lors du nettoyage.

**Ce qui en reste** : le fichier `scan.csv` écrit par `Attrapeur` quand `Config.DEBUG_SCAN` est vrai.

## 3. Scan piloté depuis le PC

**Fichier** : `Scanner.java`.

**Ce que ça faisait** : le PC pilote le moteur et le capteur de la brique à distance → le robot balaie 360° → les mesures entre 3 cm et 1 m sont regroupées en « détections » (angle, distance).

**Pourquoi abandonné** : le programme tourne sur le PC, alors qu'en match le robot doit fonctionner seul sur sa brique, sans communication.

**Ce qui en reste** : l'idée de regrouper les mesures proches en un objet. Elle est devenue la détection des creux dans `Attrapeur`.

## 4. Qualif « en brut » (carte seule)

**Fichiers** : `Qualif.java`, `QualifDroite.java`.

**Ce que ça faisait** : seul le premier palet est scanné. Ensuite, tous les trajets sont calculés sur la carte, sans aucun capteur. Pour chaque palet : longer le couloir → se tourner vers le palet → ouvrir la pince → avancer → fermer → rejoindre le couloir en diagonale → rouler jusqu'à l'en-but → lâcher → reculer → demi-tour.

**Pourquoi abandonné** : cette version a été écrite mais jamais vraiment mise en œuvre. Le robot ne roule pas droit, il dérive : sans capteur, l'erreur s'accumule à chaque trajet et les palets sont manqués. Nous n'avons gardé « en dur » que le premier palet : il est juste devant, le robot va tout droit pour l'attraper, puis passe par un couloir pour marquer.

**Ce que ça nous a apporté** : ne pas avoir ce raccourci nous a obligés à rendre nos capteurs fiables. C'est finalement une force du robot. Le professeur nous a aussi conseillé de nous appuyer d'abord sur la vue (ultrasons). Il valorise l'usage des capteurs plutôt qu'un programme codé en dur.

**Ce qui en reste** : les couloirs, la diagonale vers un couloir et l'ordre des palets, repris dans `Competences` et `QualifCapteurs`.

## 5. Approche du palet par paliers

**Fichier** : `AttrapeurParPaliers.java` (classe `Attrapeur` d'origine).

**Ce que ça faisait** : balayer pour trouver le palet → avancer d'un palier → balayer de nouveau pour corriger la visée → recommencer jusqu'à être assez près → ouvrir la pince → avancer → fermer. Le cône du capteur fait environ 30° : à 60 cm, la direction du palet n'est connue qu'à 16 cm près. D'où l'idée de corriger en se rapprochant.

**Utilité** : simple à mettre en place une fois le scan 360 au point (2 h), et très utile : c'est cette idée de corriger la visée en se rapprochant qui a rendu la saisie fiable.

**Pourquoi remplacé** : chaque palier demandait un nouvel arrêt et un nouveau balayage. La version finale garde l'idée de re-viser, mais avec un scan continu pendant la rotation, l'angle lu sur les roues et corrigé du retard du capteur (244 ms).

**Ce qui en reste** : `balayer`, `plusProche` et la classe `Candidat`, réécrits dans `Attrapeur`.

## 6. Réglage automatique de la pince

**Fichier** : aucun, le code a été supprimé.

**Ce que ça faisait** : la pince devait se refermer en poussant jusqu'à sa butée, pour se recaler toute seule, quelle que soit sa position au lancement.

**Pourquoi abandonné** : l'essai devait régler un problème de pince, mais il en a créé d'autres. Après 2 h pour l'écrire et 4 h à essayer de le réparer, nous sommes revenus à la version simple. Un petit extrait de l'idée est dans `../code-non-utilise.md`.

**Ce que nous en retenons** : il faut toujours faire au plus simple.

**Ce qui en reste** : rien. La pince finale va à des positions fixes, avec le zéro pris au lancement (pince fermée).

## 7. Match avec départ au centre

**Fichiers** : `Match.java`, `MatchCentre.java`, `VerifMatch.java`.

**Ce que ça faisait** :
- `Match` : prendre le palet de départ → marquer → puis les lignes X = 210, 150, 90, le palet le plus proche d'abord. Il acceptait les trois départs : Y = 50, 100 (centre) ou 150.
- `MatchCentre` : lançait `Match` depuis le R du centre (Y = 100).
- `VerifMatch` : contrôles avant match (batterie, bouton, ouverture et fermeture de la pince), puis remise du robot en position de départ.

**Pourquoi abandonné** : le professeur nous a conseillé de partir sur un côté pour ne pas croiser le robot adverse. Nous avons donc gardé seulement `MatchDroite` et `MatchGauche`. `VerifMatch` devait faire les contrôles avant match de façon un peu automatique. Il a été abandonné : trop complexe et trop de bugs pour une vérification que nous pouvions faire nous-mêmes, à la main.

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

**Pourquoi abandonné** : à quelques jours de la compétition, nous avons eu peur de créer des bugs sans avoir le temps de les réparer. Nous avons préféré garder toutes les classes dans `robot`. Ce rangement reste important pour la lisibilité : nous le referons après la compétition.

## 9. Essais sans fichier gardé

| Essai | Ce que ça faisait | Pourquoi abandonné |
| --- | --- | --- |
| Correction de la dérive | Le robot dérive vers la gauche. Le professeur nous a proposé de faire tourner une roue un peu moins vite. | 1 h passée, puis abandonné faute de temps. Au même moment, nous avons essayé d'aller plus vite, comme les autres équipes : le robot faisait n'importe quoi. Nous avons gardé une vitesse basse pour la fiabilité, en sachant que nous n'aurions pas le premier but. Dans un match, en allant marquer le premier palet, le robot a poussé avec ses roues le 2e palet jusqu'à la cage adverse. Avec le recul, il aurait fallu régler une vitesse plus haute plus tôt dans le projet. |
| Croiser carte et scan (« fusion ») | Combiner la position calculée et ce que voit le scan pour se situer. | Le robot faisait des virages ou des scans absurdes. Retiré. |
| Repère sur le mur proche | Se recaler sur le mur latéral le plus proche. | Mêmes virages absurdes. Retiré. |
| Recalage sur la ligne noire | Corriger la position en passant sur la ligne noire du milieu du terrain. | Essayé, puis désactivé : le gris du terrain à l'ombre se confondait avec le noir. Le code a été supprimé lors du nettoyage. |
| Détection jusqu'à 90 cm | Voir les palets de plus loin. | Les palets 2 et 4 n'étaient plus détectés. Retour à 70 cm. |
| Contournement : retenter ou changer de couloir | Après un robot adverse, réessayer ou passer par un autre couloir. | L'évitement a été fait au dernier moment, sans temps pour aller plus loin. Gardé : attendre 2 s, puis contourner du côté libre. |

## Évolution de la saisie d'un palet

La façon d'attraper un palet a changé plusieurs fois :

1. **Par paliers** (essai n° 5) : scan → avancer d'un palier → nouveau scan pour corriger la visée → recommencer jusqu'à être assez près → saisir.
2. **Grand scan, puis petit scan** : scan complet sur 360° → aller vers le palet le plus proche → petit scan de visée → saisir. Nous l'avons utilisé au début pour nous entraîner. Il reste dans le menu de test (« Chercher palet »).
3. **Petit scan seul** : le robot, déjà tourné vers le palet, fait un petit scan devant lui, puis saisit. Abandonné, puis supprimé du code.
4. **Version finale** : le robot scanne pendant qu'il se tourne vers la position prévue du palet → se tourne vers l'objet trouvé → saisit.

## Évolution du bouton avant

Le bouton (capteur de toucher) au fond de la pince devait confirmer que le palet était bien pris.

1. **Au début, le bouton décidait** : le robot avançait jusqu'à ce que le bouton soit enfoncé. Le palet n'était considéré comme tenu que si le bouton restait enfoncé, et un bouton relâché en route voulait dire « palet perdu ».
2. **Les problèmes** : le bouton restait parfois bloqué enfoncé, s'enfonçait tout seul (la pince l'appuyait en s'ouvrant), ou ne s'enfonçait pas du tout. Dans ce dernier cas, le robot continuait d'avancer.
3. **Version finale, le bouton sert seulement de sécurité** : le robot avance de la distance mesurée par les ultrasons. Le bouton peut l'arrêter plus tôt, mais seulement s'il a d'abord été vu relâché, et après la moitié du trajet. Sinon, le palet est supposé tenu. L'ancien mode (réglage `UTILISER_BOUTON`) a été supprimé du code lors du nettoyage.

## Ce qui nous a manqué

Aucun de nos programmes ne savait jouer sur un terrain en désordre : palets déplacés, déjà pris ou éparpillés. Tous partaient d'une carte connue à l'avance. Nous ne nous sommes pas assez demandé comment se passerait un vrai match.
