package robot;

import lejos.hardware.Battery;
import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;

/**
 * Verification avant match et mise dans l'etat initial.
 * Se lance depuis le menu de Main (entree "Verif avant match").
 *
 * Controle ce que le robot peut verifier seul, une ligne par controle
 * (OK ou PB), puis laisse le robot dans son etat de depart :
 *  - pince fermee a fond, zero de la pince recale ;
 *  - position remise a (0, 0), cap 0 = face a la cage adverse.
 *
 * Ce qui ne peut pas etre verifie par le robot (chassis, cables, placement)
 * est dans la checklist papier.
 */
public class VerifMatch {

    /** Ecart toléré entre la position d'ouverture visee et celle atteinte (deg). */
    static final int TOLERANCE_OUVERTURE = 60;
    /** Une ouverture plus longue que ca signale un probleme (ms). */
    static final long OUVERTURE_MAX_MS = 2000;

    public static void lancer(Deplacement dep, Pince pince, Capteurs capteurs) {
        LCD.clear();
        LCD.drawString("Verif avant match", 0, 0);
        int problemes = 0;

        try {
            // 1. Batterie
            float volts = Battery.getVoltage();
            boolean ok = volts >= Config.BATTERIE_MIN_V;
            afficher(1, "Batterie " + arrondi(volts) + "V", ok);
            if (!ok) problemes++;

            // 2. Bouton avant relache (pas de palet, rien de coince)
            ok = !capteurs.estTouche();
            afficher(2, "Bouton avant", ok);
            if (!ok) problemes++;

            // 3. Pince : fermeture a fond (recale le zero), ouverture chronometree, fermeture
            afficher(3, "Pince...", true);
            pince.fermer();
            long debut = System.currentTimeMillis();
            pince.ouvrir();
            long dureeOuverture = System.currentTimeMillis() - debut;
            int positionOuverte = pince.position();
            pince.fermer();
            boolean ouvertureAtteinte =
                    Math.abs(positionOuverte - Config.ANGLE_PINCE_OUVERTE) <= TOLERANCE_OUVERTURE;
            boolean fermeeAFond = Math.abs(pince.position()) <= Pince.TOLERANCE_ZERO;
            ok = ouvertureAtteinte && fermeeAFond && dureeOuverture <= OUVERTURE_MAX_MS;
            if (!ouvertureAtteinte) {
                // Bloquee avant l'angle de Config : butee plus proche que prevu, ou obstacle
                afficher(3, "Pince bloq " + positionOuverte, false);
            } else if (!fermeeAFond) {
                afficher(3, "Pince pas fermee", false);
            } else {
                afficher(3, "Pince " + arrondi(dureeOuverture / 1000.0) + "s", ok);
            }
            if (!ok) problemes++;

            // 4. Ultrasons : une distance lisible
            float d = capteurs.distanceCm();
            ok = !Float.isNaN(d) && d >= 3f;
            afficher(4, "US " + (Float.isInfinite(d) ? "MAX" : (Math.round(d) + "cm")), ok);
            if (!ok) problemes++;

            // 5. Couleur : le capteur renvoie quelque chose
            float[] c = capteurs.rgb();
            ok = (c[0] + c[1] + c[2]) > 0.02f;
            afficher(5, "Couleur", ok);
            if (!ok) problemes++;

            // 6. Pas de mode debug en match (ecrire scan.csv fait perdre du temps)
            ok = !Config.DEBUG_SCAN;
            afficher(6, ok ? "Debug coupe" : "DEBUG_SCAN true", ok);
            if (!ok) problemes++;

            // Etat initial : position de depart
            dep.reinitialiserPose();

        } catch (Exception e) {
            problemes++;
            LCD.clear(7);
            LCD.drawString("Erreur " + e.getClass().getSimpleName(), 0, 7);
            Button.waitForAnyPress();
        }

        LCD.clear(7);
        LCD.drawString(problemes == 0 ? "PRET  (Entree)" : problemes + " PB  (Entree)", 0, 7);
        int b;
        do { b = Button.waitForAnyPress(); } while (b != Button.ID_ENTER && b != Button.ID_ESCAPE);
    }

    /** Une ligne : texte a gauche, OK ou PB en colonne 15. */
    private static void afficher(int y, String texte, boolean ok) {
        LCD.clear(y);
        LCD.drawString(texte, 0, y);
        LCD.drawString(ok ? "OK" : "PB", 15, y);
    }

    private static String arrondi(double v) {
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }
}
