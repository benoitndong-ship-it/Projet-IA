package robot;

/**
 * Qualification, depart sur le R de gauche (vu de derriere le robot, face a la
 * cage adverse). Lancer cette classe depuis l'ordinateur : elle demarre tout
 * de suite. Bouton central = arret d'urgence.
 */
public class QualifCapteursGauche {
    public static void main(String[] args) {
        QualifCapteurs.lancer("Qualif gauche", 50);   // carte en miroir sur ce robot
    }
}