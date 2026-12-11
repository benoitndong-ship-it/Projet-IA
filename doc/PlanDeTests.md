# Plan de tests — Robot ramasseur de palets

| Identification du document | |
| --- | --- |
| Projet | Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes |
| Document | Plan de tests |
| Version | 1.0 |
| Date | décembre 2026 |
| Auteurs | Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha |
| Mots clés | robot EV3, leJOS, tests unitaires, tests d'intégration, tests fonctionnels, calibrage |

## Sommaire

1. [Introduction](#1-introduction)
2. [Objectifs et méthodes](#2-objectifs-et-méthodes)
3. [Documents de référence](#3-documents-de-référence)
4. [Guide de lecture](#4-guide-de-lecture)
5. [Concepts de base](#5-concepts-de-base)
6. [Ensemble des tests et ordre de passage](#6-ensemble-des-tests-et-ordre-de-passage)
7. [Tests unitaires](#7-tests-unitaires)
8. [Tests d'intégration](#8-tests-dintégration)
9. [Tests fonctionnels](#9-tests-fonctionnels)
10. [Tests non réalisés](#10-tests-non-réalisés)
11. [Vérification de la documentation](#11-vérification-de-la-documentation)
12. [Annexes](#12-annexes)
13. [Glossaire](#13-glossaire)
14. [Références](#14-références)

---

## 1. Introduction

Ce document liste les tests faits sur le robot pendant le projet. Pour chaque test, il donne le but, la méthode, le résultat attendu et le résultat obtenu.

Il sert à deux choses :
- montrer que le robot répond au cahier des charges ;
- permettre à quelqu'un de reprendre le projet et de refaire les mêmes réglages.

Les tests sont classés en trois niveaux : unitaires (une fonction), intégration (plusieurs classes ensemble), fonctionnels (le robot complet sur le terrain).

## 2. Objectifs et méthodes

Le robot est un LEGO EV3 programmé en Java avec leJOS 0.9.1. Il ne peut être testé que sur le vrai robot et le vrai terrain : nous n'avions pas de tests automatiques.

Notre méthode :
1. tester chaque fonction de base depuis le menu de tests (`Main`) ;
2. régler les valeurs de `Config` à partir des résultats ;
3. tester les fonctions combinées (« Chercher palet », recalage sur les couleurs) ;
4. lancer la qualification complète et compter les palets marqués.

Les mesures du robot sont enregistrées dans des fichiers CSV sur la brique (`retard.csv`, `scan.csv`, `journal.csv`), puis analysées sur l'ordinateur.

## 3. Documents de référence

| Document | Emplacement |
| --- | --- |
| Cahier des charges | `doc/CahierDesCharges.md` (version 1 : `doc/CahierDesCharges.pdf`) |
| Documentation interne | `README.md` (racine du dépôt) |
| Essais abandonnés | `doc/annexes/essais/README.md` |
| Règlement de la compétition | page du projet sur le site du cours |
| Mesures du retard des ultrasons | `doc/tests/retard.csv` |

## 4. Guide de lecture

- **Pour comprendre ce qui a été vérifié** : lire la partie 6, puis le tableau de la partie 9.3.
- **Pour refaire les réglages** sur un autre robot : suivre les tests unitaires (partie 7) dans l'ordre.
- **Pour connaître les limites du robot** : lire la partie 10.

## 5. Concepts de base

- **Repère du terrain** : X va de notre mur (0 cm) au mur adverse (300 cm). Les palets sont aux croisements X = 90, 150, 210 et Y = 50, 100, 150.
- **Cap** : direction du robot en degrés. Cap 0 = face à la cage adverse.
- **Scan** : le robot tourne sur lui-même et mesure la distance aux ultrasons tous les quelques degrés.
- **Creux** : dans un scan, une zone plus proche que ce qui l'entoure. Un creux de la bonne largeur et à la bonne distance est un palet.
- **Retard du capteur** : temps entre le moment où le capteur mesure et celui où le programme lit la valeur. Pendant ce temps, le robot continue de tourner.
- **Menu de tests** : programme `Main`, lancé sur la brique, qui donne accès à chaque fonction séparément.

## 6. Ensemble des tests et ordre de passage

Les tests se font dans cet ordre, car chaque niveau s'appuie sur le précédent :

```
Tests unitaires                        Tests d'intégration            Tests fonctionnels
TU-01 Avancer / reculer ─┐
TU-02 Tourner ───────────┼──────────►  TI-01 Chercher palet ─────┐
TU-03 Distance (ultrasons)┤             TI-02 Palet près d'un robot├──► TF-01 Qualification complète
TU-04 Bouton ────────────┤                                        │     TF-02 Compétition
TU-05 Couleurs du sol ───┼──────────►  TI-03 Recalage couleurs ───┘
TU-06 Retard ultrasons ──┤
TU-07 Scan 360 ──────────┤
TU-08 Pince ─────────────┘
```

| Identifiant | Test | Niveau | Fait |
| --- | --- | --- | --- |
| TU-01 | Avancer et reculer | Unitaire | Oui |
| TU-02 | Tourner et s'orienter | Unitaire | Oui |
| TU-03 | Distance aux ultrasons | Unitaire | Oui |
| TU-04 | Bouton (capteur de toucher) | Unitaire | Oui |
| TU-05 | Couleurs du sol | Unitaire | Oui |
| TU-06 | Retard du capteur à ultrasons | Unitaire | Oui |
| TU-07 | Scan 360 | Unitaire | Oui |
| TU-08 | Pince | Unitaire | Oui |
| TI-01 | Chercher et saisir un palet | Intégration | Oui |
| TI-02 | Palet à côté d'un robot adverse | Intégration | Oui |
| TI-03 | Recalage sur les lignes de couleur | Intégration | Oui |
| TF-01 | Qualification complète | Fonctionnel | Oui |
| TF-02 | Compétition (qualification et matchs) | Fonctionnel | Oui |

---

## 7. Tests unitaires

### TU-01 — Avancer et reculer

- **Description** : vérifier que le robot parcourt la distance demandée. Classe testée : `Deplacement` (`avancer`, `reculer`).
- **Contraintes** : robot posé sur le terrain, batterie chargée. Mesure à la règle.
- **Dépendances** : aucune.
- **Procédure** : menu `Main` → « Avancer 30cm », puis « Reculer 30cm ».
  - Entrée : 30 cm.
  - Résultat attendu : le robot s'arrête à 30 cm de son point de départ, en ligne droite.
  - Critère de validation : écart mesuré à la règle.
- **Résultat** : la distance est respectée avec `DIAMETRE_ROUE = 5.6` cm. **Le robot dérive vers la gauche** sur les longs trajets. Cette dérive n'a pas été corrigée (voir annexe des essais, « Correction de la dérive »).
- **Conséquence sur la conception** : comme le robot ne roule pas droit, nous n'avons pas pu coder les trajets en dur. Seul le premier palet est pris sans scan : il est juste devant, le robot va tout droit pour l'attraper, puis passe par un couloir pour aller marquer. Tous les autres palets sont cherchés avec le scan.

### TU-02 — Tourner et s'orienter

- **Description** : vérifier que le robot tourne de l'angle demandé. Classe testée : `Deplacement` (`tourner`, `orienterVers`).
- **Contraintes** : sol plat. Repère au sol pour voir l'orientation de départ.
- **Dépendances** : TU-01.
- **Procédure** : menu `Main` → « Tourner 180 », « Tourner 360 », « Orienter cap 0 ».
  - Entrée : 180° et 360°.
  - Résultat attendu : après 360°, le robot revient exactement dans sa direction de départ.
  - Critère de validation : écart visible avec le repère au sol.
- **Résultat** : validé avec `DEMI_ECART_ROUES = 6.1` cm, valeur vérifiée sur le terrain.

### TU-03 — Distance aux ultrasons

- **Description** : vérifier que le capteur à ultrasons donne la bonne distance. Classe testée : `Capteurs.distanceCm()`.
- **Contraintes** : objet ou palet posé devant le robot.
- **Dépendances** : aucune.
- **Procédure** : menu `Main` → « Capteurs direct ». Déplacer un palet devant le robot et lire la ligne « Dist ».
  - Résultat attendu : la distance affichée suit la distance réelle.
  - Critère de validation : comparaison à la règle.
- **Résultat** : validé. Ce test a fixé les limites de détection d'un palet : **[32 ; 70] cm**. À 90 cm, les palets 2 et 4 n'étaient plus détectés.

### TU-04 — Bouton (capteur de toucher)

- **Description** : vérifier que le bouton à l'avant détecte un palet dans la pince. Classe testée : `Capteurs.estTouche()`.
- **Contraintes** : aucune.
- **Dépendances** : aucune.
- **Procédure** : menu `Main` → « Capteurs direct ». Appuyer sur le bouton et lire la ligne « Touche ».
  - Résultat attendu : « Touche » passe à vrai quand le bouton est enfoncé.
- **Résultat** : validé. En situation réelle, la pince enfonçait parfois le bouton à l'ouverture. Le programme ne tient donc compte du bouton qu'après l'avoir vu relâché, et après la moitié du trajet vers le palet.

### TU-05 — Couleurs du sol

- **Description** : régler les intervalles de couleur pour que le robot reconnaisse les lignes. Classe testée : `Capteurs.couleurSol()`.
- **Contraintes** : mesures sur le vrai terrain, sur chaque ligne. Les valeurs changent avec la lumière de la salle.
- **Dépendances** : aucune.
- **Procédure** : menu `Main` → « Capteurs direct ». Poser le robot sur chaque couleur, noter les valeurs R, V, B, puis en déduire un intervalle [min ; max].
  - Résultat attendu : la ligne « Sol » affiche la bonne couleur sur chaque ligne, et « GRIS » ailleurs.
- **Résultat** : validé. Intervalles retenus dans `Config` :

| Couleur | R | V | B |
| --- | --- | --- | --- |
| Blanc | > 0,15 | > 0,15 | > 0,15 |
| Jaune | [0,18 ; 0,40] | [0,12 ; 0,30] | [0 ; 0,09] |
| Rouge | [0,10 ; 0,25] | [0 ; 0,06] | [0 ; 0,05] |
| Vert | [0 ; 0,09] | [0,08 ; 0,18] | [0 ; 0,07] |
| Bleu | [0 ; 0,06] | [0 ; 0,06] | [0,05 ; 0,12] |

### TU-06 — Retard du capteur à ultrasons

- **Description** : mesurer le retard de lecture du capteur pendant une rotation. Sans correction, les palets trouvés par le scan sont décalés dans le sens de rotation. Classe de test : `TestRetard`.
- **Contraintes** : un palet seul, à environ 50 cm devant le robot. Rien d'autre à moins de 70 cm.
- **Dépendances** : TU-02, TU-03.
- **Procédure** : menu `Main` → « Mesurer retard ». Le robot balaie le palet vers la gauche, puis vers la droite, 4 fois.
  - Principe : le retard décale le palet dans le sens de rotation. La moitié de l'écart entre l'angle « aller » et l'angle « retour » donne le retard.
  - Sortie : `retard.csv`.
  - Critère de validation : des valeurs proches d'un essai à l'autre.
- **Résultat** : validé. Valeur retenue : `RETARD_ULTRASONS_MS = 244`.

| Essai | Angle aller | Angle retour | Retard |
| --- | --- | --- | --- |
| 1 | 15,2° | −6,2° | 238 ms |
| 2 | 15,1° | −6,1° | 236 ms |
| 3 | 14,6° | −7,1° | 241 ms |
| 4 | 15,4° | −8,1° | 261 ms |
| **Moyenne** | | | **244 ms** |

### TU-07 — Scan 360

- **Description** : vérifier que le scan complet trouve les palets autour du robot. Classes testées : `Attrapeur.balayerTout()`, `Scan360`.
- **Contraintes** : palets posés autour du robot, à des distances connues.
- **Dépendances** : TU-03, TU-06.
- **Procédure** : menu `Main` → « Scan 360 ».
  - Résultat attendu : l'écran affiche le nombre de palets trouvés, puis l'angle et la distance des 3 plus proches. Ils doivent correspondre aux palets posés.
  - Sortie : `scan.csv` (profil de chaque scan) quand `DEBUG_SCAN = true`.
- **Résultat** : validé. Le scan 360 sert de dernier recours en qualification et en match, quand le palet prévu n'est pas trouvé.

### TU-08 — Pince

- **Description** : vérifier que la pince s'ouvre assez pour laisser passer un palet et se ferme dessus. Classes testées : `Pince` (`ouvrir`, `fermer`), `ReglagePince`.
- **Contraintes** : la pince doit être **fermée au lancement du programme**, car sa position de départ devient le zéro.
- **Dépendances** : aucune.
- **Procédure** :
  1. Menu `Main` → « Reglage pince » : GAUCHE ouvre de 30°, DROITE ferme de 30°, ENTRÉE affiche l'angle atteint.
  2. Ouvrir jusqu'à l'ouverture voulue et noter l'angle.
  3. Menu `Main` → « Ouvrir pince », puis « Fermer pince », palet en place.
  - Résultat attendu : la pince s'ouvre en grand, puis se referme et tient le palet.
- **Résultat** : validé. Angle retenu : `ANGLE_PINCE_OUVERTE = 1100`°. Avant chaque match, la pince était remise en position fermée, à la main ou depuis la brique EV3.
- **Remarque** : un réglage automatique de la pince (fermeture jusqu'à la butée) a été essayé, puis abandonné car il créait plus de problèmes qu'il n'en réglait (voir annexe des essais, n° 6).

---

## 8. Tests d'intégration

### TI-01 — Chercher et saisir un palet

- **Description** : vérifier que le scan, les déplacements et la pince travaillent ensemble. Classes : `Attrapeur`, `Deplacement`, `Pince`, `Capteurs`.
- **Contraintes** : un palet posé devant le robot, à une distance comprise dans [32 ; 70] cm.
- **Dépendances** : TU-01 à TU-08.
- **Procédure** : menu `Main` → « Chercher palet ». Le robot fait un scan complet → se tourne vers le palet le plus proche → ouvre la pince → avance → ferme la pince.
  - Résultat attendu : le palet est dans la pince.
- **Résultat** : validé.

### TI-02 — Palet à côté d'un robot adverse

- **Description** : vérifier que le robot va chercher le palet et ne fonce pas sur un robot posé juste à côté.
- **Contraintes** : un robot immobile posé à côté du palet.
- **Dépendances** : TI-01.
- **Procédure** : poser le palet et le robot adverse côte à côte, puis lancer la recherche du palet.
  - Résultat attendu : le robot saisit le palet sans toucher l'autre robot.
- **Résultat** : **réussi**. Le robot a saisi le palet et n'a pas foncé sur le robot adverse. Un robot n'a pas la forme d'un palet dans le scan : il est trop large.

### TI-03 — Recalage sur les lignes de couleur

- **Description** : vérifier que le robot corrige sa position en passant sur une ligne de couleur. Classes : `Competences` (`rouler`, `recaler`), `Capteurs`, `Deplacement`.
- **Contraintes** : vrai terrain, avec ses lignes.
- **Dépendances** : TU-01, TU-05.
- **Procédure** : faire rouler le robot à travers les lignes. Avant le recalage, la position estimée est volontairement un peu fausse.
  - Résultat attendu : quand le robot lit 3 fois la même couleur, il corrige X (vert, bleu, blanc) ou Y (jaune, rouge), si la ligne est à moins de 12 cm de sa position estimée.
- **Résultat** : validé. Une couleur lue au mauvais endroit est ignorée et comptée (« Couleurs ignorees » à l'écran).

---

## 9. Tests fonctionnels

### TF-01 — Qualification complète

- **Description** : le robot seul sur le terrain, avec les 9 palets à leur place. Vérifie l'enchaînement complet : prendre, marquer, recommencer. Programmes : `QualifCapteursDroite` et `QualifCapteursGauche`.
- **Contraintes** : programme lancé depuis l'ordinateur. Robot posé sur un R de départ, pince fermée, face à la cage adverse.
- **Dépendances** : tous les tests unitaires et d'intégration.
- **Procédure** : lancer le programme et compter les palets marqués et le temps.
  - Résultat attendu : le plus de palets possible dans le temps du match (4 min 50 s dans le programme).
- **Résultat** : **5 palets en 2 min 30 s** lors de notre meilleur essai. **4 palets** quand un petit bug survenait.

### TF-02 — Compétition

- **Description** : conditions réelles, en qualification puis en match contre un autre robot.
- **Résultat** :
  - qualification : **1re place** ;
  - matchs : **1 gagné sur 3**.
- **Ce que les matchs ont montré** :
  - Dans un match, à cause de la dérive, le robot a poussé avec ses roues le 2e palet jusqu'à la cage adverse en allant marquer le premier.
  - Après un temps mort, nous avons dû repartir du centre avec le programme « départ droite ». La carte du robot était décalée et il cherchait les palets au mauvais endroit.
  - Le programme compte sur la position prévue des palets. Il gère mal un terrain en désordre.

### 9.3 Fonctions du cahier des charges et tests associés

| Fonction du cahier des charges | Tests | Résultat |
| --- | --- | --- |
| 1. Déplacement | TU-01, TU-02, TI-03 | Fait. Dérive non corrigée. |
| 2. Détection | TU-03, TU-05, TU-06, TU-07, TI-02 | Fait. |
| 3. Saisie des palets | TU-04, TU-08, TI-01 | Fait. |
| 4. Transport des palets | TF-01 | Fait. |
| 5. Dépôt des palets | TF-01 | Fait. |
| 6. Gestion de la stratégie | TF-01, TF-02 | Fait pour la qualification. Insuffisant en match (pas de départ au centre, pas de reprise). |
| 7. Fonctionnement autonome | TF-01, TF-02 | Fait. |

### 9.4 Vérifications avant chaque match

Avant chaque qualification et chaque match, nous refaisions rapidement quelques tests, à la main, avec le menu `Main` :

1. **Branchements** : chaque câble bien enfoncé, sur le bon port (roues C et A, pince D, ultrasons S1, bouton S3, couleur S4).
2. **Roues** : resserrées, sans jeu.
3. **Rotation** : « Tourner 360 » → le robot revient dans sa direction de départ (TU-02).
4. **Distance** : « Avancer 30cm » → le robot parcourt bien 30 cm (TU-01).
5. **Scan** : « Scan 360 » avec des palets autour → les palets sont bien trouvés (TU-07).
6. **Pince** : remise en position fermée avant de lancer le programme (TU-08).

Un programme de vérification automatique avait été commencé, puis abandonné : ces contrôles étaient plus simples et plus sûrs à la main (voir l'annexe des essais, n° 7).

## 10. Tests non réalisés

| Test | Pourquoi il manque |
| --- | --- |
| Match d'entraînement contre un autre robot | Pas fait avant la compétition. C'est notre principal manque. |
| Détection du robot adverse en mouvement | L'évitement est codé (arrêt, attente 2 s, contournement), mais n'a jamais été testé contre un robot qui bouge. Une idée n'a pas été faite : scanner un autre robot pour connaître sa « signature » aux ultrasons. |
| Départ au centre et reprise après un temps mort | Aucun programme ne le permet dans la version finale. |
| Contrôles avant match automatiques | Faits à la main (partie 9.4). Le programme `VerifMatch` a été abandonné (voir annexe des essais). |

## 11. Vérification de la documentation

Nous avons comparé le README (documentation interne) avec le code de `src/robot`.

- Les ports, les classes à lancer et les compétences décrites dans le README correspondent au code.
- Les écarts trouvés entre les commentaires du code et son fonctionnement réel sont listés dans la partie « Points à éclaircir » du README. Exemple : le commentaire de `Pince` parle d'une fermeture jusqu'à la butée, alors que le code va simplement à la position 0.

## 12. Annexes

- `doc/tests/retard.csv` : mesures brutes du test TU-06.
- `doc/annexes/essais/` : code des essais abandonnés, avec leurs raisons.

## 13. Glossaire

| Terme | Définition |
| --- | --- |
| EV3 | Brique programmable LEGO Mindstorms qui pilote le robot. |
| leJOS | Système qui permet de programmer la brique EV3 en Java. |
| Palet | Objet à ramasser et à déposer dans l'en-but adverse. |
| En-but | Zone derrière la ligne blanche, où il faut déposer les palets. |
| R de départ | Une des trois positions de départ du robot (droite, centre, gauche). |
| Ultrasons | Capteur qui mesure la distance devant le robot. |
| Calibrage | Réglage d'une valeur de `Config` à partir de mesures. |
| CSV | Fichier texte en tableau, lisible dans un tableur. |

## 14. Références

- Page du projet de robotique sur le site du cours (planning, documents attendus, règlement).
- Modèle de plan de tests fourni par l'enseignant.
- Documentation de leJOS EV3.
