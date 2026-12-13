# Annexe : essais abandonnés

Ce dossier rassemble le code que nous avons écrit puis retiré du programme final. Il sert d'annexe au plan de développement. Ce code n'est pas compilé avec le robot : il est gardé pour montrer le travail fait et expliquer nos choix. Le code final est dans `src/robot`.

La classe `Attrapeur` d'origine a été renommée `AttrapeurParPaliers` pour ne pas être confondue avec la classe finale ; le reste du code est d'origine. Certains essais dépendent d'anciennes versions des autres classes, et ne compilent donc plus tels quels.

## Récapitulatif

| N° | Essai | Fichiers | Période | Temps passé |
| --- | --- | --- | --- | --- |
| 1 | Affichage des capteurs sur le PC | `Graph.java`, `BarChart.java` | 28 sept. au 5 oct. | 2 à 3 h |
| 2 | Scan envoyé au PC par Wi-Fi | `Scan360.java`, `PcScanReceiver.java`, `RecepteurScan.java` | 28 oct. au 7 déc. | compris dans les 8 à 12 h du scan |
| 3 | Scan piloté depuis le PC | `Scanner.java` | octobre | compris dans les 8 à 12 h du scan |
| 4 | Qualif « en brut », avec la carte seule | `Qualif.java`, `QualifDroite.java` | novembre | presque rien |
| 5 | Approche du palet par paliers | `AttrapeurParPaliers.java` | novembre | 2 h |
| 6 | Réglage automatique de la pince | aucun (supprimé) | novembre | 6 h |
| 7 | Match avec départ au centre | `Match.java`, `MatchCentre.java`, `VerifMatch.java` | début décembre | 2 h |
| 8 | Classes rangées en sous-dossiers | aucun | 27 nov. au 1er déc. | 2 h |
| 9 | Essais sans fichier gardé | aucun | novembre et décembre | 1 h pour la dérive, le reste non chiffré |

Les dates viennent de l'historique GitHub quand elles y figurent.

## 1. Affichage des capteurs sur le PC

`Graph.java` et `BarChart.java` ont été ajoutés le 28 septembre et supprimés le 28 octobre. Le PC interrogeait la brique à distance, lisait la distance aux ultrasons et l'affichait en temps réel, sous forme de courbe ou de barre de 0 à 1 m.

C'était un outil pour découvrir le capteur. Il nous a montré la vraie difficulté du projet : reconnaître un palet, ou un mur, dans les variations de distance. Il ne pouvait pas servir en match, où le robot ne doit recevoir aucune information extérieure. L'idée de regarder les mesures du capteur est devenue le test « Capteurs direct » du menu, puis le fichier `scan.csv`.

## 2. Scan envoyé au PC par Wi-Fi

Cet essai a été mené par Lala Aicha. Il devait envoyer automatiquement chaque scan du robot vers l'ordinateur, pour l'analyser sans manipulation : on lance le récepteur sur le PC, puis le scan sur la brique ; le robot tourne sur lui-même et envoie chaque mesure au PC par Wi-Fi, qui l'ajoute à un fichier CSV.

La première version date du 28 octobre : `Scan360` envoyait les mesures depuis la brique, et `PcScanReceiver` les recevait sur le PC. L'adresse du PC était écrite en dur dans le code, avec une valeur d'exemple à remplacer. `PcScanReceiver` a été supprimé le 10 novembre, puis remplacé le 16 novembre par `RecepteurScan`. Mais à partir de cette date, le scan du robot n'envoyait plus rien, et les deux côtés n'ont plus jamais été reliés.

Nous n'avons pas réussi à faire marcher cet envoi automatique, et nous y avons perdu du temps. À la place, le robot écrit ses mesures dans `scan.csv` sur la brique, et nous allions chercher ce fichier depuis l'ordinateur, ce qui était plus simple et marchait. `RecepteurScan` est resté dans le code final sans servir, puis a été retiré lors du nettoyage.

## 3. Scan piloté depuis le PC

Avec `Scanner.java`, le PC pilotait à distance le moteur et le capteur de la brique. Le robot balayait 360°, et les mesures entre 3 cm et 1 m étaient regroupées en « détections » (un angle et une distance).

Le programme tournait sur le PC, alors qu'en match le robot doit fonctionner seul sur sa brique. L'idée de regrouper les mesures proches en un objet est devenue la détection des creux dans `Attrapeur`.

## 4. Qualif « en brut », avec la carte seule

Dans `Qualif.java` et `QualifDroite.java`, seul le premier palet était scanné. Tous les autres trajets étaient calculés sur la carte, sans capteur : longer le couloir, se tourner vers le palet, l'attraper, rejoindre le couloir, rouler jusqu'à l'en-but, lâcher, reculer, faire demi-tour.

Cette version a été écrite mais jamais vraiment mise en œuvre. Le robot ne roule pas droit : sans capteur, l'erreur s'accumule à chaque trajet et les palets sont manqués. Nous n'avons gardé en dur que le premier palet, qui est juste devant le robot. Ne pas avoir ce raccourci nous a obligés à rendre nos capteurs fiables, et c'est finalement une force du robot. Le professeur nous avait d'ailleurs conseillé de nous appuyer d'abord sur la vue, c'est-à-dire sur les ultrasons. Les couloirs, la diagonale vers un couloir et l'ordre des palets ont été repris dans `Competences` et `QualifCapteurs`.

## 5. Approche du palet par paliers

`AttrapeurParPaliers.java` balayait pour trouver le palet, avançait d'un palier, balayait de nouveau pour corriger la visée, et recommençait jusqu'à être assez près pour saisir. Le cône du capteur fait environ 30° : à 60 cm, la direction du palet n'est connue qu'à 16 cm près, d'où l'idée de corriger en se rapprochant.

Cette approche a pris 2 heures une fois le scan 360 au point, et elle a été très utile : c'est l'idée de corriger la visée en se rapprochant qui a rendu la saisie fiable. Elle a été remplacée parce que chaque palier demandait un nouvel arrêt et un nouveau balayage. La version finale garde l'idée, mais avec un scan continu pendant la rotation. Les méthodes `balayer` et `plusProche` et la classe `Candidat` ont été réécrites dans `Attrapeur`.

## 6. Réglage automatique de la pince

Le code de cet essai a été supprimé. La pince devait se refermer en poussant jusqu'à sa butée, pour se recaler toute seule, quelle que soit sa position au lancement.

L'essai devait régler un problème de pince, mais il en a créé d'autres. Après 2 heures pour l'écrire et 4 heures à essayer de le réparer, nous sommes revenus à la version simple : la pince va à des positions fixes, avec le zéro pris au lancement, pince fermée. Nous en retenons qu'il faut toujours faire au plus simple. Un petit extrait de l'idée est dans `../code-non-utilise.md`.

## 7. Match avec départ au centre

`Match.java` prenait le palet de départ, le marquait, puis traitait les lignes X = 210, 150 et 90 en commençant par le palet le plus proche. Il acceptait les trois départs, dont le centre (Y = 100), que `MatchCentre.java` lançait. `VerifMatch.java` faisait les contrôles avant match (batterie, bouton, ouverture et fermeture de la pince), puis remettait le robot en position de départ.

Le professeur nous a conseillé de partir sur un côté pour ne pas croiser le robot adverse, et nous n'avons donc gardé que `MatchDroite` et `MatchGauche`. `VerifMatch` a été abandonné, car il était trop complexe et posait trop de bugs pour une vérification que nous pouvions faire à la main.

Avec le recul, retirer le départ au centre était une erreur. En match, après un temps mort, nous avons dû repartir du centre avec le programme du départ à droite : la carte du robot était décalée de 50 cm et il cherchait les palets au mauvais endroit. `MatchCentre` nous aurait sans doute aidés. La carte des palets et leurs états ont été repris dans `QualifCapteurs`.

## 8. Classes rangées en sous-dossiers

Nous avons essayé de ranger les classes en packages selon leur rôle : le matériel (`Pince`, `Capteurs`, `Deplacement`), les compétences (`Competences`, `Attrapeur`, `Journal`, `ArretUrgence`), la stratégie (`QualifCapteurs`) et les réglages (`TestRetard`, `Scan360`, `ReglagePince`). Un autre essai, le 1er décembre sur GitHub, a déplacé `Capteurs` et `QualifCapteurs` dans un package `robot.capteurs`, et `QualifCapteurs` est revenu dans `robot` le jour même.

À quelques jours de la compétition, nous avons eu peur de créer des bugs sans avoir le temps de les réparer, et nous avons gardé toutes les classes dans `robot`. Ce rangement reste important pour la lisibilité.

## 9. Essais sans fichier gardé

La correction de la dérive nous a pris 1 heure. Le robot dérive vers la gauche. Une piste nous a été donnée tardivement : faire tourner une roue un peu moins vite que l'autre pour compenser. Nous avons abandonné faute de temps. Au même moment, nous avons essayé d'aller plus vite, comme les autres équipes, mais le robot faisait n'importe quoi : nous avons gardé une vitesse basse pour la fiabilité, en sachant que nous n'aurions pas le premier but. Dans un match, en allant marquer le premier palet, le robot a poussé avec ses roues le deuxième palet jusqu'à la cage adverse. Avec le recul, il aurait fallu régler une vitesse plus haute plus tôt dans le projet.

Nous avons aussi essayé de croiser la position calculée par les roues avec ce que voyait le scan, et de nous recaler sur le mur latéral le plus proche. Dans les deux cas, le robot faisait des virages ou des scans absurdes, et nous avons retiré ces essais.

Le recalage sur la ligne noire du milieu du terrain a été essayé, puis désactivé : le gris du terrain à l'ombre se confondait avec le noir. Son code a été supprimé lors du nettoyage.

Nous avons essayé de détecter les palets jusqu'à 90 cm pour les voir de plus loin, mais les palets 2 et 4 n'étaient plus détectés, et nous sommes revenus à 70 cm.

Enfin, pour le contournement du robot adverse, nous avions pensé à réessayer ou à passer par un autre couloir. L'évitement a été fait au dernier moment, sans temps pour aller plus loin : le robot attend 2 secondes, puis contourne du côté libre.

## Évolution de la saisie d'un palet

La façon d'attraper un palet a changé plusieurs fois. Nous avons commencé par l'approche par paliers (essai n° 5). Nous sommes ensuite passés à un grand scan sur 360°, suivi d'un déplacement vers le palet le plus proche et d'un petit scan de visée avant la saisie ; nous l'avons utilisé au début pour nous entraîner, et il reste dans le menu de test (« Chercher palet »). Nous avons aussi essayé un petit scan seul, le robot étant déjà tourné vers le palet, avant de l'abandonner. Dans la version finale, le robot scanne pendant qu'il se tourne vers la position prévue du palet, se tourne vers l'objet trouvé, puis le saisit.

## Évolution du bouton avant

Le bouton au fond de la pince devait confirmer que le palet était bien pris. Au début, c'est lui qui décidait : le robot avançait jusqu'à ce qu'il soit enfoncé, le palet n'était considéré comme tenu que si le bouton restait enfoncé, et un bouton relâché en route voulait dire que le palet était perdu.

Nous avons eu plusieurs problèmes : le bouton restait parfois bloqué, s'enfonçait tout seul quand la pince l'appuyait en s'ouvrant, ou ne s'enfonçait pas du tout, et le robot continuait alors d'avancer. Dans la version finale, le bouton ne sert plus que de sécurité : le robot avance de la distance mesurée par les ultrasons, et le bouton peut l'arrêter plus tôt, seulement s'il a d'abord été vu relâché et après la moitié du trajet. L'ancien mode a été supprimé du code lors du nettoyage.

## Ce qui nous a manqué

Aucun de nos programmes ne savait jouer sur un terrain en désordre, avec des palets déplacés, déjà pris ou éparpillés : tous partaient d'une carte connue à l'avance. Nous ne nous sommes pas assez demandé comment se passerait un vrai match.
