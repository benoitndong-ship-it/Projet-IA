package robot;

/**
 * Qualification, depart sur le R de droite (vu de derriere le robot, face a la cage adverse).
 * A lancer depuis l'ordinateur : demarre tout de suite. Bouton central = arret d'urgence.
 */
public class QualifCapteursDroite {
    public static void main(String[] args) {
        QualifCapteurs.lancer("Qualif droite", 150);   // Y = 150 : carte en miroir sur ce robot (verifie sur le terrain)
    }
}