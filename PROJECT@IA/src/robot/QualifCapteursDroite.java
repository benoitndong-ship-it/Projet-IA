package robot;

/**
 * Qualification, depart sur le R de droite (vu de derriere le robot, face a la
 * cage adverse). Lancer cette classe depuis l'ordinateur : elle demarre tout
 * de suite. Bouton central = arret d'urgence.
 */
public class QualifCapteursDroite {
    public static void main(String[] args) {
        QualifCapteurs.lancer("Qualif droite", 150);   // carte en miroir sur ce robot
    }
}