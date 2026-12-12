package robot;

import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;

/**
 * Reglage manuel de l'ouverture de la pince (menu de Main, "Reglage pince").
 * Chaque appui fait tourner la pince de PAS degres :
 *   GAUCHE : ouvrir   DROITE : fermer
 *   ENTREE : afficher l'angle (valeur pour Config.ANGLE_PINCE_OUVERTE)
 *   ECHAP  : quitter
 * Lancer le programme pince fermee (zero), puis ouvrir pas a pas.
 */
public class ReglagePince {

    /** Degres moteur par appui. */
    static final int PAS = 30;

    public static void lancer(Pince pince) {
        LCD.clear();
        LCD.drawString("Reglage pince", 0, 0);
        LCD.drawString("GAUCHE: ouvrir", 0, 1);
        LCD.drawString("DROITE: fermer", 0, 2);
        LCD.drawString("ENTREE: angle", 0, 3);
        LCD.drawString("ECHAP: quitter", 0, 7);

        while (true) {
            ligne(5, "Position " + pince.position());
            int b = Button.waitForAnyPress();
            if (b == Button.ID_LEFT) {
                pince.tourner(PAS);
            } else if (b == Button.ID_RIGHT) {
                pince.tourner(-PAS);
            } else if (b == Button.ID_ENTER) {
                ligne(6, "ANGLE = " + pince.position());
            } else if (b == Button.ID_ESCAPE) {
                break;
            }
        }
    }

    private static void ligne(int y, String texte) {
        LCD.clear(y);
        LCD.drawString(texte, 0, y);
    }
}