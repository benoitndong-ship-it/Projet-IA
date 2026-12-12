package robot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import lejos.hardware.lcd.LCD;

/**
 * Test du scan complet (menu de Main, "Scan 360").
 * Utilise le meme scan que le match (Attrapeur.balayerTout, reglages
 * SCAN_TOUR_PAS et SCAN_TOUR_VITESSE de Config) et affiche les palets trouves,
 * du plus proche au plus loin (lignes 0 a 3 et 6 de l'ecran).
 */
public class Scan360 {

    public static void lancer(Attrapeur att) {
        LCD.clear();
        LCD.drawString("Scan 360...", 0, 0);

        long debut = System.currentTimeMillis();
        ArrayList<Attrapeur.Candidat> palets = att.balayerTout();
        double duree = (System.currentTimeMillis() - debut) / 1000.0;

        // Du plus proche au plus loin
        Collections.sort(palets, new Comparator<Attrapeur.Candidat>() {
            public int compare(Attrapeur.Candidat a, Attrapeur.Candidat b) {
                return Double.compare(a.distance, b.distance);
            }
        });

        LCD.clear();
        LCD.drawString(palets.size() + " palet(s) " + arrondi(duree) + "s", 0, 0);
        if (palets.isEmpty()) {
            LCD.drawString("Aucun palet vu", 0, 1);
            return;
        }
        // 3 lignes disponibles pour les palets
        for (int i = 0; i < palets.size() && i < 3; i++) {
            Attrapeur.Candidat c = palets.get(i);
            LCD.drawString((i + 1) + ") " + Math.round(c.angle) + "deg "
                    + Math.round(c.distance) + "cm", 0, i + 1);
        }
        if (palets.size() > 3) {
            LCD.drawString("+" + (palets.size() - 3) + " autre(s)", 0, 6);
        }
    }

    private static String arrondi(double v) {
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }
}