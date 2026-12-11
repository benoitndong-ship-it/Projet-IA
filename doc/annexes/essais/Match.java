package robot;

import lejos.hardware.lcd.LCD;

/**
 * Programme de match (qualification, seul sur le terrain).
 * Ne fait qu'enchainer les competences (classe Competences) :
 *
 *   1. prendre le palet de depart (juste devant, a l'aveugle) -> marquer ;
 *   2. pour chaque ligne, de la plus proche de l'en-but adverse a la plus loin
 *      (X = 210, 150, 90), et dans chaque ligne le palet le plus proche d'abord :
 *      aller chercher -> marquer.
 *   Chaque palet est note sur la carte : marque, absent (rien au scan) ou
 *   perdu en route. Un palet note n'est plus jamais recherche. La carte est
 *   affichee a l'ecran (X marque, o a prendre, . absent, ? perdu).
 *   Fin a DUREE_MATCH_MS : un palet tenu a ce moment est garde (+2 pts).
 *
 * Le robot doit etre pose PINCE FERMEE, face a la cage adverse, sur le R annonce.
 * Bouton central (ENTREE) pendant le match = arret d'urgence (voir ArretUrgence).
 *
 * A FAIRE plus tard : eviter le robot adverse (phase avec deux robots).
 */
public class Match {

    /** Ligne du palet pris a l'aveugle au depart. */
    static final double LIGNE_DEPART = 90;
    /** Ordre des lignes apres le premier palet : la plus proche de l'en-but adverse d'abord. */
    static final double[] ORDRE_LIGNES = {210, 150, 90};
    /** Les lignes (X) et rangees (Y) de palets : la carte des 9 croisements. */
    static final double[] X_PALETS = {90, 150, 210};
    static final double[] Y_PALETS = {50, 100, 150};

    // Etat de chaque palet de la carte
    static final int A_PRENDRE = 0, MARQUE = 1, ABSENT = 2, PERDU = 3;
    static final char[] SYMBOLES = {'o', 'X', '.', '?'};

    private final Deplacement dep;
    private final Competences comp;
    private int marques = 0;
    /** etat[i][k] : palet de la ligne X_PALETS[i], rangee Y_PALETS[k]. */
    private final int[][] etat = new int[3][3];

    public Match(Deplacement dep, Pince pince, Capteurs capteurs, Attrapeur attrapeur) {
        this.dep = dep;
        this.comp = new Competences(dep, pince, capteurs, attrapeur);
    }

    /** @param yDepart 50 (R de droite), 100 (centre) ou 150 (gauche), vu de derriere le robot */
    public void jouer(double yDepart) {
        long fin = System.currentTimeMillis() + Config.DUREE_MATCH_MS;
        dep.definirPose(Config.X_DEPART, yDepart, Config.CAP_CAGE_ADVERSE);
        comp.apprendreCouleurDepart(yDepart);   // jaune ou rouge sous le capteur au depart

        // 1. Le palet de depart (toujours la au coup d'envoi) : on va marquer quoi qu'il arrive
        int i0 = indice(X_PALETS, LIGNE_DEPART), k0 = indice(Y_PALETS, yDepart);
        afficher("Palet devant", LIGNE_DEPART, yDepart);
        comp.prendrePaletDepart(LIGNE_DEPART, yDepart);
        if (comp.marquer()) noter(i0, k0, MARQUE); else noter(i0, k0, PERDU);

        // 2. Les autres, ligne par ligne, le plus proche du robot d'abord dans chaque ligne
        for (double x : ORDRE_LIGNES) {
            int i = indice(X_PALETS, x);
            int k;
            while ((k = plusProcheAPrendre(i)) >= 0) {
                ArretUrgence.verifier();
                if (System.currentTimeMillis() >= fin) { finir(); return; }

                afficher("Vers palet", x, Y_PALETS[k]);
                if (!comp.allerChercher(x, Y_PALETS[k])) {
                    noter(i, k, ABSENT);                         // rien vu au scan
                    continue;
                }
                if (System.currentTimeMillis() >= fin) { finir(); return; }   // on le garde (+2 pts)
                noter(i, k, comp.marquer() ? MARQUE : PERDU);
            }
        }
        finir();
    }

    // =====================================================================
    // Suivi des palets
    // =====================================================================

    private void noter(int i, int k, int e) {
        etat[i][k] = e;
        if (e == MARQUE) marques++;
    }

    /** Rangee du palet A_PRENDRE de la ligne i la plus proche du robot (en Y), ou -1. */
    private int plusProcheAPrendre(int i) {
        double y = dep.getPose().getY();
        int meilleur = -1;
        for (int k = 0; k < Y_PALETS.length; k++) {
            if (etat[i][k] != A_PRENDRE) continue;
            if (meilleur < 0 || Math.abs(Y_PALETS[k] - y) < Math.abs(Y_PALETS[meilleur] - y)) meilleur = k;
        }
        return meilleur;
    }

    private static int indice(double[] t, double v) {
        for (int i = 0; i < t.length; i++) if (t[i] == v) return i;
        return -1;
    }

    /**
     * La carte des palets en 3 lignes d'ecran, vue de derriere le robot au
     * depart (cage adverse en haut) : X marque, o a prendre, . absent, ? perdu.
     */
    private void dessinerCarte(int ligneEcran) {
        for (int i = X_PALETS.length - 1; i >= 0; i--) {          // X = 210 en haut
            StringBuilder sb = new StringBuilder("  ");
            for (int k = Y_PALETS.length - 1; k >= 0; k--) {      // gauche (Y = 150) a gauche
                sb.append(SYMBOLES[etat[i][k]]).append(' ');
            }
            LCD.drawString(sb.toString(), 0, ligneEcran + (X_PALETS.length - 1 - i));
        }
    }

    /**
     * Lance un match avec l'arret d'urgence : un appui sur le bouton central
     * arrete le robot et rend la main (pas besoin de redemarrer).
     * Utilise par le menu de Main et par MatchGauche / MatchCentre / MatchDroite.
     */
    public static void jouerAvecArret(Deplacement dep, Pince pince, Capteurs capteurs,
                                      Attrapeur attrapeur, double yDepart) {
        ArretUrgence.armer(dep);
        try {
            new Match(dep, pince, capteurs, attrapeur).jouer(yDepart);
        } catch (ArretUrgence.Arret a) {
            LCD.clear();
            LCD.drawString("Arret demande", 0, 0);
        } finally {
            ArretUrgence.desarmer();
            dep.arreter();
        }
    }

    /** Indice du palet non fait le plus proche du robot en Y, ou -1. */
    private int plusProcheRestant(boolean[] fait) {
        double y = dep.getPose().getY();
        int meilleur = -1;
        for (int k = 0; k < Y_PALETS.length; k++) {
            if (fait[k]) continue;
            if (meilleur < 0 || Math.abs(Y_PALETS[k] - y) < Math.abs(Y_PALETS[meilleur] - y)) meilleur = k;
        }
        return meilleur;
    }

    private void finir() {
        LCD.clear();
        LCD.drawString("Fin du match", 0, 0);
        LCD.drawString("Marques : " + marques, 0, 1);
        dessinerCarte(3);
        LCD.drawString("Couleurs ignorees " + comp.incoherences(), 0, 7);
    }

    private void afficher(String texte, double x, double y) {
        LCD.clear();
        LCD.drawString(texte, 0, 0);
        LCD.drawString("x" + (int) x + " y" + (int) y, 0, 1);
        LCD.drawString("Marques : " + marques, 0, 2);
        dessinerCarte(4);
    }
}
