# Plan de développement : robot ramasseur de palets

Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes.

Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha. Décembre 2026.

## Sommaire

1. Introduction
2. Le plan prévu
3. Le déroulement réel
4. Écarts entre le prévu et le réel
5. Le chiffrage
6. Ce que nous referions autrement
7. Organisation de l'équipe
8. Annexe : travail non retenu dans le code final

## 1. Introduction

Ce document compare ce que nous avions prévu avec ce qui s'est réellement passé. Nous n'avons pas rédigé de plan de développement détaillé en semaine 5 : le seul planning prévu est celui du cahier des charges (partie 8.1). Le déroulement réel est reconstruit à partir de l'historique GitHub, de nos fichiers et de nos souvenirs. Les heures sont des estimations faites après coup, donc approximatives.

## 2. Le plan prévu

Voici le planning du cahier des charges de septembre, avec ce qui a été fait :

| Semaine | Étape prévue | Ce qui s'est passé |
| --- | --- | --- |
| 3 | Cahier des charges : objectifs, analyse des besoins | Fait |
| 4 | Conception : architecture du programme, stratégie | En partie : les grandes compétences ont été posées dans le cahier des charges, sans document de conception |
| 5 | Développement : programmation, essais, stratégie | Fait, mais commencé lentement à cause de l'installation des outils |
| 5 | Plan de développement | Pas fait à cette date, rédigé à la fin du projet (ce document) |
| 11 | Plan de tests | Les tests ont été faits, mais rédigés seulement à la fin |
| 12 | Documentation interne et code source | Fait en retard, après la compétition |
| 12 | Rapport de projet | Fait en retard, après la compétition |

Le cahier des charges prévoyait d'avancer surtout pendant les 4 heures de séance par semaine.

## 3. Le déroulement réel

Les séances ont lieu le lundi. Les dates viennent de l'historique GitHub quand elles y figurent.

| Semaine du | Étape | Heures | Résultat | Commentaire |
| --- | --- | --- | --- | --- |
| 14 et 21 sept. | Cahier des charges, création du dépôt | 4 h | Fait | Nous a permis de nous représenter le travail et de poser les grandes compétences et les classes, pour un code structuré autour des mêmes fonctions. |
| 28 sept. | Affichage des capteurs sur le PC (`Graph`, `BarChart`) | 2 à 3 h | Abandonné | Prise en main du capteur à ultrasons. A montré la vraie difficulté : reconnaître un palet ou un mur dans les variations de distance. |
| octobre | Installation d'Eclipse, de Java et de leJOS 0.9.1 | environ 4 h | Fait | Grosses difficultés pour trouver les bonnes versions. Nous a beaucoup ralentis. Estimation très incertaine. |
| octobre à novembre | Scan aux ultrasons : piloté depuis le PC, puis envoyé au PC par Wi-Fi, puis continu pendant la rotation | 8 à 12 h | Fait (version finale) | La base du robot : sans le scan, il ne fait presque rien. Les deux premières versions ont servi à le mettre au point. |
| novembre | Qualif « en brut », avec la carte seule | presque rien | Jamais mise en œuvre | Le robot dérive trop. Ne pas avoir ce raccourci nous a obligés à rendre nos capteurs fiables. |
| novembre | Approche du palet par paliers | 2 h | Remplacée | Simple une fois le scan 360 au point. Très utile pour attraper le palet de façon fiable. |
| 16 nov. | Mesure du retard des ultrasons (`TestRetard`) | 1 h 30 | Fait | Nécessaire pour rendre le scan fiable : 244 ms. |
| 16 nov. | Réglage de l'ouverture de la pince (`ReglagePince`) | environ 3 h | Fait | Seulement 10 minutes vraiment utiles, pour trouver l'ouverture. Le reste a été du temps perdu. |
| novembre | Réglage automatique de la pince à butée | 6 h | Abandonné | 2 h pour l'écrire, 4 h à essayer de le réparer. Retour à la version simple. |
| novembre | Lecture des couleurs du sol | 45 min | Fait | Marche très bien. |
| novembre | Recalage sur les lignes de couleur | 1 h 15 | Fait | Très utile pour la règle de dépôt : ne pas lâcher le palet avant d'avoir dépassé la ligne blanche. L'effet du recalage sur la position est difficile à juger en match. |
| 25 nov. | Boucle complète (`Competences` + `QualifCapteurs`) | 4 h | Fait | Assemblage des compétences : la base du fonctionnement pour marquer. |
| 27 nov. au 1er déc. | Rangement des classes en sous-dossiers | 2 h | Abandonné | Peur de créer des bugs sans avoir le temps de les réparer. À refaire après la compétition. |
| 30 nov. | `Match`, `MatchCentre`, `VerifMatch` | 2 h | Retiré | Les contrôles avant match étaient trop complexes et trop buggés pour ce que nous pouvions faire à la main. Le départ au centre a été retiré avec eux, ce qui nous a manqué en match. |
| 30 nov. | Correction de la dérive | 1 h | Abandonné | Pas le temps. Essai d'une vitesse plus haute au même moment : le robot faisait n'importe quoi, vitesse gardée basse. |
| 30 nov. au 6 déc. | Préparation des matchs : `MatchDroite`, `MatchGauche`, ordre des palets, évitement, scan 360 en dernier recours, réglages | 16 h | Fait | Les 2 dernières séances et plusieurs après-midi. Tout a été utile, mais fait en urgence. |
| 7 déc. | Compétition | | 1ers en qualification, 1 match gagné sur 3 | |
| 7 au 15 déc. | Documentation finale : README, annexe, plan de tests, plan de développement, rapport, cahier des charges | au moins 10 h | En cours | La documentation a été mise de côté pendant le projet. |

## 4. Écarts entre le prévu et le réel

Le développement a démarré tard. L'installation des outils a pris plusieurs semaines, et le scan, qui est la base du robot, n'a été au point qu'en novembre.

Les phases d'intégration et de recette, prévues en semaines 10 et 11, ont été écrasées : l'assemblage complet date du 25 novembre, et la stratégie de match a été faite dans les sept derniers jours. Les 4 heures de séance par semaine n'ont pas suffi, et la dernière semaine a demandé plusieurs après-midi en plus.

Les documents n'ont pas suivi le planning. Le plan de développement et le plan de tests n'ont pas été écrits aux dates prévues, même si les tests ont bien été faits. Enfin, nous n'avons jamais fait de match d'entraînement : toute la mise au point visait la qualification, avec le robot seul sur le terrain.

## 5. Le chiffrage

| Catégorie | Heures |
| --- | --- |
| Cahier des charges | 4 h |
| Installation des outils | environ 4 h |
| Développement gardé dans le code final | environ 34 à 38 h |
| Travail abandonné ou perdu | environ 16 h |
| Documentation finale | au moins 10 h |
| Total | environ 70 h |

Le travail abandonné comprend la pince à butée (6 h), l'essentiel du réglage de la pince (environ 3 h), l'affichage sur le PC (2 à 3 h), le rangement en sous-dossiers (2 h), le départ au centre et les contrôles avant match (2 h) et la correction de la dérive (1 h).

Notre chiffrage n'était pas bon : nous avions seulement un ordre des étapes, sans estimer le temps de chaque tâche. Nous avons sous-estimé l'installation des outils, le temps nécessaire pour rendre le scan fiable et la préparation des matchs, très différente de celle de la qualification. Près d'un quart du temps total est parti dans des essais abandonnés. Une partie était utile pour apprendre, comme l'affichage sur le PC ou les premières versions du scan ; l'autre aurait pu être évitée en restant simple, comme la pince à butée.

## 6. Ce que nous referions autrement

Nous ferions au plus simple : la pince à butée nous a coûté 6 heures pour revenir au point de départ. Nous traiterions la dérive et la vitesse dès le début, car un robot plus rapide et qui roule droit aurait ouvert d'autres stratégies, et peut-être le premier but en match. Nous préparerions les matchs, et pas seulement la qualification, en gardant le départ au centre, en prévoyant une reprise après un temps mort et en faisant des matchs d'entraînement. Nous utiliserions GitHub dès le début, avec des commits réguliers depuis le poste de chacun et un dépôt rangé. Enfin, nous écririons les documents au fil du projet, aux dates prévues, au lieu de tout rédiger à la fin.

## 7. Organisation de l'équipe

Lala Aicha a travaillé sur la stratégie de qualification et de match (l'ordre des palets, le scan complet en dernier recours). Elle a codé les compétences et la stratégie (`Competences`, `QualifCapteurs` et les programmes de lancement) et a mené l'essai d'envoi automatique du scan par Wi-Fi (`RecepteurScan`, annexe des essais n° 2). Elle a testé la qualification complète et fait les réglages sur le terrain, et a participé à la documentation interne et au plan de développement.

Benoit Ndong a travaillé sur l'organisation des classes autour des grandes compétences. Il a codé les déplacements et la pince (`Deplacement`, `Pince`, `ReglagePince`) et a testé le déplacement, la rotation et la pince. Il a créé le dépôt GitHub et en a assuré le suivi.

Kondo Komlan François a travaillé sur la détection des palets par le scan et sur le recalage avec les couleurs. Il a codé le scan et la saisie (`Attrapeur`, `Scan360`, `TestRetard`) et a testé le retard des ultrasons, le scan et les couleurs. Il a rédigé l'essentiel du cahier des charges, lancé la documentation, suivi le dépôt en repérant le code incohérent, et travaillé sur le plan de tests.

Ilan Moussa a travaillé sur l'évitement du robot adverse et la sécurité du robot. Il a codé les capteurs et la sécurité (`Capteurs`, `Config`, `ArretUrgence`, `Journal`) et a testé les capteurs et le cas d'un palet posé à côté d'un robot adverse. Il a rédigé le rapport final.

Le cahier des charges a été rédigé surtout par François, avec l'aide du groupe. Tous les membres ont participé aux séances, aux discussions sur la stratégie et aux essais sur le terrain, et les idées ont été discutées ensemble avant d'être codées.

La plupart des envois sur GitHub ont été faits depuis le compte de Lala (lgueye2006), parce que l'ordinateur d'Ilan n'avait pas accès à internet au fablab. Les commits ne reflètent donc pas la répartition réelle du travail. Le rangement du dépôt et la documentation finale ont été envoyés depuis le compte d'Ilan (Mackmoussv).

## 8. Annexe : travail non retenu dans le code final

Le code des essais abandonnés est dans `doc/annexes/essais/`. Pour chacun, une fiche explique ce qu'il faisait, le temps passé, pourquoi il a été retiré et ce qu'il en reste dans le code final.
