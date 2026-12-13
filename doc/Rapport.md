# Rapport de projet : robot ramasseur de palets

Projet de robotique, UE Intelligence artificielle, L3 MIASHS, Université Grenoble Alpes.

Kondo Komlan François, Benoit Ndong, Ilan Moussa, Lala Aicha. Décembre 2026.

## Sommaire

1. Introduction
2. Guide de lecture
3. Ce qui a bien marché
4. Ce qui a mal marché
5. Les choix techniques que nous ferions autrement
6. Le travail qui n'a pas abouti
7. Le chiffrage
8. L'organisation de l'équipe et du dépôt
9. Conclusion
10. Glossaire
11. Références

## 1. Introduction

L'objectif du projet était de programmer un robot LEGO EV3 capable de ramasser un maximum de palets et de les déposer dans l'en-but adverse, seul et en un minimum de temps.\
Notre robot a fini premier des qualifications. Quand il jouait seul, il était fiable et complètement autonome : notre meilleur essai a donné 5 palets en 2 min 30 s. En match, il n'a gagné qu'une rencontre sur trois. Notre programme supposait un terrain connu à l'avance, et il ne savait pas s'adapter quand la situation changeait : départ imprévu, palets déplacés, robot adverse.\
Ce rapport revient de façon critique sur le projet : ce qui a marché, ce qui n'a pas marché, et ce que nous ferions autrement.

## 2. Guide de lecture

Ce rapport complète les autres documents du dépôt (README et dossier `doc/`), auxquels nous renvoyons pour le détail technique.

## 3. Ce qui a bien marché

### Un robot fiable et autonome en qualification

C'est notre principale réussite. Le robot enchaînait seul la recherche d'un palet, la saisie, le dépôt, puis recommençait. Il ne se bloquait pas quand un palet manquait : il passait au palet le plus proche et, en dernier recours, faisait un scan complet autour de lui.

### Des capteurs rendus fiables

Notre robot ne roule pas droit, il dérive vers la gauche. Nous ne pouvions donc pas coder les trajets en dur : seul le premier palet, juste devant le robot, est pris sans scan. Cette contrainte nous a obligés à nous appuyer sur les capteurs, et c'est finalement devenu une force.\
Le scan aux ultrasons se fait pendant que le robot tourne. Nous avons mesuré le retard du capteur (244 ms) et corrigé l'angle de chaque mesure : sans cette correction, les palets étaient vus décalés. Les seuils des capteurs sont des intervalles [min ; max] plutôt que des valeurs exactes, et un palet est reconnu par sa distance, sa largeur dans le scan et son écart avec ce qui l'entoure. Le capteur de couleur permet de recaler la position du robot sur les lignes du terrain, et de s'assurer que le palet est lâché après la ligne blanche pour qu'il soit bien compté.

### Un programme simple à suivre

La stratégie tient dans une boucle courte : si le temps est fini, on s'arrête ; si on tient un palet, on va le marquer ; sinon, on cherche le suivant. Chaque palet a un état (à prendre, marqué, absent) affiché sur l'écran de la brique, et un journal enregistre chaque étape dans un fichier. Le robot enregistre aussi le profil de chaque scan dans le fichier `scan.csv`. C'est ce fichier qui nous a permis de rendre le scan fiable : quand le robot faisait quelque chose d'incompréhensible, nous regardions ce qu'il avait vu, et nous avons pu régler la détection des palets, la détection des murs et la lecture des angles des murs.

## 4. Ce qui a mal marché

### Les matchs

Nous avons tout mis au point pour la qualification, avec le robot seul sur le terrain, sans assez nous demander comment se passerait un vrai match.\
En match, le robot adverse part en miroir du nôtre : quand nous partons en bas à droite, il part en haut à gauche. Nos trois premiers palets étaient donc faciles à prendre, et c'était notre vrai objectif. Avec un départ à droite, leur ordre était imposé dans le code : d'abord le palet juste devant le robot, pris tout droit sans scan, puis les deux palets de la rangée la plus proche de l'en-but adverse, celui de droite puis celui du milieu.\
Pour les six autres, le code suivait encore un ordre fixe, mais l'adversaire en prenait entre-temps. Quand le robot ne trouvait pas le palet prévu, il faisait un scan complet et prenait le plus proche qu'il voyait, quel qu'il soit ; s'il ne voyait rien, il rayait ce palet et passait au suivant de la liste. Vu de l'extérieur, il semblait alors chercher un peu au hasard.\
Le problème est venu des interruptions de jeu. Dans nos deux matchs perdus, le robot adverse a eu un problème, et l'arbitre a arrêté le jeu. Les robots retournent alors à leur point de départ, mais le terrain reste tel qu'il est : les palets déjà marqués ne sont pas remis en place. Le règlement prévoit d'ailleurs que chaque équipe annonce sa position de départ avant chaque reprise. Nous ne l'avions pas assez anticipé.\
Au moment de la reprise, nous avions déjà marqué le premier palet, parfois le deuxième. Repartir à droite ne servait à rien, puisque le programme commence toujours par avancer tout droit vers un premier palet qui n'était plus là. Nous avions retiré le départ au centre avant la compétition, et nous n'avions pas de mode reprise pour dire au robot quels palets étaient déjà pris. Nous avons donc posé le robot au centre avec le programme du départ à droite. Le robot se croyait 50 cm plus à droite qu'il ne l'était : pour lui, les palets restés du côté droit se trouvaient dans le mur, et il ne les cherchait plus. Le reste du match s'est joué avec un robot qui cherchait les palets au mauvais endroit.\
Le suivi de l'état de chaque palet (à prendre, marqué, absent) a aussi joué contre nous. En qualification, c'était un vrai point fort : le robot savait toujours quels palets il lui restait. En match, il partait d'une carte où les 9 palets étaient à leur place, alors que le robot adverse en prenait, et que nos propres départs n'étaient plus au même endroit après une interruption. La carte du robot ne correspondait plus au terrain.\
Nous n'avions pas non plus pensé au temps mort. Le règlement permet, dans les 30 premières secondes d'une manche, de demander un temps mort pour remettre le robot en état, par exemple s'il s'est bloqué contre un mur. Nous ne l'avions pas intégré à notre préparation.\
Enfin, les manches de match duraient 2 min 30, comme les qualifications, alors que nous pensions qu'elles duraient 5 minutes.\
Pour le robot adverse, notre évitement servait à ne pas lui foncer dessus. Il est resté théorique : nous l'avons imaginé et codé à la fin, sans avoir le temps de le tester contre un robot en mouvement. Nous l'avons laissé par sécurité, car au pire il ne faisait que ralentir le robot. En match, le vrai problème était plutôt l'inverse : c'est l'adversaire qui nous fonçait dessus.\
Une fois, le robot a aussi dérivé, sans doute parce que nous l'avions mal placé au départ. Nous avons perdu ces deux matchs de peu, d'environ 5 points, soit l'équivalent d'un palet, alors que nous arrivions toujours à marquer au moins 3 palets. Le bonus du premier but (3 points) a beaucoup pesé : nous ne l'avons jamais obtenu, car notre robot était plus lent que les autres. Nous n'avions fait aucun match d'entraînement avant la compétition, et c'est là que ces situations auraient dû apparaître.

### La prise du palet

Il arrivait que le robot croie avoir attrapé un palet alors qu'il l'avait manqué, et qu'il parte marquer avec la pince vide. Le bouton au fond de la pince devait confirmer la prise, mais il posait trop de problèmes (bloqué, ou enfoncé tout seul) et nous ne l'utilisons plus que comme sécurité.

### La dérive et la vitesse

La dérive vers la gauche n'a jamais été corrigée. Dans un match, en allant marquer le premier palet, le robot a poussé avec ses roues le deuxième palet jusqu'à la cage adverse.\
Nous avons essayé d'aller plus vite, comme les autres équipes, mais le robot devenait imprévisible. Nous avons gardé une vitesse basse pour la fiabilité, en sachant que nous n'aurions pas le premier but.

## 5. Les choix techniques que nous ferions autrement

D'abord, nous réglerions la vitesse et la dérive dès le début. Un robot rapide qui roule droit ouvre d'autres stratégies, et nous l'avons compris trop tard.\
Ensuite, nous écririons un programme capable de jouer sur un terrain en désordre : se situer avec ce qui ne bouge pas (les murs, les lignes) et chercher les palets au scan, sans dépendre de leur position prévue. Concrètement, nous préparerions un programme par départ (match à droite, à gauche et au centre), et des programmes « en cours de partie », qui savent que les palets ne sont peut-être plus à leur place et qui se mettent à jour au fil du match.\
Nous chercherions à rester simples. Plusieurs heures ont été perdues sur des fonctions trop compliquées pour ce qu'elles apportaient (voir la partie 6).\
Enfin, nous regarderions de près les caméras infrarouges installées au-dessus de la table. Le professeur nous a signalé qu'elles donnaient la position exacte des palets, et nous ne l'avons pas exploré.

## 6. Le travail qui n'a pas abouti

Le code de ces essais est gardé dans `doc/annexes/`, avec une fiche pour chacun.\
Le réglage automatique de la pince nous a coûté 6 heures. La pince devait se recaler seule en poussant jusqu'à sa butée. Il a fallu 2 heures pour l'écrire, puis 4 heures pour essayer de le réparer, parce qu'après ce changement plus rien ne marchait. Nous sommes revenus à la version simple. C'est la principale leçon du projet : il faut faire au plus simple.\
Nous avons aussi essayé de suivre la position du robot en croisant la position calculée par les roues avec ce que voyait le scan, et en nous recalant sur le mur le plus proche. Le robot faisait alors des virages et des scans absurdes, et faute de temps nous avons retiré ces essais.\
Le départ au centre et les contrôles automatiques avant match (2 heures) ont été écrits puis retirés, sur le conseil de partir plutôt sur un côté. Nous avons vu plus haut que c'était une erreur.\
Lala a essayé d'envoyer automatiquement les mesures du scan vers l'ordinateur par Wi-Fi, pour les analyser plus facilement. Nous n'avons pas réussi à le faire marcher, et nous sommes allés chercher le fichier du scan sur la brique à la main.\
La correction de la dérive (1 heure) n'a pas pu être mise au point avant les matchs, et le rangement des classes en sous-dossiers (2 heures) a été abandonné par peur de créer des bugs juste avant la compétition.

## 7. Le chiffrage

Notre chiffrage n'était pas bon. Le cahier des charges donnait un ordre des étapes, mais aucune estimation du temps de chaque tâche. L'installation des outils nous a ralentis au début, la stratégie de match a été faite dans les sept derniers jours, et la documentation a été laissée de côté jusqu'à la fin.\
Nous avons passé environ 70 heures sur le projet, dont près d'un quart sur des essais abandonnés. Nous avons sous-estimé l'installation des outils, le temps nécessaire pour rendre le scan fiable (8 à 12 heures) et la préparation des matchs (16 heures, dont plusieurs après-midi en plus des séances). Les 4 heures de séance par semaine prévues dans le cahier des charges n'ont pas suffi en fin de projet. Le détail est dans le plan de développement.

## 8. L'organisation de l'équipe et du dépôt

Nous avons appris à bien utiliser GitHub trop tard. La plupart des envois ont été faits par le site web, sans message clair. Le code existait en double, avec des fichiers compilés et des essais mélangés au code final, et le dépôt n'a été rangé qu'après la compétition, avec `src/` pour le code et `doc/` pour les documents. Un dépôt rangé dès le début nous aurait fait gagner du temps et aurait évité de travailler sur la mauvaise version d'un fichier.\
La répartition du travail dans l'équipe, et l'explication de la répartition des envois sur GitHub, sont dans le plan de développement (partie « Organisation de l'équipe »).

## 9. Conclusion

Notre robot a atteint son premier objectif : marquer des palets de façon fiable et autonome, ce qui lui a valu la première place des qualifications. Il n'était pas prêt pour les matchs, parce que nous avions préparé un terrain idéal plutôt qu'un vrai match.\
Nous retenons trois leçons. Il faut faire simple et fiable, puis complexifier seulement si c'est utile. Il faut préparer tôt les vraies conditions d'utilisation, ici les matchs. Et il faut s'organiser dès le début : un dépôt rangé, des commits réguliers et des documents écrits au fil du projet.

## 10. Glossaire

En-but : zone derrière la ligne blanche, où il faut déposer les palets.

Scan : rotation du robot pendant laquelle il mesure les distances aux ultrasons.

Temps mort : pause pendant un match, après laquelle le robot est reposé sur un point de départ.

## 11. Références

Page du projet de robotique sur le site du cours (planning, documents attendus, règlement). Documents du projet : le README et le dossier `doc/` du dépôt. Documentation de leJOS EV3.
