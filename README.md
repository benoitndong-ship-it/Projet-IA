# Projet robot LEGO EV3 — ramasseur de palets

Programme Java pour un robot LEGO Mindstorms EV3 sous **leJOS EV3 0.9.1**. Le robot ramasse les palets posés sur le terrain et les dépose dans l'en-but adverse, sans pilotage à distance.

Ce fichier sert de **documentation interne** du projet : organisation du dépôt, rôle de chaque classe, compétences du robot, lancement, bilan de la compétition.

---

## Sommaire

1. [Organisation du dépôt](#1-organisation-du-dépôt)
2. [Importer le projet dans Eclipse](#2-importer-le-projet-dans-eclipse)
3. [Architecture du code](#3-architecture-du-code)
4. [Les classes, rangées par rôle](#4-les-classes-rangées-par-rôle)
5. [Les compétences du robot, étape par étape](#5-les-compétences-du-robot-étape-par-étape)
6. [Lancer le robot](#6-lancer-le-robot)
7. [Bilan de la compétition et pistes d'amélioration](#7-bilan-de-la-compétition-et-pistes-damélioration)
8. [Points à éclaircir](#8-points-à-éclaircir)

---

## 1. Organisation du dépôt

```
Projet-IA/
├── README.md                  ← ce fichier (documentation interne)
├── .project, .classpath, .settings/   ← projet Eclipse
├── src/
│   └── robot/                 ← les 18 classes finales
└── doc/
    ├── CahierDesCharges.md    ← version finale
    ├── CahierDesCharges.pdf   ← version 1 (21 sept.)
    ├── PlanDeDeveloppement.md
    ├── PlanDeTests.md
    ├── tests/
    │   └── retard.csv         ← mesures du retard des ultrasons
    └── annexes/
        └── essais/            ← code des essais abandonnés, avec leur README
```

| Emplacement | Contenu |
| --- | --- |
| `src/robot/` | **Code final** : les 18 classes Java du package `robot`, plus `scan360.csv` (fichier de `RecepteurScan`, en-tête seul). |
| `doc/` | Tous les documents du projet. |
| `doc/annexes/essais/` | Code écrit puis retiré du programme final. Il n'est pas compilé. |
| `.project`, `.classpath`, `.settings/` | Fichiers du projet Eclipse « Projet IA ». |

Les anciennes versions du code, les fichiers compilés (`.jar`, `.class`) et l'ancien dossier `PROJECT@IA/` ont été retirés le 9 décembre. Ils restent dans l'historique Git.

---

## 2. Importer le projet dans Eclipse

1. Installer Eclipse avec le plugin **leJOS EV3** et configurer le runtime EV3.
2. Cloner le dépôt.
3. Dans Eclipse : **File > Import > Existing Projects into Workspace**, puis choisir la **racine du dépôt** (c'est là que se trouve `.project`).
4. Vérifier que la bibliothèque `LEJOS_EV3_LIBRARY_CONTAINER` est résolue dans le Build Path.
5. Le dossier `src` est déclaré comme dossier source dans `.classpath`. Les classes compilées vont dans `bin/`, qui n'est pas envoyé sur GitHub (`.gitignore`).

Le plugin leJOS EV3 et une connexion à la brique (Wi-Fi, Bluetooth ou USB) sont nécessaires pour envoyer le programme.

---

## 3. Architecture du code

Le code est en trois couches. Un programme de lancement démarre la boucle de décision. Elle appelle les compétences, qui pilotent le matériel. `Config` est lu par toutes les classes.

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

Toutes les classes sont dans le package `robot`.

---

## 4. Les classes, rangées par rôle

### 4.1 Programme principal et stratégies de match

#### `Main`

- **À quoi elle sert** : menu de tests sur l'écran de la brique. Chaque entrée lance un test ou un programme complet. Sert surtout pendant la mise au point.
- **Travaille avec** : `Deplacement`, `Pince`, `Capteurs`, `Attrapeur` (créés au démarrage), `QualifCapteurs`, `ReglagePince`, `TestRetard`, `Scan360`, `ArretUrgence`.
- **Méthodes principales** :
  - `main` : crée les objets, affiche le menu (HAUT / BAS pour choisir, ENTRÉE pour lancer, ÉCHAP pour quitter), libère les capteurs en sortant.
  - `lancer(choix)` : exécute l'entrée choisie, puis affiche la position (ou l'état de la pince) et attend ENTRÉE.
  - `chercherAvecArret()` : « Chercher palet » avec l'arrêt d'urgence.
  - `testerCapteurs()` : affiche en continu la distance, le bouton, les valeurs R, V, B et la couleur du sol, jusqu'à ÉCHAP.
- **Constantes** : `TESTS` (les 16 entrées du menu), `LIGNES_VISIBLES = 7`.
- **Entrées du menu** : Avancer 30cm, Reculer 30cm, Tourner 180, Tourner 360, Orienter cap 0, Ouvrir pince, Fermer pince, Capteurs direct, Chercher palet, Mesurer retard, Scan 360, Reglage pince, Qualif droite, Qualif gauche, Match droite, Match gauche.

#### `QualifCapteurs`

- **À quoi elle sert** : la boucle de décision de la qualif et du match. Elle tient la liste des 9 palets et leur état, choisit le palet suivant, gère l'écran, le journal et la fin du temps.
- **Travaille avec** : `Competences` (les actions), `Deplacement` (position), `Journal`, `ArretUrgence`. Crée `Deplacement`, `Pince`, `Capteurs` et `Attrapeur` quand elle est lancée directement.
- **Méthodes principales** :
  - `jouer(yDepart)` : place le robot en (30, `yDepart`) face à la cage adverse, puis boucle jusqu'à la fin du temps ou des palets.
  - `marquer(n)` : fait marquer le palet n, en donnant le Y du palet suivant.
  - `prochain(sauf)` : le palet suivant dans l'ordre ; après un problème, le palet restant le plus proche.
  - `signaler(pourquoi)` : enregistre le premier problème et fait passer au « plus proche ».
  - `restants(sauf)` : les palets encore à prendre (servent d'obstacles pour les trajets).
  - `lancer(nom, y)` / `lancerMatch(nom, y)` : lancement direct, utilisés par les classes de lancement.
  - `jouerAvecArret(...)` : lance la boucle avec l'arrêt d'urgence ; utilisé par `Main`.
- **Constantes principales** :
  - `ORDRE_DROITE` : ordre de la qualif, (90,50) → (210,50) → (210,100) → (210,150) → (150,150) → (150,100) → (150,50) → (90,100) → (90,150).
  - `ORDRE_MATCH` : ordre du match, palets 1, 2, 3 → 7, 6, 5 → 8, 9, 4 du même dessin.
  - `ECHECS_MAX = 2` : échecs sur un palet avant de le rayer (qualif).
  - États `A_PRENDRE`, `MARQUE`, `ABSENT`, `PERDU`, affichés `o`, `X`, `.`, `?`.
  - `ATTENDRE_BOUTON = false` : le programme démarre sans attendre d'appui.
- **Règles** :
  - Un problème = palet pas vu, dépôt sans voir le mur, palet perdu en route. Après le premier, la boucle passe au palet restant le plus proche.
  - En match, un palet pas vu est rayé tout de suite (pris par l'adversaire) et l'ordre est gardé.
  - Avec `yDepart > 100`, les Y de l'ordre sont pris en miroir (200 − Y).

#### `QualifCapteursDroite`, `QualifCapteursGauche`

- **À quoi elles servent** : lancer la qualif depuis l'ordinateur, départ à droite ou à gauche.
- **Travaillent avec** : `QualifCapteurs.lancer`.
- **Détail** : `QualifCapteursDroite` passe Y = 150, `QualifCapteursGauche` passe Y = 50 (commentaire du code : « carte en miroir sur ce robot »).

#### `MatchDroite`, `MatchGauche`

- **À quoi elles servent** : lancer un match depuis l'ordinateur, départ à droite ou à gauche. Même boucle que la qualif, avec `ORDRE_MATCH` et le mode match.
- **Travaillent avec** : `QualifCapteurs.lancerMatch`.
- **Détail** : `MatchDroite` passe Y = 150, `MatchGauche` passe Y = 50.

### 4.2 Compétences

#### `Competences`

- **À quoi elle sert** : les actions de haut niveau du robot (prendre le premier palet, aller chercher un palet, marquer) et leurs briques (rouler, aller à un point, lâcher, se recaler, éviter un robot).
- **Travaille avec** : `Deplacement`, `Pince`, `Capteurs`, `Attrapeur`, `Journal`, `ArretUrgence`, `Config`.
- **Méthodes principales** :
  - `prendrePaletDepart(px, py)` : premier palet, sans balayage.
  - `allerChercher(x, y)` : aller chercher et saisir le palet prévu en (x, y).
  - `marquer(yProchain)` : amener le palet tenu dans l'en-but adverse et le lâcher.
  - `rouler(d, versCage, auContact)` : avancer de d cm, avec recalage sur les lignes, détection du mur, du bouton et d'un obstacle. Renvoie la raison de l'arrêt (`FIN_DISTANCE`, `MUR_ADVERSE`, `CONTACT`, `PALET_PERDU`, `OBSTACLE`).
  - `allerA(x, y)` : se tourner vers un point, puis rouler.
  - `chercherEnTournant`, `choisirCible`, `dansLaZone` : scan pendant le virage et choix de l'objet.
  - `passerLaLigneBlanche`, `lacher`, `lacherEtReculerUnPeu`, `seRetournerCoteTerrain` : fin du dépôt.
  - `recalerCapSurMur`, `recaler`, `ligneCouleur`, `apprendreCouleurDepart` : recalages.
  - `attendreQueCaSeLibere`, `contourner`, `murAttenduDevant` : robot adverse.
  - `orienter`, `voieLibre`, `couloirPour`, `definirObstacles` : trajets.
- **Constantes principales** :

| Constante | Valeur | Rôle |
| --- | --- | --- |
| `COULOIRS` | 25, 75, 125, 175 | Couloirs de passage (Y). 25 et 175 longent les murs. |
| `APPROCHE_LOIN` | 110 cm | Arrêt quand on s'approche d'un palet sans scanner. |
| `DEPASSEMENT_SCAN` | 90° | Largeur du scan en tournant, de chaque côté. |
| `PAS_AVANCE` / `PAS_RECUL` | 30 / 20 cm | Petits pas de recherche. |
| `ESSAIS_RECHERCHE` / `ESSAIS_RECHERCHE_MATCH` | 2 / 1 | Essais avant le scan 360. |
| `ZONE_LARGE` | 30 cm | Tolérance autour de la position prévue d'un palet. |
| `ANGLE_CIBLE_MAX` | 45° | Écart maximal avec la direction prévue (qualif seulement). |
| `RECUL_COURT` / `RECUL_APRES_DEPOT` | 10 / 40 cm | Recul après un dépôt. |
| `DIAGONALE_X` | 25 cm | Décalage en diagonale vers un couloir. |
| `MARGE_PASSAGE` | 22 cm | Distance minimale à un palet pour qu'un trajet soit libre. |
| `AMPLITUDE_CAP_MUR`, `CAP_MUR_MAX`, `ECART_MUR_MAX` | 20°, 12°, 15 cm | Recalage du cap sur le mur. |
| `ECART_MAX_RECALAGE` | 12 cm | Recalage couleur accepté seulement si la ligne est proche. |
| `LECTURES_CONFIRMATION`, `LECTURES_MUR` | 3, 3 | Lectures identiques avant de croire une couleur ou le mur. |
| `X_MUR_PLAUSIBLE` | 255 | En dessous de X = 215, un « mur » vu vers la cage est traité comme un robot. |
| `X_LIGNE_BLANCHE_ADVERSE` | 270 | Après cette ligne, un obstacle proche est toujours un mur. |
| `CONTOURNER_RECUL`, `_ANGLE`, `_AVANCE` | 15 cm, 60°, 35 cm | Contournement d'un robot. |
| `CONTOURNEMENTS_MAX` | 2 | Contournements de suite au plus. |
| `PASSER_BLANC_MAX`, `MUR_MIN_CM` | 150 cm, 10 cm | Limites pour passer la ligne blanche. |
| `modeMatch` | `false` (mis à `true` en match) | En match : seulement les objets dans la zone du palet, recherche plus courte. |

#### `Attrapeur`

- **À quoi elle sert** : le scan aux ultrasons et la saisie d'un palet.
- **Travaille avec** : `Deplacement`, `Pince`, `Capteurs`, `ArretUrgence`, `Config`.
- **Méthodes principales** :
  - `balayer(debut, fin, pas, vitesse, revenir)` : rotation continue avec une mesure tous les `pas` degrés. Chaque angle est corrigé du retard du capteur. Le profil est lissé, puis les creux en forme de palet sont détectés. Les autres versions de `balayer` complètent les paramètres manquants.
  - `balayerTout()` : tour complet (`SCAN_TOUR_PAS`, `SCAN_TOUR_VITESSE`).
  - `balayerVisee()` : petit scan ±30°.
  - `angleMurDevant(amplitude)` : direction où un mur est le plus proche, et sa distance.
  - `lisser` (médiane sur 3 mesures) et `detecter` (creux = palet) : traitement du profil.
  - `viserEtSaisir(c)` : se tourner vers le palet, puis `approcheFinale`.
  - `approcheFinale(distance)` : ouvrir la pince, avancer, fermer la pince.
  - `attraper(c)` : saisie avec une nouvelle visée si le palet est loin (utilisée par « Chercher palet »).
  - `chercherEtAttraper()` : tour complet, palet le plus proche, `attraper`.
  - `plusProche(liste)` : le candidat le plus proche.
  - `enregistrerProfil` : ajoute chaque scan à `scan.csv` si `DEBUG_SCAN = true`.
- **Classe interne** : `Candidat` (angle relatif au robot, distance mesurée par le capteur).
- **Constante** : `ECART_APPARITION = 15` cm (objet apparu devant le palet pendant la saisie).

#### `Deplacement`

- **À quoi elle sert** : les mouvements et la position du robot, avec les classes leJOS `WheeledChassis`, `MovePilot` et `OdometryPoseProvider`.
- **Travaille avec** : `Config` (ports, diamètre, écart des roues, vitesses). Utilisée par presque toutes les classes.
- **Méthodes principales** : `avancer`, `reculer`, `tourner` (positif = gauche, d'après le commentaire), `orienterVers`, `arreter`, `enMouvement`, `vitessesNormales`, `vitesseRotation`, `getPose`, `getCap`, `normaliser` (angle dans ]−180 ; 180]), `angleTourne` (angle déjà parcouru pendant une rotation), `definirPose`.

#### `Pince`

- **À quoi elle sert** : ouvrir et fermer la pince (moteur moyen).
- **Travaille avec** : `Config` (`PORT_PINCE`, `ANGLE_PINCE_OUVERTE`, `VITESSE_PINCE`, `DELAI_PINCE_MS`, `DELAI_CALIBRAGE_MS`).
- **Méthodes principales** :
  - `ouvrir()` : va à `ANGLE_PINCE_OUVERTE` (1100°), coupé au bout de `DELAI_PINCE_MS`.
  - `fermer()` : retourne à la position 0, c'est-à-dire la position de la pince au lancement du programme.
  - `tourner(degres)` : petit mouvement pour `ReglagePince`.
  - `position()`, `estOuverte()`.
- **Constante** : `MARGE_BUTEE = 40`.

#### `Scan360`

- **À quoi elle sert** : test du scan, lancé depuis le menu (« Scan 360 »). Fait un tour complet avec `Attrapeur.balayerTout()` et affiche les palets trouvés, du plus proche au plus loin.
- **Travaille avec** : `Attrapeur`.
- **Méthode** : `lancer(att)` : affiche le nombre de palets, la durée du scan, puis l'angle et la distance des 3 plus proches.

### 4.3 Capteurs et réglages

#### `Capteurs`

- **À quoi elle sert** : lire les trois capteurs.
- **Travaille avec** : `Config` (ports, seuils de couleur).
- **Méthodes principales** :
  - `distanceCm()` : distance aux ultrasons en cm (`Float.POSITIVE_INFINITY` si rien n'est vu).
  - `estTouche()` : bouton enfoncé.
  - `rgb()` : valeurs R, V, B entre 0 et 1.
  - `surLigneBlanche()` : R, V et B au-dessus de `SEUIL_BLANC`.
  - `couleurSol()` : `BLANC`, `JAUNE`, `ROUGE`, `VERT`, `BLEU`, `NOIR` ou `GRIS`.
  - `fermer()` : libère les ports.

#### `Config`

- **À quoi elle sert** : tous les réglages du robot au même endroit.
- **Travaille avec** : toutes les classes.
- **Ports** : roue gauche C, roue droite A, pince D, ultrasons S1, toucher S3, couleur S4.
- **Châssis et vitesses** : `DIAMETRE_ROUE = 5.6` cm, `DEMI_ECART_ROUES = 6.1` cm, `INVERSER_MOTEURS = false`, `VITESSE_LINEAIRE = 20` cm/s, `VITESSE_ANGULAIRE = 110`°/s, `VITESSE_SCAN = 45`°/s.
- **Pince** : `ANGLE_PINCE_OUVERTE = 1100`, `VITESSE_PINCE = 900`, `DELAI_PINCE_MS = 2000`, `DELAI_CALIBRAGE_MS = 3000`.
- **Scan** : `RETARD_ULTRASONS_MS = 244`, `PORTEE_MAX_ULTRASONS = 190`, scan large (`SCAN_TOUR_PAS = 5`, `SCAN_TOUR_VITESSE = 45`), scan de visée (`SCAN_VISEE_AMPLITUDE = 30`, `SCAN_VISEE_PAS = 3`, `SCAN_VISEE_VITESSE = 30`), `PAS_MESURE_SCAN = 10`.
- **Reconnaissance d'un palet (intervalles)** :

| Réglage | Valeur |
| --- | --- |
| Distance d'un palet (`DISTANCE_MIN_PALET` ; `DISTANCE_MAX_PALET`) | [32 ; 70] cm |
| Largeur d'un palet dans le scan (`LARGEUR_MIN_PALET` ; `LARGEUR_MAX_PALET`) | [8 ; 50]° |
| Saut minimal autour d'un palet (`SAUT_MIN_PALET`) | 10 cm |

- **Couleurs du sol (intervalles R, V, B)** :

| Couleur | R | V | B |
| --- | --- | --- | --- |
| Blanc (`SEUIL_BLANC`) | > 0,15 | > 0,15 | > 0,15 |
| Jaune (`COUL_JAUNE`) | [0,18 ; 0,40] | [0,12 ; 0,30] | [0 ; 0,09] |
| Rouge (`COUL_ROUGE`) | [0,10 ; 0,25] | [0 ; 0,06] | [0 ; 0,05] |
| Vert (`COUL_VERT`) | [0 ; 0,09] | [0,08 ; 0,18] | [0 ; 0,07] |
| Bleu (`COUL_BLEU`) | [0 ; 0,06] | [0 ; 0,06] | [0,05 ; 0,12] |
| Noir (`COUL_NOIR`, non utilisé car `RECALAGE_NOIR = false`) | [0 ; 0,05] | [0 ; 0,05] | [0 ; 0,04] |

- **Saisie** : `OFFSET_CAPTEUR_PINCE = 5`, `UTILISER_BOUTON = false`, `MARGE_APPROCHE = 10`, `DISTANCE_REVISEE = 40`, `TOLERANCE_REVISEE = 0`, `REVISEES_MAX = 3`.
- **Terrain** : `X_DEPART = 30`, `X_DEPOT_MAX = 280`, `OFFSET_CAPTEUR_COULEUR = 8`, `AVANCE_PALET_DEPART = 45`, `MUR_DEPOT_CM = 20`, `DIST_CENTRE_CAPTEUR_US = 10`, `CAP_CAGE_ADVERSE = 0`, `CAP_CAGE_PERSO = 180`.
- **Match et sécurité** : `OBSTACLE_CM = 20`, `ATTENTE_OBSTACLE_MS = 2000`, `RECALAGE_CAP_MUR = true`, `DUREE_MATCH_MS = 290000` (4 min 50 s).
- **Diagnostic** : `DEBUG_SCAN = true` (scan.csv), `JOURNAL = true` (journal.csv).
- **Repère** : X va de notre mur (0) au mur adverse (300) ; palets aux croisements X = 90, 150, 210 et Y = 50, 100, 150.

#### `ReglagePince`

- **À quoi elle sert** : régler l'angle d'ouverture de la pince à la main, depuis le menu (« Reglage pince »).
- **Travaille avec** : `Pince`.
- **Fonctionnement** : GAUCHE ouvre de 30°, DROITE ferme de 30°, ENTRÉE affiche l'angle (valeur pour `ANGLE_PINCE_OUVERTE`), ÉCHAP quitte.
- **Constante** : `PAS = 30`.

### 4.4 Sécurité et outils

#### `ArretUrgence`

- **À quoi elle sert** : un appui sur le bouton central arrête le robot pendant une qualif, un match ou « Chercher palet », sans redémarrer la brique.
- **Travaille avec** : `Deplacement` (arrêt des roues). Appelée dans les boucles de `Competences`, `Attrapeur` et `QualifCapteurs`.
- **Méthodes** :
  - `armer(dep)` : attend que le bouton soit relâché, puis surveille le bouton toutes les 20 ms dans un fil d'exécution à part.
  - `verifier()` : lance l'exception `Arret` si l'arrêt est demandé.
  - `desarmer()` : arrête la surveillance.

#### `Journal`

- **À quoi elle sert** : écrit chaque étape dans `journal.csv` sur la brique, pour comprendre après coup où le robot s'est trompé.
- **Travaille avec** : `Config.JOURNAL`. Appelée par `QualifCapteurs` et `Competences`.
- **Méthodes** : `nouveauMatch(nom)` (remet le chrono à zéro et écrit un séparateur), `ecrire(etape, resultat, x, y, cap)`.
- **Colonnes** : temps (s) ; étape ; résultat ; x ; y ; cap.

#### `TestRetard`

- **À quoi elle sert** : mesurer le retard de lecture du capteur à ultrasons, depuis le menu (« Mesurer retard »).
- **Travaille avec** : `Attrapeur`.
- **Principe** : balayer un même palet vers la gauche puis vers la droite. Le retard décale le palet dans le sens de rotation ; la moitié de l'écart entre les deux angles donne le retard. Écrit les résultats dans `retard.csv` et affiche la valeur à mettre dans `RETARD_ULTRASONS_MS`.
- **Constantes** : `ESSAIS = 4`, `PAS_FIN_DEG = 2`, `AMPLITUDE = 45`.

#### `RecepteurScan`

- **À quoi elle sert** : programme à lancer **sur le PC**, pas sur la brique. Il attend des connexions sur le port TCP 5555 et ajoute chaque ligne reçue à `src/robot/scan360.csv` (colonnes run ; date ; angle_deg ; distance_cm).
- **Travaille avec** : aucune autre classe.
- **Constantes** : `PC_PORT = 5555`, `FICHIER = "src/robot/scan360.csv"`.
- **Attention** : aucune classe du robot n'envoie de données à ce programme. Le scan du robot écrit dans `scan.csv` sur la brique.

---

## 5. Les compétences du robot, étape par étape

### Boucle de décision (`QualifCapteurs.jouer`)

placer le robot en (30, Y de départ) face à la cage → temps fini ? stop → palet dans la pince ? marquer → sinon choisir le palet suivant → aller le chercher → recommencer

### Prendre le premier palet (`prendrePaletDepart`)

lire la distance droit devant (médiane de 5 lectures, sans balayage) → ouvrir la pince → avancer jusqu'au bouton, au plus la distance lue − 5 + 10 cm → fermer la pince

### Aller chercher un palet (`allerChercher`)

palet à plus de 110 cm d'après la carte ? s'en approcher sans scanner jusqu'à 110 cm → scan en tournant → rien vu ? petit pas (30 cm en avant, ou 20 cm en arrière une seule fois) puis nouveau scan, 2 fois au plus (1 fois en match) → toujours rien ? scan 360 et palet le plus proche → saisir

- Le trajet d'approche va tout droit si aucun palet restant n'est sur le chemin ; sinon il passe par un couloir.
- L'objet retenu est d'abord celui situé à ±30 cm de la position prévue. En qualif seulement, à défaut, l'objet le plus dans la direction prévue (±45°).

### Scanner en tournant (`chercherEnTournant` et `Attrapeur.balayer`)

calculer la direction du palet → tourner vers lui par le côté du terrain, ±90° autour de cette direction, à 45°/s → mesurer tous les 5° → corriger chaque angle du retard du capteur (244 ms) → lisser les mesures → repérer les creux en forme de palet → rester tourné au bout du virage

- Un creux est un palet si son fond est dans [32 ; 70] cm, sa largeur dans [8 ; 50]°, et s'il est au moins 10 cm devant ce qui l'entoure.

### Saisir un palet (`viserEtSaisir` et `approcheFinale`)

se tourner vers le palet → ouvrir la pince → avancer de la distance lue − 5 cm → fermer la pince

- Arrêt plus tôt si le bouton est enfoncé, seulement s'il a d'abord été relâché et après la moitié du trajet.
- Arrêt et abandon si un objet apparaît à plus de 15 cm en avant du palet, 3 lectures de suite (robot adverse).

### Marquer (`marquer`)

aucun palet entre le robot et la cage ? se tourner face à la cage → sinon rejoindre un couloir en diagonale, puis se tourner face à la cage → recaler le cap sur le mur (sauf au premier dépôt) → rouler jusqu'à voir le mur à moins de 20 cm, 3 fois de suite → passer la ligne blanche → lâcher le palet → reculer de 10 cm

- Filet de sécurité : arrêt si la position estimée atteint X = 280.
- Sans palet suivant : lâcher en reculant de 40 cm → demi-tour du côté du terrain.

### Passer la ligne blanche (`passerLaLigneBlanche`)

ligne blanche déjà vue puis dépassée pendant le trajet ? lâcher → sinon avancer → voir le blanc 3 fois → puis le gris 3 fois → s'arrêter

- Autre arrêt : mur à moins de 10 cm, 3 lectures de suite. Limite : 150 cm.

### Lâcher (`lacher` et `lacherEtReculerUnPeu`)

ouvrir la pince → reculer (10 ou 40 cm) → fermer la pince

### Recaler le cap sur le mur des cages (`recalerCapSurMur`)

face à la cage → balayer ±20° → prendre la direction où le mur est le plus proche → si l'écart est d'au plus 12° et la distance cohérente à 15 cm près : corriger le cap → se remettre droit face au mur

### Se recaler sur les lignes de couleur (dans `rouler`)

rouler → lire la même couleur 3 fois → trouver la ligne correspondante → si elle est à moins de 12 cm de la position estimée et coupée en travers : corriger X (vert, bleu, blanc) ou Y (jaune, rouge)

- Au départ, la couleur sous le robot (jaune ou rouge) indique le Y de chaque couleur. Une couleur lue au mauvais endroit est ignorée et comptée (« Couleurs ignorees » à l'écran).

### Éviter le robot adverse (dans `rouler`)

objet à moins de 20 cm devant, 3 lectures de suite, plus près que le mur prévu par la carte → s'arrêter → attendre jusqu'à 2 s → parti ? repartir → toujours là ? contourner → recalculer le trajet

- Pas de détection après la ligne blanche adverse (X > 270) : un objet proche y est forcément un mur.
- En allant marquer : « mur » vu avant la ligne blanche alors que X < 215 → même attente, puis contournement et retour face à la cage.

### Contourner (`contourner`)

reculer de 15 cm → tourner de 60° vers le milieu du terrain (ou de l'autre côté si le détour passe sur un palet) → avancer de 35 cm

- Aucun côté libre : pas de contournement. Au plus 2 de suite.

### Arrêt d'urgence (`ArretUrgence`)

appui sur le bouton central → arrêt des roues → exception `Arret` → retour au menu (ou fin du programme)

---

## 6. Lancer le robot

### Matériel et logiciel

- **leJOS EV3 0.9.1** sur la brique, plugin leJOS dans Eclipse.

| Élément | Port |
| --- | --- |
| Roue gauche | C |
| Roue droite | A |
| Pince (moteur moyen) | D |
| Ultrasons | S1 |
| Toucher (bouton) | S3 |
| Couleur | S4 |

### Avant de lancer

1. Poser le robot sur un R de départ, sur notre ligne blanche, face à la cage adverse.
2. **Pince fermée** : sa position au lancement devient la position « fermée ».
3. Droite et gauche s'entendent vus de derrière notre cage, en regardant la cage adverse.

### Quelle classe lancer

En compétition, le programme se lance **depuis l'ordinateur**, en exécutant directement la classe (clic droit > **Run As > LeJOS EV3 Program**). Il démarre dès qu'il est chargé sur la brique. Le menu de `Main` sert aux tests.

| Situation | Classe à lancer |
| --- | --- |
| Qualification, départ à droite | `QualifCapteursDroite` |
| Qualification, départ à gauche | `QualifCapteursGauche` |
| Match, départ côté droit | `MatchDroite` |
| Match, départ côté gauche | `MatchGauche` |
| Tests et réglages | `Main` |

Les classes « droite » passent Y = 150 et les classes « gauche » Y = 50. C'est voulu (voir [Points à éclaircir](#8-points-à-éclaircir)).

### Pendant l'exécution

- **Bouton central** : arrêt d'urgence.
- **Écran** : ligne 1, palet visé (« Dessin: 3 », « Plus proche: 5 », « Scan 360 ») ; ligne 2, nombre de palets marqués ; ligne 4, état des 9 palets (`o` à prendre, `X` marqué, `.` absent, `?` perdu) ; ligne 6, premier problème ; ligne 7, « Obstacle: attente » ou « Contournement ».

### Récupérer les fichiers de la brique

Le robot écrit trois fichiers dans son dossier de travail sur la brique (chemin relatif dans le code) :

- `journal.csv` : étapes et positions (si `JOURNAL = true`) ;
- `scan.csv` : profil de chaque scan (si `DEBUG_SCAN = true`) ;
- `retard.csv` : résultats de `TestRetard`.

Les trois fichiers sont complétés à chaque lancement, jamais effacés.

---

## 7. Bilan de la compétition et pistes d'amélioration

**Résultat** : l'équipe a fini **1re des qualifications**, puis a **perdu 2 matchs sur 3**.

La qualif se joue sur un terrain prévisible : palets à leur place, pas d'adversaire. Le programme était optimisé pour ce cas. En match, le terrain change, et le programme ne savait pas repartir d'une situation imprévue.

### Ce qui aurait dû être prévu

1. **Un départ au centre.** Il n'existe aucune classe de lancement pour le R du centre. Un robot posé au centre avec un programme « droite » ou « gauche » croit être 50 cm à côté : il cherche les palets au mauvais endroit. Il aurait fallu deux lancements de plus : **centre → droite** et **centre → gauche**, avec un Y de départ de 100 et un ordre de palets adapté.
2. **Un mode reprise après un temps mort.** Après une pause, des palets avaient déjà été pris ou enlevés. Le programme repart toujours avec les 9 palets « à prendre ». Il aurait fallu un écran pour indiquer la position de départ réelle et les palets déjà enlevés. La boucle sait déjà gérer un palet « absent ».

### Autres pistes

- Se situer avec ce qui ne bouge pas (murs, lignes de couleur), et ne pas compter sur la position prévue des palets en match : un palet décalé ou retiré en retard trompe le robot.
- Vérifier chaque saisie : avec `UTILISER_BOUTON = false`, une pince fermée sur rien est comptée comme un palet tenu.
- Mesurer les distances marquées « À MESURER » dans `Config`, en particulier `DIST_CENTRE_CAPTEUR_US`.
- S'entraîner tôt en conditions de match : palets enlevés ou décalés, obstacle sur le chemin, relance depuis le centre.

---

## 8. Points à éclaircir

Ces points sont flous ou contradictoires dans le code. Ils sont listés ici au lieu d'être devinés.

1. **Droite et gauche.** `Config` et le commentaire de `QualifCapteurs.jouer` disent « Y = 50 = droite, 150 = gauche ». Les classes de lancement et `Main` passent 150 pour la droite, avec le commentaire « carte en miroir sur ce robot ». La cause n'est pas écrite dans le code.
2. **Fermeture de la pince.** Le commentaire de `Pince` dit que la fermeture pousse jusqu'à la butée et repose le zéro. Le code de `fermer()` retourne simplement à la position 0 du lancement.
3. **Saisie au contact.** Le commentaire en tête d'`Attrapeur` parle d'une avance « jusqu'au contact (capteur tactile) ». Avec `UTILISER_BOUTON = false`, le robot avance de la distance mesurée ; le bouton ne sert qu'à s'arrêter plus tôt.
4. **Réglages de `Scan360`.** Son commentaire cite `VITESSE_SCAN` et `PAS_MESURE_SCAN`. `balayerTout()` utilise en fait `SCAN_TOUR_VITESSE` et `SCAN_TOUR_PAS`.
5. **En-tête de `QualifCapteurs`.** Il décrit « bonne distance + scan de visée ». `allerChercher` fait maintenant des petits pas, puis un scan 360.
6. **Réglages de `Config` jamais utilisés** : `SAUT_SEGMENT`, `DISTANCE_OBSTACLE`, `AMPLITUDE_REVISEE`, `X_LIGNE_ADVERSE`, `MUR_FOND_CM`, `AVANCE_APRES_LIGNE`, `DISTANCE_VISEE`, `ZONE_PALET_CM`.
7. **Méthodes jamais appelées** : `Deplacement.allerVersPoint`, `avancerContinu`, `vitesseScan` ; `Pince.ouvrirSansAttendre`, `calibrer`, `mesurerOuvertureMax` ; `Attrapeur.attraperDevant` (deux versions) ; `ArretUrgence.estDemande` ; `Competences.marquer()` sans paramètre.
8. **`RecepteurScan`.** Aucune classe du robot ne lui envoie de données.
9. **`DEBUG_SCAN = true`** alors que son commentaire dit « Mettre false en match ».
10. **Version de Java.** `.classpath` vise JavaSE-21. À vérifier avec la configuration réellement utilisée pour compiler.
