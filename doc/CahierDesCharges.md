# Cahier des charges — Robot ramasseur de palets

| Identification du document | |
| --- | --- |
| Projet | Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes |
| Document | Cahier des charges |
| Version | 2.0 (finale, décembre 2026) |
| Version précédente | 1.0 du 21 septembre 2026 : `doc/CahierDesCharges.pdf` |
| Auteurs | Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha |
| Mots clés | robot EV3, leJOS, Java, palets, compétition, capteurs |

## Sommaire

1. [Introduction](#1-introduction)
2. [Guide de lecture](#2-guide-de-lecture)
3. [Maîtrise d'œuvre et maîtrise d'ouvrage](#3-maîtrise-dœuvre-et-maîtrise-douvrage)
4. [Concepts de base](#4-concepts-de-base)
5. [Contexte et historique](#5-contexte-et-historique)
6. [Description de la demande](#6-description-de-la-demande)
7. [Contraintes](#7-contraintes)
8. [Déroulement du projet](#8-déroulement-du-projet)
9. [Changements depuis la version 1](#9-changements-depuis-la-version-1)
10. [Glossaire](#10-glossaire)
11. [Références](#11-références)

---

## 1. Introduction

Ce document définit ce que le robot devait faire et sous quelles contraintes.

Cette version 2 reprend la version 1 du 21 septembre. Elle corrige ses erreurs, complète les parties manquantes et indique, pour chaque fonction, si elle a été **faite** ou **non implémentée**. Les changements sont listés dans la partie 9.

## 2. Guide de lecture

- **Pour savoir ce que le robot devait faire** : partie 6.
- **Pour savoir ce qui a été fait** : le tableau de la partie 6.3.
- **Pour voir ce qui a changé depuis septembre** : partie 9.

## 3. Maîtrise d'œuvre et maîtrise d'ouvrage

| Rôle | Qui |
| --- | --- |
| Maîtrise d'ouvrage (le « client ») | Les enseignants de l'UE, responsable : Damien Pellier |
| Maîtrise d'œuvre (l'équipe qui réalise) | Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha |

## 4. Concepts de base

- **Terrain** : plateau avec 9 palets posés aux croisements des lignes de couleur. Un en-but à chaque bout, derrière une ligne blanche.
- **Palet** : objet à ramasser, puis à déposer dans l'en-but adverse.
- **R de départ** : une des trois positions de départ du robot (droite, centre, gauche).
- **Qualification** : le robot joue seul sur le terrain.
- **Match** : deux robots jouent en même temps sur le même terrain.
- **Homologation** : test pour avoir le droit de participer. Le robot doit saisir et déposer les palets, pas seulement les pousser.

## 5. Contexte et historique

### 5.1 Contexte

Dans le cadre de l'UE de robotique de l'Université Grenoble Alpes, ce projet consiste à programmer un robot LEGO Mindstorms pour une compétition entre équipes.

Le robot doit ramasser des palets sur un terrain et les déposer dans l'en-but adverse, pour obtenir le meilleur score possible. Le projet met en pratique la programmation, la conception d'algorithmes et la résolution de problèmes. Il demande aussi une organisation en équipe, une planification et des tests réguliers.

### 5.2 Historique

Le sujet est défini par l'équipe pédagogique. La compétition a lieu après 12 semaines de préparation.

La structure du robot est fournie et ne peut pas être modifiée. Le travail porte donc sur la programmation, la mise au point et la stratégie.

## 6. Description de la demande

### 6.1 Les objectifs

Développer un programme qui permet au robot de ramasser un maximum de palets et de les déposer dans l'en-but adverse, en un minimum de temps.

Le programme doit :
- déplacer le robot de manière autonome sur le terrain ;
- détecter, saisir et transporter les palets ;
- déposer les palets dans l'en-but adverse ;
- optimiser les déplacements pendant les manches de 5 minutes ;
- respecter le règlement et les contraintes techniques.

### 6.2 Produit du projet

Un programme Java embarqué sur un robot LEGO Mindstorms **EV3** de type Tribot.

Le robot exécute sa stratégie seul, du coup d'envoi à la fin de la manche. Il utilise ses moteurs, sa pince et ses capteurs pour se déplacer, détecter les palets, les saisir et les déposer.

Le produit final comprend le programme, son code source et sa documentation interne.

### 6.3 Les fonctions du produit

| N° | Fonction | État | Comment elle est réalisée |
| --- | --- | --- | --- |
| 1 | **Déplacement** : aller vers les palets et vers l'en-but adverse | **Faite** | Classe `Deplacement`, avec les classes leJOS `MovePilot` et `OdometryPoseProvider`. Le robot dérive un peu vers la gauche : non corrigé. |
| 2 | **Détection** : trouver les palets avec les capteurs | **Faite** | Scan aux ultrasons pendant la rotation (`Attrapeur`), corrigé du retard du capteur. Couleur du sol pour se recaler. |
| 3 | **Saisie** des palets avec la pince | **Faite** | `Attrapeur.approcheFinale` et `Pince`. |
| 4 | **Transport** des palets jusqu'à l'en-but | **Faite** | Trajet par un couloir libre quand un palet est sur le chemin. |
| 5 | **Dépôt** dans l'en-but adverse | **Faite** | Le robot passe la ligne blanche avant de lâcher le palet. |
| 6 | **Stratégie** : enchaîner saisies et dépôts pour maximiser le score | **Faite en partie** | Qualification : ordre fixe des palets, puis le plus proche après un problème, scan 360 en dernier recours. Match : ordre de match et évitement simple. **Non implémenté** : départ au centre, reprise après un temps mort, jeu sur un terrain en désordre. |
| 7 | **Fonctionnement autonome**, sans information extérieure pendant la manche | **Faite** | Le programme est lancé depuis l'ordinateur au coup d'envoi, puis le robot joue seul. |

**Fonctions ajoutées en cours de projet** (absentes de la version 1) :

| Fonction | Classe |
| --- | --- |
| Arrêt d'urgence par le bouton central | `ArretUrgence` |
| Recalage de la position sur les lignes de couleur | `Competences` |
| Recalage de l'orientation sur le mur des cages | `Competences` |
| Évitement d'un robot adverse : arrêt, attente, contournement | `Competences` |
| Journal de chaque étape dans un fichier, pour analyser les erreurs | `Journal` |
| Outils de réglage : mesure du retard des ultrasons, ouverture de la pince | `TestRetard`, `ReglagePince` |

### 6.4 Critères d'acceptabilité

La version 1 n'en contenait pas. Ils sont ajoutés dans cette version, avec le résultat obtenu :

| Critère | Résultat |
| --- | --- |
| Être homologué : saisir et déposer les palets, sans les pousser | Atteint |
| Marquer des palets en qualification, robot seul | Atteint : 5 palets en 2 min 30 s au mieux |
| Jouer sans aucune intervention pendant la manche | Atteint |
| Gagner des matchs contre d'autres robots | En partie : 1 match gagné sur 3 |

## 7. Contraintes

### 7.1 Contraintes de coûts

Pas de budget. La seule ressource est le temps. Nous prévoyions d'avancer surtout pendant les 4 heures de séance par semaine. En réalité, il a fallu plusieurs après-midi en plus à la fin du projet (voir le plan de développement).

### 7.2 Contraintes de délais

| Échéance | Date prévue |
| --- | --- |
| Cahier des charges | semaine 3 |
| Plan de développement | semaine 5 |
| Plan de tests | semaine 10-11 |
| Compétition | 7 décembre 2026 |
| Code source, documentation interne, rapport | 15 décembre 2026 |

### 7.3 Contraintes matérielles

- Robot LEGO Mindstorms **EV3** imposé, sans ajout ni modification.
- Ports : roue gauche C, roue droite A, pince D, ultrasons S1, toucher S3, couleur S4.

### 7.4 Autres contraintes

- Respecter le règlement de la compétition.
- Le robot doit être autonome. Il ne reçoit aucune information extérieure pendant un match.
- Le robot doit saisir et déposer les palets dans l'en-but adverse, sans simplement les pousser.
- Suivi régulier du travail, évaluations hebdomadaires et documents rendus aux dates prévues.

## 8. Déroulement du projet

### 8.1 Planification

| Semaine | Étape |
| --- | --- |
| 3 | Cahier des charges : objectifs et analyse des besoins |
| 4 | Conception : architecture du programme, stratégie de déplacement et de collecte |
| 5 à 9 | Développement : programmation, essais sur le robot, amélioration de la stratégie |
| 10-11 | Intégration et plan de tests |
| 12 | Code source, documentation interne, rapport de projet |

Le déroulement réel, avec les heures passées, est dans `doc/PlanDeDeveloppement.md`.

### 8.2 Ressources

**Humaines**
- Les quatre membres de l'équipe : programmation, tests, mise au point et rédaction.
- Les enseignants : suivi du projet, consignes et ressources.

**Matérielles**
- Un robot LEGO Mindstorms EV3 de type Tribot, avec ses moteurs, sa pince et ses capteurs.
- Un ordinateur pour programmer et envoyer le programme au robot.
- Un terrain et des palets pour les essais.

**Logicielles et documentaires**
- Eclipse avec le plugin leJOS, et Java.
- La bibliothèque leJOS EV3 0.9.1.
- Le wiki de leJOS.
- Les consignes et ressources des enseignants.

### 8.3 Organisation

Organisation prévue en septembre :
- François et Benoit s'assurent du rendu sur GitHub et signalent le code mauvais ou incohérent.
- Les quatre membres échangent ensemble avec le professeur pendant les séances.
- Ilan rédige le rapport final en parallèle.

L'organisation réelle est décrite dans le plan de développement (partie « Organisation de l'équipe »).

## 9. Changements depuis la version 1

| Partie | Changement |
| --- | --- |
| Tout le document | Robot **EV3** et leJOS EV3, et non NXT. |
| 6.3 Fonctions | État de chaque fonction ajouté (faite, en partie, non implémentée). Fonctions ajoutées en cours de projet listées. |
| 6.4 Critères d'acceptabilité | Partie ajoutée. |
| 7.2 Contraintes de délais | Partie complétée (elle était vide). |
| 7.3 Contraintes matérielles | Ports du robot ajoutés. |
| 8.1 Planification | La ligne « Plan de tests » recopiait le texte du développement : corrigée. |
| 8.3 Organisation | « Lala fait le lien avec le professeur » remplacé : en pratique, les quatre membres échangeaient ensemble avec le professeur. |
| Numérotation | Le numéro 3.2 apparaissait deux fois : corrigé. |
| Nouvelles parties | Guide de lecture, maîtrise d'œuvre et d'ouvrage, concepts de base, glossaire, références. |

## 10. Glossaire

| Terme | Définition |
| --- | --- |
| EV3 | Brique programmable LEGO Mindstorms qui pilote le robot. |
| leJOS | Système qui permet de programmer la brique EV3 en Java. |
| En-but | Zone derrière la ligne blanche, où il faut déposer les palets. |
| Scan | Rotation du robot pendant laquelle il mesure les distances aux ultrasons. |
| Odométrie | Calcul de la position du robot à partir de la rotation de ses roues. |

## 11. Références

- Page du projet de robotique sur le site du cours : planning, documents attendus, règlement.
- Modèle de cahier des charges fourni par l'enseignant.
- Documentation interne du projet : `README.md`.
