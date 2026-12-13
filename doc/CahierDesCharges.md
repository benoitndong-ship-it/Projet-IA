# Cahier des charges : robot ramasseur de palets

Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes.

Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha. Version 2 (finale), décembre 2026. La version 1 du 21 septembre est dans `doc/CahierDesCharges-v1.pdf`.

## Sommaire

1. Introduction
2. Guide de lecture
3. Maîtrise d'œuvre et maîtrise d'ouvrage
4. Concepts de base
5. Contexte et historique
6. Description de la demande
7. Contraintes
8. Déroulement du projet
9. Changements depuis la version 1
10. Glossaire
11. Références

## 1. Introduction

Ce document définit ce que le robot devait faire et sous quelles contraintes. Cette version 2 reprend la version 1 de septembre : elle corrige ses erreurs, complète les parties qui manquaient et indique, pour chaque fonction, si elle a été réalisée ou non. Les changements sont listés dans la partie 9.

## 2. Guide de lecture

La partie 6 décrit ce que le robot devait faire, et le tableau de la partie 6.3 indique ce qui a été réalisé. La partie 9 résume ce qui a changé depuis septembre.

## 3. Maîtrise d'œuvre et maîtrise d'ouvrage

La maîtrise d'ouvrage (le « client ») est l'équipe enseignante de l'UE, sous la responsabilité de Damien Pellier. La maîtrise d'œuvre (l'équipe qui réalise) est composée de Kondo Komlan François, Benoit Ndong, Ilan Moussa et Lala Aicha.

## 4. Concepts de base

Le terrain est un plateau sur lequel 9 palets sont posés aux croisements des lignes de couleur, avec un en-but à chaque bout, derrière une ligne blanche. Le robot doit ramasser les palets et les déposer dans l'en-but adverse. Il part d'un des trois points de départ (les « R ») : à droite, au centre ou à gauche.

En qualification, le robot joue seul sur le terrain. En match, deux robots jouent en même temps. Pour être homologué, le robot doit saisir et déposer les palets, et pas seulement les pousser.

## 5. Contexte et historique

Dans le cadre de l'UE d'intelligence artificielle de l'Université Grenoble Alpes, ce projet consiste à programmer un robot LEGO Mindstorms pour une compétition entre équipes. Le robot doit ramasser des palets sur un terrain et les déposer dans l'en-but adverse, pour obtenir le meilleur score possible.

Le projet met en pratique la programmation, la conception d'algorithmes et la résolution de problèmes. Il demande aussi une organisation en équipe, une planification et des tests réguliers.

Le sujet est défini par l'équipe pédagogique, et la compétition a lieu après 12 semaines de préparation. La structure du robot est fournie et ne peut pas être modifiée : le travail porte sur la programmation, la mise au point et la stratégie.

## 6. Description de la demande

### 6.1 Les objectifs

Le but est de développer un programme qui permet au robot de ramasser un maximum de palets et de les déposer dans l'en-but adverse, en un minimum de temps. Le robot doit se déplacer seul sur le terrain, détecter, saisir et transporter les palets, les déposer dans l'en-but adverse, et utiliser au mieux la durée des manches (5 minutes dans le règlement, 2 min 30 le jour de la compétition), en respectant le règlement.

### 6.2 Produit du projet

Le produit est un programme Java embarqué sur un robot LEGO Mindstorms EV3 de type Tribot. Le robot exécute sa stratégie seul, du coup d'envoi à la fin de la manche, avec ses moteurs, sa pince et ses capteurs. Le produit final comprend le programme, son code source et sa documentation interne.

### 6.3 Les fonctions du produit

| Fonction | État | Réalisation |
| --- | --- | --- |
| 1. Se déplacer vers les palets et vers l'en-but | Réalisée | `Deplacement`, avec les classes de leJOS. Le robot dérive un peu vers la gauche, ce qui n'a pas été corrigé. |
| 2. Détecter les palets avec les capteurs | Réalisée | Scan aux ultrasons pendant la rotation (`Attrapeur`), corrigé du retard du capteur. Couleur du sol pour se recaler. |
| 3. Saisir les palets avec la pince | Réalisée | `Attrapeur` et `Pince`. |
| 4. Transporter les palets jusqu'à l'en-but | Réalisée | Passage par un couloir libre quand un palet est sur le chemin. |
| 5. Déposer les palets dans l'en-but adverse | Réalisée | Le robot passe la ligne blanche avant de lâcher le palet. |
| 6. Enchaîner les saisies et les dépôts | En partie | Qualif : ordre fixe, puis palet le plus proche après un problème, scan complet en dernier recours. Match : ordre propre aux matchs et évitement simple. Non réalisé : départ au centre, reprise après un temps mort, jeu sur un terrain en désordre. |
| 7. Fonctionner seul pendant la manche | Réalisée | Le programme est lancé depuis l'ordinateur au coup d'envoi, puis le robot joue seul. |

Plusieurs fonctions ont été ajoutées en cours de projet, alors qu'elles n'étaient pas prévues en septembre : l'arrêt d'urgence par le bouton central (`ArretUrgence`), le recalage de la position sur les lignes de couleur et de l'orientation sur le mur des cages, l'évitement d'un robot adverse (arrêt, attente, contournement), un journal de chaque étape pour analyser les erreurs (`Journal`), et deux outils de réglage, pour le retard des ultrasons (`TestRetard`) et pour l'ouverture de la pince (`ReglagePince`).

### 6.4 Critères d'acceptabilité

La version 1 n'en contenait pas. Nous les avons ajoutés avec le résultat obtenu. Le robot devait être homologué, c'est-à-dire saisir et déposer les palets sans les pousser : c'est atteint. Il devait marquer des palets en qualification, seul sur le terrain : c'est atteint, avec 5 palets en 2 min 30 s lors de notre meilleur essai. Il devait jouer sans aucune intervention pendant la manche : c'est atteint. Enfin, il devait gagner des matchs : c'est atteint en partie, avec un match gagné sur trois.

## 7. Contraintes

### 7.1 Contraintes de coûts

Le projet n'a pas de budget, la seule ressource est le temps. Nous prévoyions d'avancer surtout pendant les 4 heures de séance par semaine. En réalité, il a fallu plusieurs après-midi en plus à la fin du projet (voir le plan de développement).

### 7.2 Contraintes de délais

| Échéance | Date |
| --- | --- |
| Cahier des charges | semaine 3 |
| Plan de développement | semaine 5 |
| Plan de tests | semaines 10 à 11 |
| Compétition | 7 décembre 2026 |
| Code source, documentation interne, rapport | 15 décembre 2026 |

### 7.3 Contraintes matérielles

Le robot LEGO Mindstorms EV3 est imposé, sans ajout ni modification. Les roues sont branchées sur les ports C (gauche) et A (droite), la pince sur le port D, le capteur à ultrasons sur S1, le bouton sur S3 et le capteur de couleur sur S4.

### 7.4 Autres contraintes

Le robot doit respecter le règlement de la compétition et rester autonome : il ne reçoit aucune information extérieure pendant un match. Il doit saisir et déposer les palets, et pas simplement les pousser. Le travail est suivi chaque semaine, et les documents doivent être rendus aux dates prévues.

## 8. Déroulement du projet

### 8.1 Planification

La semaine 3 est consacrée au cahier des charges (objectifs et analyse des besoins), la semaine 4 à la conception (architecture du programme, stratégie de déplacement et de collecte), et les semaines 5 à 9 au développement : programmation, essais sur le robot et amélioration de la stratégie. Les semaines 10 et 11 servent à l'intégration et au plan de tests, et la semaine 12 au code source, à la documentation interne et au rapport. Le déroulement réel, avec les heures passées, est dans le plan de développement.

### 8.2 Ressources

Les quatre membres de l'équipe se partagent la programmation, les tests, la mise au point et la rédaction. Les enseignants assurent le suivi du projet et fournissent les consignes et les ressources.

Côté matériel, nous disposons d'un robot LEGO Mindstorms EV3 de type Tribot avec ses moteurs, sa pince et ses capteurs, d'un ordinateur pour programmer et envoyer le programme, et d'un terrain avec des palets pour les essais. Côté logiciel, nous utilisons Eclipse avec le plugin leJOS, Java, la bibliothèque leJOS EV3 0.9.1 et son wiki.

### 8.3 Organisation

L'organisation prévue en septembre était la suivante : François et Benoit s'assurent du rendu sur GitHub et signalent le code mauvais ou incohérent ; les quatre membres échangent ensemble avec le professeur pendant les séances ; Ilan rédige le rapport final en parallèle. L'organisation réelle est décrite dans le plan de développement, partie « Organisation de l'équipe ».

## 9. Changements depuis la version 1

Le robot est un EV3, et non un NXT comme l'indiquait la version 1. L'état de chaque fonction a été ajouté (partie 6.3), ainsi que la liste des fonctions ajoutées en cours de projet. Les critères d'acceptabilité (6.4) et les ports du robot (7.3) ont été ajoutés, et les contraintes de délais (7.2), qui étaient vides, ont été complétées. Dans la planification (8.1), la ligne du plan de tests recopiait par erreur le texte du développement : elle a été corrigée. Dans l'organisation (8.3), « Lala fait le lien avec le professeur » a été remplacé, car en pratique les quatre membres échangeaient ensemble avec lui. La durée des manches a été précisée (6.1) : 2 min 30 le jour de la compétition, au lieu des 5 minutes du règlement. La numérotation, où le 3.2 apparaissait deux fois, a été corrigée. Enfin, le guide de lecture, la maîtrise d'œuvre et d'ouvrage, les concepts de base, le glossaire et les références ont été ajoutés.

## 10. Glossaire

EV3 : brique programmable LEGO Mindstorms qui pilote le robot.

leJOS : système qui permet de programmer la brique EV3 en Java.

En-but : zone derrière la ligne blanche, où il faut déposer les palets.

Scan : rotation du robot pendant laquelle il mesure les distances aux ultrasons.

Odométrie : calcul de la position du robot à partir de la rotation de ses roues.

## 11. Références

Page du projet de robotique sur le site du cours (planning, documents attendus, règlement). Modèle de cahier des charges fourni par l'enseignant. Documentation interne du projet (README).
