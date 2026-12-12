# Plan de développement — Robot ramasseur de palets

| Identification du document | |
| --- | --- |
| Projet | Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes |
| Document | Plan de développement : prévu et réel |
| Version | 1.0 |
| Date | décembre 2026 |
| Auteurs | Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha |

## Sommaire

1. [Introduction](#1-introduction)
2. [Le plan prévu](#2-le-plan-prévu)
3. [Le déroulement réel](#3-le-déroulement-réel)
4. [Écarts entre le prévu et le réel](#4-écarts-entre-le-prévu-et-le-réel)
5. [Le chiffrage : bilan des heures](#5-le-chiffrage--bilan-des-heures)
6. [Ce que nous referions autrement](#6-ce-que-nous-referions-autrement)
7. [Organisation de l'équipe](#7-organisation-de-léquipe)
8. [Annexe : travail non retenu dans le code final](#8-annexe--travail-non-retenu-dans-le-code-final)

---

## 1. Introduction

Ce document compare ce que nous avions prévu avec ce qui s'est réellement passé.

Nous n'avons pas rédigé de plan de développement détaillé en semaine 5. Le seul planning prévu est celui du cahier des charges (partie 4.1). Le déroulement réel est reconstruit à partir de l'historique GitHub, de nos fichiers et de nos souvenirs.

Les heures sont des **estimations faites après coup**. Elles sont approximatives.

## 2. Le plan prévu

Planning du cahier des charges (septembre 2026) :

| Semaine | Étape prévue | Fait ? |
| --- | --- | --- |
| 3 | Cahier des charges : objectifs, analyse des besoins | **Fait** |
| 4 | Conception : architecture du programme, stratégie de déplacement et de collecte | **En partie** : les grandes compétences ont été posées dans le cahier des charges, sans document de conception |
| 5 | Développement : programmation, essais sur le robot, amélioration de la stratégie | **Fait**, mais commencé lentement (installation des outils) |
| 5 | Plan de développement | **Pas fait** à cette date. Rédigé à la fin du projet (ce document) |
| 11 | Plan de tests | **Pas fait** à cette date. Les tests ont été faits, mais rédigés à la fin |
| 12 | Documentation interne + code source | **Fait en retard** : après la compétition |
| 12 | Rapport de projet | **En cours** |

Le cahier des charges prévoyait d'avancer surtout pendant les **4 heures de séance par semaine**.

## 3. Le déroulement réel

Les séances ont lieu le lundi. Les dates viennent de l'historique GitHub quand elles y figurent.

| Semaine du | Étape | Heures | Résultat | Commentaire |
| --- | --- | --- | --- | --- |
| 14 et 21 sept. | Cahier des charges, création du dépôt | 4 h | Fait | Nous a permis de nous représenter le travail et de poser les grandes compétences et les classes, pour un code structuré autour des mêmes fonctions. |
| 28 sept. | Affichage des capteurs sur le PC (`Graph`, `BarChart`) | 2 à 3 h | Abandonné | Prise en main du capteur à ultrasons. A montré la vraie difficulté : reconnaître un palet ou un mur dans les variations de distance. |
| octobre | Installation d'Eclipse, de Java et de leJOS 0.9.1 | environ 4 h | Fait | Grosses difficultés pour trouver les bonnes versions. Nous a beaucoup ralentis. Estimation très incertaine. |
| octobre – novembre | Scan aux ultrasons : piloté depuis le PC, puis envoyé au PC par Wi-Fi, puis continu pendant la rotation | 8 à 12 h | Fait (version finale) | La base du robot : sans le scan, il ne fait presque rien. Les deux premières versions ont servi à le mettre au point. |
| novembre | Qualif « en brut », avec la carte seule | presque rien | Jamais mise en œuvre | Le robot dérive trop. Ne pas avoir ce raccourci nous a obligés à rendre nos capteurs fiables. |
| novembre | Approche du palet par paliers | 2 h | Remplacée | Simple une fois le scan 360 au point. Très utile pour attraper le palet de façon fiable. |
| 16 nov. | Mesure du retard des ultrasons (`TestRetard`) | 1 h 30 | Fait | Nécessaire pour rendre le scan fiable : 244 ms. |
| 16 nov. | Réglage de l'ouverture de la pince (`ReglagePince`) | environ 3 h | Fait | Seulement 10 minutes vraiment utiles, pour trouver l'ouverture. Le reste a été du temps perdu. |
| novembre | Réglage automatique de la pince à butée | 6 h | Abandonné | 2 h pour l'écrire, 4 h à essayer de le réparer. Retour à la version simple. |
| novembre | Lecture des couleurs du sol | 45 min | Fait | Marche très bien. |
| novembre | Recalage sur les lignes de couleur | 1 h 15 | Fait | Très utile pour la règle de dépôt : ne pas lâcher le palet avant d'avoir dépassé la ligne blanche. L'effet du recalage sur la position est difficile à juger en match. |
| 25 nov. | Boucle complète (`Competences` + `QualifCapteurs`) | 4 h | Fait | Assemblage des compétences : la base du fonctionnement pour marquer. |
| 27 nov. – 1er déc. | Rangement des classes en sous-dossiers | 2 h | Abandonné | Peur de créer des bugs sans avoir le temps de les réparer. À refaire après la compétition. |
| 30 nov. | `Match`, `MatchCentre`, `VerifMatch` | 2 h | Retiré | Les contrôles avant match étaient trop complexes et trop buggés pour ce que nous pouvions faire à la main. Le départ au centre a été retiré avec eux, ce qui nous a manqué en match. |
| 30 nov. | Correction de la dérive | 1 h | Abandonné | Pas le temps. Essai d'une vitesse plus haute au même moment : le robot faisait n'importe quoi, vitesse gardée basse. |
| 30 nov. – 6 déc. | Préparation des matchs : `MatchDroite`, `MatchGauche`, ordre des palets, évitement, scan 360 en dernier recours, réglages | 16 h | Fait | Les 2 dernières séances et plusieurs après-midi. Tout a été utile, mais fait en urgence. |
| 7 déc. | Compétition | — | 1ers en qualification, 1 match gagné sur 3 | |
| 7 – 15 déc. | Documentation finale : README, annexe, plan de tests, plan de développement, rapport, cahier des charges | au moins 10 h | En cours | La documentation a été mise de côté pendant le projet. |

## 4. Écarts entre le prévu et le réel

1. **Le développement a démarré tard.** L'installation des outils a pris plusieurs semaines. Le scan, qui est la base du robot, n'a été au point qu'en novembre.
2. **Les phases d'intégration et de recette ont été écrasées.** Elles étaient prévues en semaines 10 et 11. En réalité, l'assemblage complet date du 25 novembre, et la stratégie de match a été faite dans les 7 derniers jours.
3. **Les documents n'ont pas suivi le planning.** Le plan de développement et le plan de tests n'ont pas été écrits aux dates prévues. Les tests ont pourtant bien été faits ; seule leur rédaction manquait.
4. **Les 4 heures par semaine n'ont pas suffi.** La dernière semaine a demandé plusieurs après-midi en plus des séances.
5. **Nous n'avons jamais fait de match d'entraînement.** Toute la mise au point visait la qualification, seul sur le terrain.

## 5. Le chiffrage : bilan des heures

| Catégorie | Heures |
| --- | --- |
| Cahier des charges | 4 h |
| Installation des outils | environ 4 h |
| Développement gardé dans le code final | environ 34 à 38 h |
| Travail abandonné ou perdu | environ 16 h |
| Documentation finale | au moins 10 h |
| **Total** | **environ 70 h** |

Le travail abandonné comprend la pince à butée (6 h), l'essentiel du réglage de la pince (environ 3 h), l'affichage sur le PC (2 à 3 h), le rangement en sous-dossiers (2 h), `MatchCentre` et `VerifMatch` (2 h) et la correction de la dérive (1 h).

**Notre chiffrage n'était pas bon.** Nous n'avions pas estimé le temps de chaque tâche : seulement un ordre des étapes. Nous avons sous-estimé :
- l'installation des outils ;
- le temps nécessaire pour rendre le scan fiable ;
- la préparation des matchs, très différente de la qualification.

Près d'un quart du temps total a servi à des essais abandonnés. Une partie était utile pour apprendre (l'affichage sur le PC, les premières versions du scan). L'autre partie aurait pu être évitée en restant simple (la pince à butée).

## 6. Ce que nous referions autrement

- **Faire au plus simple.** La pince à butée nous a coûté 6 h pour revenir au point de départ.
- **Traiter la dérive et la vitesse au début.** Un robot plus rapide et qui roule droit aurait ouvert d'autres stratégies, et peut-être le premier but en match.
- **Préparer les matchs, pas seulement la qualification.** Garder le départ au centre, prévoir une reprise après un temps mort, et faire des matchs d'entraînement.
- **Utiliser GitHub dès le début** : des commits réguliers, depuis le poste de chacun, et un dépôt rangé.
- **Écrire les documents au fil du projet**, aux dates prévues, au lieu de tout rédiger à la fin.

## 7. Organisation de l'équipe

| Membre | Conception et idées | Code | Tests | GitHub et documents |
| --- | --- | --- | --- | --- |
| **Lala Aicha** | Stratégie de qualif et de match (ordre des palets, scan 360 en dernier recours) | Compétences et stratégie : `Competences`, `QualifCapteurs`, programmes de lancement. Essai d'envoi automatique du scan par Wi-Fi (`RecepteurScan`, annexe des essais n° 2) | Qualif complète, réglages sur le terrain | Documentation interne, plan de développement |
| **Benoit Ndong** | Organisation des classes autour des grandes compétences | Déplacements et pince : `Deplacement`, `Pince`, `ReglagePince` | Déplacement, rotation, pince | Création et suivi du dépôt GitHub |
| **Kondo Komlan François** | Détection des palets par le scan, recalage sur les couleurs | Scan et saisie : `Attrapeur`, `Scan360`, `TestRetard` | Retard des ultrasons, scan, couleurs | Rédaction principale du cahier des charges, début de la documentation, suivi du dépôt, repérage du code incohérent, plan de tests |
| **Ilan Moussa** | Évitement du robot adverse, sécurité du robot | Capteurs et sécurité : `Capteurs`, `Config`, `ArretUrgence`, `Journal` | Capteurs, palet à côté d'un robot adverse | Rapport final |

**Travail commun.** Le cahier des charges a été rédigé surtout par François, avec l'aide du groupe. Tous les membres ont participé aux séances, aux discussions sur la stratégie et aux essais sur le terrain. Les idées ont été discutées ensemble avant d'être codées.

**Les commits sur GitHub.** La plupart des envois ont été faits depuis le compte de Lala (lgueye2006), parce que l'ordinateur d'Ilan n'avait pas accès à internet au fablab. Les commits ne reflètent donc pas la répartition réelle du travail. Le rangement du dépôt et la documentation finale ont été envoyés depuis le compte d'Ilan (Mackmoussv).

## 8. Annexe : travail non retenu dans le code final

Le code des essais abandonnés est dans `doc/annexes/essais/`. Pour chacun, la fiche donne ce qu'il faisait, le temps passé, pourquoi il a été retiré et ce qu'il en reste dans le code final.
