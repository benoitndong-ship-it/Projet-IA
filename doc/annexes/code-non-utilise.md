# Code non utilisé retiré du programme final

Ce code était dans les classes finales, mais n'était **appelé nulle part**. Nous l'avons retiré pour rendre le code plus lisible. Le fonctionnement du robot n'a pas changé.

Il est gardé ici pour mémoire, avec ce qu'il faisait. Les essais abandonnés plus importants sont dans `essais/`.

## Pince.ouvrirSansAttendre()

Lance l'ouverture de la pince et rend la main tout de suite, pour que le robot puisse avancer en même temps. Jamais utilisée : le robot ouvre toujours la pince avant d'avancer.

```java
    /** Lance l'ouverture et rend la main tout de suite (le robot peut avancer). */
    public void ouvrirSansAttendre() {
        moteur.rotateTo(Config.ANGLE_PINCE_OUVERTE, true);
        ouverte = true;
    }
```

## Deplacement.allerVersPoint(x, y)

Se tourne vers un point du terrain, puis y va en ligne droite. Jamais utilisée : `Competences.allerA` fait la même chose en surveillant les capteurs pendant le trajet.

```java
    /** Va en ligne droite vers un point (x, y) du repère de départ. */
    public void allerVersPoint(float x, float y) {
        Pose pose = getPose();
        Point cible = new Point(x, y);
        orienterVers(pose.angleTo(cible));
        avancer(pose.distanceTo(cible));
    }
```

## Fermeture de la pince jusqu'à la butée

Nous avons commencé à écrire une fermeture de la pince qui pousse jusqu'à sa butée, pour qu'elle se recale toute seule. Nous nous sommes embrouillés et nous l'avons supprimée. La pince finale va simplement à des positions fixes. L'idée tenait en quelques lignes :

```java
// Pousser tant que le compteur du moteur bouge : quand il ne bouge plus, la pince est en butee
int precedent = moteur.getTachoCount();
while (Math.abs(moteur.getTachoCount() - precedent) >= 3) {
    precedent = moteur.getTachoCount();
    Delay.msDelay(150);
}
moteur.stop();
```
