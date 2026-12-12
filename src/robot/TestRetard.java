package robot;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;
import lejos.utility.Delay;

/**
 * Mesure le retard de lecture du capteur a ultrasons (menu de Main, "Mesurer retard").
 *
 * Le robot balaie le meme palet vers la gauche, puis vers la droite. Le retard
 * decale le palet dans le sens de rotation : la moitie de l'ecart entre les deux
 * angles donne le retard.
 *     retard (ms) = (angle aller - angle retour) / 2 / VITESSE_SCAN * 1000
 *
 * Mise en place : un seul palet a environ 50 cm devant le robot, rien d'autre
 * a moins de 70 cm. Resultats dans retard.csv et a l'ecran (lignes 0 a 3).
 */
public class TestRetard {

    static final int ESSAIS = 4;
    /** Pas fin (deg) : un pas de 10 deg serait trop grossier pour voir le decalage. */
    static final double PAS_FIN_DEG = 2.0;
    static final double AMPLITUDE = 45.0;

    public static void lancer(Attrapeur att) {
        LCD.clear();
        LCD.drawString("Mesure du retard", 0, 0);
        LCD.drawString("1 palet a ~50cm", 0, 2);
        LCD.drawString("devant le robot", 0, 3);
        LCD.drawString("Entree: depart", 0, 5);
        LCD.drawString("Echap: annuler", 0, 6);
        int b;
        do { b = Button.waitForAnyPress(); } while (b != Button.ID_ENTER && b != Button.ID_ESCAPE);
        if (b == Button.ID_ESCAPE) {
            LCD.clear();
            LCD.drawString("Annule", 0, 0);
            return;
        }

        double somme = 0.0;
        int valides = 0;
        PrintWriter out = ouvrirFichier();

        for (int k = 1; k <= ESSAIS; k++) {
            LCD.clear();
            LCD.drawString("Essai " + k + "/" + ESSAIS, 0, 0);

            Attrapeur.Candidat aller = att.plusProche(att.balayer(-AMPLITUDE, AMPLITUDE, PAS_FIN_DEG));
            Attrapeur.Candidat retour = att.plusProche(att.balayer(AMPLITUDE, -AMPLITUDE, PAS_FIN_DEG));

            if (aller == null || retour == null) {
                LCD.drawString("Palet non vu", 0, 2);
                if (out != null) out.println(k + ";non vu");
                Delay.msDelay(1500);
                continue;
            }

            double demiEcart = (aller.angle - retour.angle) / 2.0;
            double retardMs = demiEcart / Config.VITESSE_SCAN * 1000.0;
            somme += retardMs;
            valides++;

            LCD.drawString("aller  " + arrondi(aller.angle), 0, 2);
            LCD.drawString("retour " + arrondi(retour.angle), 0, 3);
            LCD.drawString("retard " + arrondi(retardMs) + " ms", 0, 5);
            if (out != null) {
                out.println(k + ";" + aller.angle + ";" + retour.angle + ";" + retardMs);
            }
            Delay.msDelay(1500);
        }
        if (out != null && valides > 0) {
            double moyenne = somme / valides;
            out.println("moyenne;" + moyenne + ";total a mettre;"
                    + (Config.RETARD_ULTRASONS_MS + moyenne));
        }
        if (out != null) out.close();

        // Resultat sur les lignes 0 a 3 (Main affiche la suite)
        LCD.clear();
        if (valides == 0) {
            LCD.drawString("Aucun essai valide", 0, 0);
            LCD.drawString("Palet bien place ?", 0, 1);
        } else {
            double moyenne = somme / valides;
            double total = Config.RETARD_ULTRASONS_MS + moyenne;
            LCD.drawString("Ok " + valides + "/" + ESSAIS + " : " + arrondi(moyenne) + "ms", 0, 0);
            LCD.drawString("A mettre (Config)", 0, 1);
            LCD.drawString("RETARD_ULTRASONS", 0, 2);
            LCD.drawString("_MS = " + arrondi(total), 0, 3);
        }
    }

    private static String arrondi(double v) {
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }

    /** retard.csv a cote du programme ; null si impossible (le test continue). */
    private static PrintWriter ouvrirFichier() {
        try {
            PrintWriter out = new PrintWriter(new FileWriter("retard.csv", true));
            out.println("essai;angle aller;angle retour;retard ms");
            return out;
        } catch (IOException e) {
            return null;
        }
    }
}