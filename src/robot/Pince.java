package robot;

import lejos.hardware.motor.EV3MediumRegulatedMotor;
import lejos.robotics.RegulatedMotor;
import lejos.utility.Delay;

/**
 * Ouvre et ferme la pince (moteur moyen).
 *
 * Le zero est la position de la pince au lancement du programme :
 * la pince doit donc etre FERMEE au lancement.
 * ouvrir() va a Config.ANGLE_PINCE_OUVERTE, fermer() revient a 0.
 */
public class Pince {

    private final RegulatedMotor moteur;
    private boolean ouverte = false;

    public Pince() {
        moteur = new EV3MediumRegulatedMotor(Config.PORT_PINCE);
        moteur.setSpeed(Config.VITESSE_PINCE);
        moteur.resetTachoCount();   // position actuelle = zero (pince fermee)
        ouverte = false;
    }

    /** Ferme la pince : retour a la position du lancement. */
    public void fermer() {
        allerA(0);
        ouverte = false;
    }

    /** Ouvre la pince a Config.ANGLE_PINCE_OUVERTE. A appeler pince fermee. */
    public void ouvrir() {
        allerA(Config.ANGLE_PINCE_OUVERTE);
        ouverte = true;
    }

    public boolean estOuverte() {
        return ouverte;
    }

    /** Position actuelle du moteur (pour regler ANGLE_PINCE_OUVERTE). */
    public int position() {
        return moteur.getTachoCount();
    }

    /**
     * Tourne la pince de quelques degres, pour ReglagePince.
     * Positif = ouverture, negatif = fermeture. 1 seconde au plus.
     */
    public void tourner(int degres) {
        boolean sensPositif = (Config.ANGLE_PINCE_OUVERTE >= 0);
        moteur.rotate(sensPositif ? degres : -degres, true);
        long fin = System.currentTimeMillis() + 1000;
        while (moteur.isMoving() && System.currentTimeMillis() < fin) {
            Delay.msDelay(10);
        }
        moteur.stop();
    }

    /** Va a une position, en coupant le moteur apres Config.DELAI_PINCE_MS (palet qui bloque). */
    private void allerA(int position) {
        moteur.rotateTo(position, true);
        long fin = System.currentTimeMillis() + Config.DELAI_PINCE_MS;
        while (moteur.isMoving() && System.currentTimeMillis() < fin) {
            Delay.msDelay(10);
        }
        moteur.stop();
    }
}
