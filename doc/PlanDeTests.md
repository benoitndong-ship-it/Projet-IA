# Plan de tests : robot ramasseur de palets

Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes.

Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha. Décembre 2026.

## Sommaire

1. Introduction
2. Objectifs et méthode
3. Documents de référence
4. Guide de lecture
5. Concepts de base
6. Ensemble des tests et ordre de passage
7. Tests unitaires
8. Tests d'intégration
9. Tests fonctionnels
10. Tests non réalisés
11. Vérification de la documentation
12. Annexes
13. Glossaire
14. Références

## 1. Introduction

Ce document rassemble les tests faits sur le robot pendant le projet. Pour chacun, il explique le but, la méthode, ce qu'on attendait et ce qu'on a obtenu. Il sert à montrer que le robot répond au cahier des charges, et à permettre à quelqu'un de reprendre le projet et de refaire les mêmes réglages.

Les tests sont classés en trois niveaux : les tests unitaires vérifient une seule fonction, les tests d'intégration vérifient plusieurs classes qui travaillent ensemble, et les tests fonctionnels vérifient le robot complet sur le terrain.

## 2. Objectifs et méthode

Le robot ne peut être testé que sur le vrai robot et le vrai terrain : nous n'avions pas de tests automatiques. Nous avons d'abord testé chaque fonction de base depuis le menu de tests (`Main`), puis réglé les valeurs de `Config` à partir des résultats. Nous avons ensuite testé les fonctions combinées, comme la recherche d'un palet ou le recalage sur les couleurs, et enfin lancé la qualification complète en comptant les palets marqués.

Le robot enregistre ses mesures dans des fichiers CSV sur la brique (`retard.csv`, `scan.csv`, `journal.csv`), que nous analysions ensuite sur l'ordinateur.

## 3. Documents de référence

Le cahier des charges (`doc/CahierDesCharges.md`, version 1 dans `doc/CahierDesCharges-v1.pdf`), la documentation interne (`README.md`), l'annexe des essais abandonnés (`doc/annexes/essais/`), le règlement de la compétition sur la page du cours, et les mesures du retard des ultrasons (`doc/tests/retard.csv`).

## 4. Guide de lecture

Pour savoir ce qui a été vérifié, il suffit de lire la partie 6 puis le tableau de la partie 9.3. Pour refaire les réglages sur un autre robot, il faut suivre les tests unitaires de la partie 7 dans l'ordre. Les limites du robot sont décrites dans la partie 10.

## 5. Concepts de base

Le repère du terrain va de X = 0 (notre mur) à X = 300 (le mur adverse) ; les palets sont aux croisements X = 90, 150, 210 et Y = 50, 100, 150. Le cap est la direction du robot en degrés, et le cap 0 correspond à la cage adverse.

Un scan est une rotation du robot pendant laquelle il mesure la distance aux ultrasons tous les quelques degrés. Dans un scan, un creux est une zone plus proche que ce qui l'entoure : un creux de la bonne largeur et à la bonne distance est un palet. Le retard du capteur est le temps entre le moment où il mesure et celui où le programme lit la valeur ; pendant ce temps, le robot continue de tourner. Le menu de tests est le programme `Main`, qui donne accès à chaque fonction séparément.

## 6. Ensemble des tests et ordre de passage

Les tests se font dans cet ordre, car chaque niveau s'appuie sur le précédent :

```
Tests unitaires                         Tests d'intégration              Tests fonctionnels
TU-01 Avancer, reculer ───┐
TU-02 Tourner ────────────┼──────────►  TI-01 Chercher un palet ───┐
TU-03 Distance ───────────┤             TI-02 Palet près d'un robot ├──► TF-01 Qualification
TU-04 Bouton ─────────────┤                                         │     TF-02 Compétition
TU-05 Couleurs ───────────┼──────────►  TI-03 Recalage couleurs ────┘
TU-06 Retard ultrasons ───┤
TU-07 Scan 360 ───────────┤
TU-08 Pince ──────────────┘
```

| Test | Niveau | Fait |
| --- | --- | --- |
| TU-01. Avancer et reculer | Unitaire | Oui |
| TU-02. Tourner et s'orienter | Unitaire | Oui |
| TU-03. Distance aux ultrasons | Unitaire | Oui |
| TU-04. Bouton | Unitaire | Oui |
| TU-05. Couleurs du sol | Unitaire | Oui |
| TU-06. Retard du capteur à ultrasons | Unitaire | Oui |
| TU-07. Scan 360 | Unitaire | Oui |
| TU-08. Pince | Unitaire | Oui |
| TI-01. Chercher et saisir un palet | Intégration | Oui |
| TI-02. Palet à côté d'un robot adverse | Intégration | Oui |
| TI-03. Recalage sur les lignes de couleur | Intégration | Oui |
| TF-01. Qualification complète | Fonctionnel | Oui |
| TF-02. Compétition | Fonctionnel | Oui |

## 7. Tests unitaires

### TU-01. Avancer et reculer

Ce test vérifie que le robot parcourt bien la distance demandée (classe `Deplacement`). Le robot est posé sur le terrain avec une batterie chargée, et on lance « Avancer 30cm » puis « Reculer 30cm » dans le menu. Le robot doit s'arrêter à 30 cm de son point de départ, en ligne droite, ce qu'on vérifie à la règle.

La distance est respectée avec un diamètre de roue de 5,6 cm. En revanche, le robot dérive vers la gauche sur les longs trajets, et cette dérive n'a pas été corrigée (voir l'annexe des essais). C'est pour cette raison que nous n'avons pas pu coder les trajets en dur : seul le premier palet est pris sans scan, parce qu'il est juste devant le robot. Tous les autres palets sont cherchés avec le scan.

### TU-02. Tourner et s'orienter

Ce test vérifie que le robot tourne bien de l'angle demandé (classe `Deplacement`), et suppose que TU-01 est validé. On pose un repère au sol pour voir l'orientation de départ, puis on lance « Tourner 180 », « Tourner 360 » et « Orienter cap 0 ». Après un tour complet, le robot doit revenir exactement dans sa direction de départ.

Le test est validé avec un demi-écart entre les roues de 6,1 cm, valeur vérifiée sur le terrain.

### TU-03. Distance aux ultrasons

Ce test vérifie que le capteur à ultrasons donne la bonne distance (`Capteurs.distanceCm`). On lance « Capteurs direct » dans le menu, on déplace un palet devant le robot et on compare la distance affichée avec la règle.

Le test est validé. C'est lui qui a fixé les limites de détection d'un palet, entre 32 et 70 cm : quand nous avons essayé d'aller jusqu'à 90 cm, les palets 2 et 4 n'étaient plus détectés.

### TU-04. Bouton

Ce test vérifie que le bouton au fond de la pince détecte un palet (`Capteurs.estTouche`). Avec « Capteurs direct », on appuie sur le bouton et la ligne « Touche » doit passer à vrai.

Le test est validé. En situation réelle, la pince enfonçait parfois le bouton en s'ouvrant. Le programme ne tient donc compte du bouton qu'après l'avoir vu relâché, et seulement après la moitié du trajet vers le palet.

### TU-05. Couleurs du sol

Ce test sert à régler les intervalles de couleur pour que le robot reconnaisse les lignes (`Capteurs.couleurSol`). Les mesures se font sur le vrai terrain, car les valeurs changent avec la lumière de la salle. Avec « Capteurs direct », on pose le robot sur chaque couleur, on note les valeurs rouge, vert et bleu, puis on en déduit un intervalle. À la fin, la ligne « Sol » doit afficher la bonne couleur sur chaque ligne, et « GRIS » ailleurs.

Le test est validé. Voici les intervalles retenus dans `Config` :

| Couleur | Rouge | Vert | Bleu |
| --- | --- | --- | --- |
| Blanc | > 0,15 | > 0,15 | > 0,15 |
| Jaune | 0,18 à 0,40 | 0,12 à 0,30 | 0 à 0,09 |
| Rouge | 0,10 à 0,25 | 0 à 0,06 | 0 à 0,05 |
| Vert | 0 à 0,09 | 0,08 à 0,18 | 0 à 0,07 |
| Bleu | 0 à 0,06 | 0 à 0,06 | 0,05 à 0,12 |

### TU-06. Retard du capteur à ultrasons

Le capteur à ultrasons met un peu de temps à donner sa mesure. Pendant ce temps, le robot continue de tourner, donc les palets trouvés par le scan sont décalés. Ce test mesure ce retard pour pouvoir le corriger (classe `TestRetard`).

On pose un palet seul à environ 50 cm devant le robot, sans autre objet à moins de 70 cm, puis on lance « Mesurer retard » dans le menu. Le robot balaie le palet vers la gauche, puis vers la droite, quatre fois. La moitié de l'écart entre l'angle trouvé à l'aller et celui trouvé au retour donne le retard. Ce test suppose que la rotation (TU-02) et la mesure de distance (TU-03) sont déjà validées.

Résultats (fichier `retard.csv`) :

| Essai | Aller | Retour | Retard |
| --- | --- | --- | --- |
| 1 | 15,2° | −6,2° | 238 ms |
| 2 | 15,1° | −6,1° | 236 ms |
| 3 | 14,6° | −7,1° | 241 ms |
| 4 | 15,4° | −8,1° | 261 ms |

Les valeurs sont proches d'un essai à l'autre. Nous avons retenu la moyenne, 244 ms, dans `Config`.

### TU-07. Scan 360

Ce test vérifie que le scan complet trouve les palets posés autour du robot (`Attrapeur.balayerTout`, `Scan360`), et suppose que TU-03 et TU-06 sont validés. On pose des palets à des distances connues, puis on lance « Scan 360 ». L'écran affiche le nombre de palets trouvés, puis l'angle et la distance des trois plus proches, qui doivent correspondre aux palets posés. Le profil de chaque scan est aussi enregistré dans `scan.csv`.

Le test est validé. Le scan complet sert de dernier recours en qualification et en match, quand le palet prévu n'est pas trouvé.

### TU-08. Pince

Ce test vérifie que la pince s'ouvre assez pour laisser passer un palet et se referme dessus (`Pince`, `ReglagePince`). La pince doit être fermée au lancement du programme, car sa position de départ devient le zéro.

On lance d'abord « Reglage pince » : GAUCHE ouvre de 30°, DROITE ferme de 30°, et ENTRÉE affiche l'angle atteint. On ouvre jusqu'à l'ouverture voulue et on note l'angle. On lance ensuite « Ouvrir pince » puis « Fermer pince », avec un palet en place : la pince doit s'ouvrir en grand, puis se refermer et tenir le palet.

Le test est validé, avec une ouverture de 1100°. Avant chaque match, la pince était remise en position fermée, à la main ou depuis la brique. Un réglage automatique de la pince a été essayé puis abandonné (voir l'annexe des essais).

## 8. Tests d'intégration

### TI-01. Chercher et saisir un palet

Ce test vérifie que le scan, les déplacements et la pince fonctionnent ensemble (`Attrapeur`, `Deplacement`, `Pince`, `Capteurs`). Il suppose que tous les tests unitaires sont validés. On pose un palet devant le robot, entre 32 et 70 cm, et on lance « Chercher palet ». Le robot fait un scan complet, se tourne vers le palet le plus proche, ouvre la pince, avance et la referme. Le palet doit être dans la pince.

Le test est validé.

### TI-02. Palet à côté d'un robot adverse

Ce test vérifie que le robot va chercher le palet sans foncer sur un robot posé juste à côté. On pose un palet et un robot immobile côte à côte, puis on lance la recherche du palet.

Le test a réussi : le robot a saisi le palet sans toucher l'autre robot. Dans le scan, un robot est trop large pour être pris pour un palet.

### TI-03. Recalage sur les lignes de couleur

Ce test vérifie que le robot corrige sa position en passant sur une ligne de couleur (`Competences`, `Capteurs`, `Deplacement`), et suppose que TU-01 et TU-05 sont validés. On fait rouler le robot à travers les lignes, avec une position estimée volontairement un peu fausse. Quand il lit trois fois la même couleur, il doit corriger X (vert, bleu, blanc) ou Y (jaune, rouge), à condition que la ligne soit à moins de 12 cm de sa position estimée.

Le test est validé. Une couleur lue au mauvais endroit est ignorée et comptée, et le nombre de couleurs ignorées s'affiche à l'écran en fin de partie.

## 9. Tests fonctionnels

### TF-01. Qualification complète

Ce test met le robot seul sur le terrain, avec les 9 palets à leur place, et vérifie tout l'enchaînement : prendre, marquer, recommencer (`QualifCapteursDroite` et `QualifCapteursGauche`). Le programme est lancé depuis l'ordinateur, avec le robot sur un point de départ, pince fermée, face à la cage adverse. On compte les palets marqués et le temps.

Lors de notre meilleur essai, le robot a marqué 5 palets en 2 min 30 s. Quand un petit bug survenait, il en marquait 4.

### TF-02. Compétition

En conditions réelles, l'équipe a fini première des qualifications, puis a gagné un match sur trois. Les matchs ont montré plusieurs faiblesses. À cause de la dérive, le robot a poussé avec ses roues le deuxième palet jusqu'à la cage adverse en allant marquer le premier. Après un temps mort, nous avons dû repartir du centre avec le programme du départ à droite : la carte du robot était décalée et il cherchait les palets au mauvais endroit. Plus généralement, le programme comptait sur la position prévue des palets et gérait mal un terrain en désordre.

### 9.3 Fonctions du cahier des charges et tests associés

| Fonction | Tests | Résultat |
| --- | --- | --- |
| 1. Déplacement | TU-01, TU-02, TI-03 | Réalisée, dérive non corrigée |
| 2. Détection | TU-03, TU-05, TU-06, TU-07, TI-02 | Réalisée |
| 3. Saisie des palets | TU-04, TU-08, TI-01 | Réalisée |
| 4. Transport des palets | TF-01 | Réalisée |
| 5. Dépôt des palets | TF-01 | Réalisée |
| 6. Stratégie | TF-01, TF-02 | Réalisée pour la qualif, insuffisante en match |
| 7. Fonctionnement autonome | TF-01, TF-02 | Réalisée |

### 9.4 Vérifications avant chaque match

Avant chaque qualification et chaque match, nous refaisions rapidement quelques contrôles à la main avec le menu de tests. Nous vérifiions que chaque câble était bien enfoncé sur le bon port, que les roues étaient resserrées et sans jeu, que le robot revenait dans sa direction de départ après « Tourner 360 » (TU-02), qu'il parcourait bien 30 cm avec « Avancer 30cm » (TU-01) et que « Scan 360 » trouvait bien les palets posés autour de lui (TU-07). Enfin, la pince était remise en position fermée avant de lancer le programme (TU-08).

Un programme de vérification automatique avait été commencé, puis abandonné : ces contrôles étaient plus simples et plus sûrs à la main (voir l'annexe des essais).

## 10. Tests non réalisés

Nous n'avons fait aucun match d'entraînement contre un autre robot avant la compétition, et c'est notre principal manque. L'évitement du robot adverse est codé (arrêt, attente de 2 secondes, contournement), mais il n'a jamais été testé contre un robot en mouvement. Nous avions eu l'idée de scanner un autre robot pour connaître sa « signature » aux ultrasons, mais nous ne l'avons pas fait. Enfin, le départ au centre et la reprise après un temps mort n'ont pas pu être testés, puisque la version finale ne les permet pas.

## 11. Vérification de la documentation

Nous avons comparé le README avec le code de `src/robot`. Les ports, les classes à lancer et les compétences décrites correspondent au code. Les écarts que nous avions trouvés entre les commentaires du code et son fonctionnement réel ont été corrigés lors du nettoyage du code, en décembre.

## 12. Annexes

Le fichier `doc/tests/retard.csv` contient les mesures brutes du test TU-06. Le dossier `doc/annexes/essais/` contient le code des essais abandonnés, avec les raisons de leur abandon.

## 13. Glossaire

EV3 : brique programmable LEGO Mindstorms qui pilote le robot.

leJOS : système qui permet de programmer la brique EV3 en Java.

Palet : objet à ramasser et à déposer dans l'en-but adverse.

En-but : zone derrière la ligne blanche, où il faut déposer les palets.

R de départ : une des trois positions de départ du robot (droite, centre, gauche).

Calibrage : réglage d'une valeur de `Config` à partir de mesures.

CSV : fichier texte en tableau, lisible dans un tableur.

## 14. Références

Page du projet de robotique sur le site du cours (planning, documents attendus, règlement). Modèle de plan de tests fourni par l'enseignant. Documentation de leJOS EV3.
