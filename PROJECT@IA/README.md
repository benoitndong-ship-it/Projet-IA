# Projet robot LEVO / EV3

Programme Java leJOS pour le robot EV3. Le projet Eclipse complet se trouve dans ce dossier (`.project`, `.classpath`, `.settings` et `src`).

## Importer dans Eclipse

1. Installer une version d'Eclipse compatible avec le plugin **leJOS EV3** et configurer le runtime EV3.
2. Cloner le depot du groupe sur l'ordinateur.
3. Dans Eclipse, choisir **File > Import > Existing Projects into Workspace**, puis selectionner le dossier `FirstApp` clone.
4. Verifier que la bibliotheque **LEJOS_EV3_LIBRARY_CONTAINER** est resolue dans le Build Path.
5. Pour lancer le menu du robot, executer `robot.Main` sur la brique EV3 avec le plugin leJOS.

Un Eclipse vide ne suffit pas a lui seul : le plugin/runtime leJOS EV3 et une connexion reseau vers la brique sont necessaires pour construire et envoyer le programme.

## Organisation

- `src/robot/` : code Java du robot.
- `src/FirstApp.java` : exemple de demarrage leJOS.
- `docs/ProjetRobotique.pdf` : document de reference du projet.
- `RecepteurScan` : outil PC qui recoit les mesures sur le port TCP 5555 et les ajoute dans `src/robot/scan360.csv`.

## Ports du robot

Les ports sont definis dans `src/robot/Config.java` : roues C et A, pince D, ultrasons S1, toucher S3 et couleur S4. Verifier le cablage reel avant l'execution.

## Mesures de scan

Le scan du programme principal ecrit ses donnees sur la brique dans `scan.csv` lorsque `Config.DEBUG_SCAN` vaut `true`. `RecepteurScan` est un outil PC separe; le code du robot doit lui envoyer les lignes pour qu'il recoive des donnees. Il ne remplace pas le scan du programme principal.

Les fichiers `.jar`, `.class`, `bin/`, les metadonnees locales Eclipse et les CSV d'essai sont exclus du depot; les sources et la configuration Eclipse sont conservees.
