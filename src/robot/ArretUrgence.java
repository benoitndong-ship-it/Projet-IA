package robot;

import lejos.hardware.Button;
import lejos.utility.Delay;

/**
 * Arret d'urgence : un appui sur le bouton central arrete le robot
 * et rend la main au programme, sans redemarrer la brique.
 *
 * armer() lance une surveillance du bouton. A l'appui, les roues s'arretent
 * et verifier() leve l'exception Arret dans les boucles du robot.
 */
public class ArretUrgence {

    /** Levee par verifier() quand l'arret est demande. */
    public static class Arret extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static volatile boolean demande = false;
    private static volatile boolean actif = false;

    /** Lance la surveillance du bouton central (toutes les 20 ms). */
    public static void armer(final Deplacement dep) {
        demande = false;
        // Attendre que le bouton qui a lance l'action soit relache
        while (Button.ENTER.isDown()) Delay.msDelay(10);
        actif = true;
        Thread veilleur = new Thread() {
            public void run() {
                while (actif) {
                    if (Button.ENTER.isDown()) {
                        demande = true;
                        dep.arreter();
                        actif = false;
                    }
                    Delay.msDelay(20);
                }
            }
        };
        veilleur.setDaemon(true);   // ne bloque pas la fin du programme
        veilleur.start();
    }

    /** Arrete la surveillance. */
    public static void desarmer() {
        actif = false;
    }

    /** A appeler dans les boucles : leve Arret si l'arret est demande. */
    public static void verifier() {
        if (demande) throw new Arret();
    }
}
