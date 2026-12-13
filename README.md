# Projet robot LEGO EV3 : ramasseur de palets

Programme Java pour un robot LEGO Mindstorms EV3, sous leJOS EV3 0.9.1. Le robot ramasse les palets posés sur le terrain et les dépose dans l'en-but adverse, sans aucun pilotage à distance.

Ce fichier est la documentation interne du projet. Il explique comment le dépôt est organisé, à quoi sert chaque classe, comment le robot enchaîne ses actions et comment le lancer. Les autres documents (cahier des charges, plans de développement et de tests, rapport) sont dans le dossier `doc/`.

## Sommaire

1. Organisation du dépôt
2. Importer le projet dans Eclipse
3. Architecture du code
4. Les classes
5. Les compétences du robot, étape par étape
6. Lancer le robot
7. Bilan de la compétition

## 1. Organisation du dépôt

```
Projet-IA/
├── README.md                  ce fichier
├── .project, .classpath, .settings/   projet Eclipse
├── src/robot/                 les 17 classes du robot
└── doc/
    ├── CahierDesCharges.md          version finale
    ├── CahierDesCharges-final.pdf   version finale en PDF
    ├── CahierDesCharges-v1.pdf      version 1 (septembre)
    ├── PlanDeDeveloppement.md
    ├── PlanDeTests.md
    ├── Rapport.md, Rapport.pdf
    ├── tests/retard.csv       mesures du retard des ultrasons
    └── annexes/
        ├── essais/            essais abandonnés, avec leur fiche
        └── code-non-utilise.md
```

Le code du robot est entièrement dans `src/robot/`, dans le package `robot`. Le dossier `doc/annexes/` garde le code des essais abandonnés et quelques méthodes retirées lors du nettoyage : ce code n'est pas compilé. Les anciennes copies du code, les fichiers compilés et l'ancien dossier `PROJECT@IA/` ont été retirés en décembre ; ils restent dans l'historique Git.

## 2. Importer le projet dans Eclipse

Il faut Eclipse avec le plugin leJOS EV3. Après avoir cloné le dépôt, on l'importe avec File > Import > Existing Projects into Workspace, en choisissant la racine du dépôt (c'est là que se trouve `.project`). La bibliothèque leJOS doit apparaître dans le Build Path.

Le projet compile en Java 7, la version que fait tourner la brique avec leJOS 0.9.1. Le dossier source est `src` et les classes compilées vont dans `bin/`, qui n'est pas envoyé sur GitHub. Pour envoyer le programme, la brique doit être reliée à l'ordinateur en Wi-Fi, en Bluetooth ou en USB.

## 3. Architecture du code

Le code est organisé en trois niveaux. Un programme de lancement démarre la boucle de décision (`QualifCapteurs`). Cette boucle appelle les compétences du robot (`Competences` et `Attrapeur`), qui pilotent le matériel (`Deplacement`, `Pince`, `Capteurs`). Tous les réglages sont regroupés dans `Config`.

```mermaid
flowchart TD
    L1[Main<br/>menu de tests] --> Q
    L2[QualifCapteursDroite / Gauche] --> Q
    L3[MatchDroite / Gauche] --> Q
    Q[QualifCapteurs<br/>boucle de décision] --> C[Competences]
    Q --> A[Attrapeur]
    C --> A
    C --> D[Deplacement]
    C --> P[Pince]
    A --> P
    A --> K[Capteurs]
    C --> K
    Q --> J[Journal]
    Q --> U[ArretUrgence]
```

## 4. Les classes

### 4.1 Programmes de lancement et boucle de décision

**Main** affiche un menu de tests sur l'écran de la brique : on choisit avec HAUT et BAS, on lance avec ENTRÉE et on quitte avec ÉCHAP. Chaque entrée teste une fonction séparément (avancer, tourner, ouvrir la pince, lire les capteurs, mesurer le retard, scanner, régler la pince) ou lance une qualif ou un match complet. Après chaque test, l'écran affiche la position du robot. Main crée `Deplacement`, `Pince`, `Capteurs` et `Attrapeur` au démarrage et les passe aux autres classes.

**QualifCapteurs** contient la boucle de décision, commune à la qualif et aux matchs. Elle connaît les 9 palets et leur état (à prendre, marqué, absent), choisit le palet suivant et gère l'écran, le journal et la fin du temps. La méthode `jouer(yDepart)` place le robot sur son point de départ face à la cage adverse, puis tourne jusqu'à la fin du temps ou des palets.

Les palets sont pris dans un ordre fixé à l'avance : `ORDRE_DROITE` pour la qualif, `ORDRE_MATCH` pour les matchs. Au premier problème (un palet pas vu, ou un dépôt sans voir le mur), le robot passe au palet restant le plus proche jusqu'à la fin. En qualif, un palet manqué deux fois est rayé (`ECHECS_MAX`) ; en match, il est rayé tout de suite, car l'adversaire l'a sans doute pris.

**QualifCapteursDroite, QualifCapteursGauche, MatchDroite et MatchGauche** sont les quatre programmes à lancer en compétition. Ils appellent `QualifCapteurs` avec le bon point de départ. Sur ce robot, la carte est en miroir : le départ à droite correspond à Y = 150 dans le code, et le départ à gauche à Y = 50.

### 4.2 Compétences

**Competences** regroupe les actions du robot : prendre le premier palet (`prendrePaletDepart`), aller chercher un palet (`allerChercher`) et le marquer (`marquer`). Ces actions s'appuient sur des briques plus petites. `rouler` fait avancer le robot en surveillant les lignes de couleur, le mur, le bouton et les obstacles, et renvoie la raison de son arrêt. `allerA` se tourne vers un point puis y roule. Les autres méthodes servent au scan en tournant, au dépôt, aux recalages et à l'évitement du robot adverse.

Les principaux réglages de cette classe :

| Réglage | Valeur | Rôle |
| --- | --- | --- |
| `COULOIRS` | Y = 25, 75, 125, 175 | Couloirs de passage entre les rangées de palets |
| `APPROCHE_LOIN` | 110 cm | Distance où l'on s'arrête pour scanner un palet lointain |
| `DEPASSEMENT_SCAN` | 90° | Largeur du scan de chaque côté de la direction du palet |
| `PAS_AVANCE`, `PAS_RECUL` | 30 et 20 cm | Petits pas quand le palet n'est pas trouvé |
| `ZONE_LARGE` | 30 cm | Tolérance autour de la position prévue d'un palet |
| `MARGE_PASSAGE` | 22 cm | Distance minimale à un palet pour qu'un trajet soit libre |
| `RECUL_COURT`, `RECUL_APRES_DEPOT` | 10 et 40 cm | Recul après un dépôt |
| `CONTOURNER_RECUL`, `_ANGLE`, `_AVANCE` | 15 cm, 60°, 35 cm | Contournement d'un robot |

**Attrapeur** fait le scan aux ultrasons et la saisie d'un palet. Pendant le scan, le robot tourne d'un mouvement continu et mesure en même temps ; l'angle de chaque mesure est lu sur les roues, puis corrigé du retard du capteur. Les mesures sont lissées, puis les creux qui ont la forme d'un palet deviennent des « candidats » (un angle et une distance). La saisie se fait avec `viserEtSaisir` : se tourner vers le palet, ouvrir la pince, avancer, fermer. La méthode `balayerTout` fait un scan complet sur 360°, et `enregistrerProfil` ajoute chaque scan au fichier `scan.csv` quand `DEBUG_SCAN` est activé.

**Deplacement** gère les mouvements et la position du robot avec les classes de leJOS (`WheeledChassis`, `MovePilot` et `OdometryPoseProvider`). Le cap 0 correspond à la cage adverse, et les angles positifs tournent vers la gauche.

**Pince** ouvre et ferme la pince. Sa position au lancement du programme devient le zéro : la pince doit donc être fermée quand on lance le programme. `ouvrir` va à `ANGLE_PINCE_OUVERTE` (1100°) et `fermer` revient à zéro.

**Scan360** est un test lancé depuis le menu : il fait un scan complet et affiche les palets trouvés, du plus proche au plus loin.

### 4.3 Capteurs et réglages

**Capteurs** lit les trois capteurs : la distance aux ultrasons (`distanceCm`), le bouton au fond de la pince (`estTouche`) et la couleur du sol (`couleurSol`). Les couleurs sont reconnues par intervalles sur les valeurs rouge, vert et bleu.

**Config** regroupe tous les réglages au même endroit : les ports, le châssis, les vitesses, la pince, le scan, les couleurs et le terrain. Les vitesses sont de 20 cm/s en ligne droite, 110°/s en rotation et 45°/s pendant le scan. Le repère du terrain va de X = 0 (notre mur) à X = 300 (le mur adverse) ; les palets sont aux croisements X = 90, 150, 210 et Y = 50, 100, 150.

Un palet est reconnu dans le scan avec ces intervalles :

| Critère | Valeur |
| --- | --- |
| Distance | entre 32 et 70 cm |
| Largeur dans le scan | entre 8° et 50° |
| Écart avec ce qui l'entoure | au moins 10 cm |

Les couleurs du sol, mesurées sur le terrain le 16 novembre :

| Couleur | Rouge | Vert | Bleu |
| --- | --- | --- | --- |
| Blanc | > 0,15 | > 0,15 | > 0,15 |
| Jaune | 0,18 à 0,40 | 0,12 à 0,30 | 0 à 0,09 |
| Rouge | 0,10 à 0,25 | 0 à 0,06 | 0 à 0,05 |
| Vert | 0 à 0,09 | 0,08 à 0,18 | 0 à 0,07 |
| Bleu | 0 à 0,06 | 0 à 0,06 | 0,05 à 0,12 |
| Noir (ignoré) | 0 à 0,05 | 0 à 0,05 | 0 à 0,04 |

**ReglagePince** sert à trouver l'ouverture de la pince à la main : GAUCHE ouvre de 30°, DROITE ferme de 30°, ENTRÉE affiche l'angle atteint.

### 4.4 Sécurité et outils

**ArretUrgence** arrête le robot quand on appuie sur le bouton central, pendant une qualif, un match ou une recherche de palet, sans avoir à redémarrer la brique. Un petit programme en parallèle surveille le bouton toutes les 20 ms.

**Journal** écrit chaque étape dans le fichier `journal.csv` sur la brique (temps, étape, résultat, position et cap), pour comprendre après coup où le robot s'est trompé.

**TestRetard** mesure le retard du capteur à ultrasons. Le robot balaie un même palet vers la gauche puis vers la droite ; le retard décale le palet dans le sens de rotation, et la moitié de l'écart entre les deux angles donne le retard. Les résultats sont écrits dans `retard.csv`.

## 5. Les compétences du robot, étape par étape

### Boucle de décision

placer le robot sur son point de départ face à la cage → temps fini ? stop → palet dans la pince ? le marquer → sinon choisir le palet suivant → aller le chercher → recommencer

### Prendre le premier palet

lire la distance droit devant → ouvrir la pince → avancer de cette distance (+ 10 cm au plus), en s'arrêtant si le bouton est enfoncé → fermer la pince

### Aller chercher un palet

palet loin ? s'en approcher jusqu'à 110 cm → scanner en tournant → rien vu ? faire un petit pas et scanner de nouveau (2 fois au plus, 1 en match) → toujours rien ? scan complet et palet le plus proche → saisir

Le trajet va tout droit si aucun palet n'est sur le chemin, sinon il passe par un couloir. L'objet retenu est d'abord celui qui se trouve à moins de 30 cm de la position prévue.

### Scanner en tournant

calculer la direction du palet → tourner de 90° de chaque côté de cette direction, à 45°/s → mesurer tous les 5° → corriger chaque angle du retard du capteur (244 ms) → lisser les mesures → repérer les creux en forme de palet

### Saisir un palet

se tourner vers le palet → ouvrir la pince → avancer de la distance mesurée (moins 5 cm) → fermer la pince

Le bouton peut arrêter le robot plus tôt, mais seulement s'il a d'abord été vu relâché, et après la moitié du trajet. Si un objet apparaît devant le palet pendant l'approche (un robot adverse), le robot abandonne.

### Marquer

aucun palet entre le robot et la cage ? se tourner vers la cage → sinon rejoindre un couloir, puis se tourner vers la cage → recaler le cap sur le mur → rouler jusqu'à voir le mur à moins de 20 cm → passer la ligne blanche → lâcher le palet → reculer

Par sécurité, le robot s'arrête aussi si sa position estimée atteint X = 280.

### Passer la ligne blanche

avancer → voir le blanc 3 fois → puis le gris 3 fois → s'arrêter

Le robot s'arrête aussi s'il voit le mur à moins de 10 cm, ou après 150 cm.

### Recaler le cap sur le mur des cages

face à la cage → balayer 20° de chaque côté → prendre la direction où le mur est le plus proche → si l'écart est petit (12° au plus), corriger le cap → se remettre face au mur

### Se recaler sur les lignes de couleur

rouler → lire la même couleur 3 fois → trouver la ligne correspondante → si elle est à moins de 12 cm de la position estimée, corriger X (vert, bleu, blanc) ou Y (jaune, rouge)

Une couleur lue au mauvais endroit est ignorée et comptée (« Couleurs ignorees » à l'écran en fin de partie).

### Éviter le robot adverse

objet à moins de 20 cm devant, 3 lectures de suite, alors que la carte ne prévoit pas de mur → s'arrêter → attendre jusqu'à 2 s → parti ? repartir → toujours là ? contourner

### Contourner

reculer de 15 cm → tourner de 60° du côté où le détour ne passe sur aucun palet → avancer de 35 cm

### Arrêt d'urgence

appui sur le bouton central → arrêt des roues → retour au menu ou fin du programme

## 6. Lancer le robot

Le robot fonctionne avec leJOS EV3 0.9.1. Les moteurs et capteurs sont branchés ainsi :

| Élément | Port |
| --- | --- |
| Roue gauche | C |
| Roue droite | A |
| Pince | D |
| Ultrasons | S1 |
| Bouton (toucher) | S3 |
| Couleur | S4 |

Avant de lancer, on pose le robot sur un R de départ, sur notre ligne blanche, face à la cage adverse, avec la pince fermée. Droite et gauche s'entendent vus de derrière notre cage.

En compétition, le programme se lance depuis l'ordinateur, en exécutant directement la classe (clic droit, puis Run As > LeJOS EV3 Program). Il démarre dès qu'il arrive sur la brique.

| Situation | Classe à lancer |
| --- | --- |
| Qualification, départ à droite | `QualifCapteursDroite` |
| Qualification, départ à gauche | `QualifCapteursGauche` |
| Match, départ à droite | `MatchDroite` |
| Match, départ à gauche | `MatchGauche` |
| Tests et réglages | `Main` |

Pendant la partie, le bouton central sert d'arrêt d'urgence. L'écran indique le palet visé, le nombre de palets marqués, l'état des 9 palets (`o` à prendre, `X` marqué, `.` absent) et le premier problème rencontré.

Le robot écrit trois fichiers sur la brique, que l'on peut récupérer ensuite depuis l'ordinateur : `journal.csv` (les étapes de la partie), `scan.csv` (le profil de chaque scan) et `retard.csv` (les mesures de `TestRetard`). Ils sont complétés à chaque lancement, jamais effacés.

## 7. Bilan de la compétition

L'équipe a fini première des qualifications, puis a perdu deux matchs sur trois. La qualif se joue sur un terrain prévisible, et notre programme était fait pour ce cas. En match, le terrain change, et le robot ne savait pas repartir d'une situation imprévue.

Deux choses auraient dû être prévues. D'abord, un départ au centre : il n'existe aucun programme pour le R du centre, et un robot posé au centre avec un programme « droite » ou « gauche » cherche les palets 50 cm à côté. Ensuite, un mode reprise après un temps mort, pour indiquer au robot sa position réelle et les palets déjà enlevés.

Nous avons aussi constaté que le robot croyait parfois avoir attrapé un palet alors qu'il l'avait manqué, et partait marquer avec la pince vide. Le bouton ne confirme plus la prise (voir l'annexe des essais, « Évolution du bouton avant »), donc le programme ne peut pas s'en rendre compte.

Le rapport (`doc/Rapport.md`) revient plus en détail sur ce qui a marché, ce qui n'a pas marché et ce que nous ferions autrement.
