package robot;

import lejos.hardware.lcd.LCD;
import lejos.robotics.navigation.Pose;

/**
 * Qualification "en brut" : tous les deplacements sont calcules a partir de la
 * carte. Seul le premier palet est scanne, pour calibrer le robot au depart ;
 * ensuite, aucun capteur (ni scan, ni couleur, ni bouton). On suppose que les
 * palets sont exactement sur les croisements et que le robot se deplace juste.
 *
 * Ordre : le palet juste devant, puis la ligne X = 210, puis 150, puis 90 ;
 * dans chaque ligne, le palet le plus proche du robot d'abord.
 *
 * Pour chaque palet :
 *   ALLER CHERCHER : longer le couloir jusqu'a cote du palet -> se tourner vers
 *                    lui -> ouvrir la pince -> avancer pour l'avoir au fond de la
 *                    pince -> fermer.
 *   MARQUER        : rejoindre le couloir en diagonale -> se tourner vers la cage
 *                    adverse -> rouler jusqu'a X_DEPOT_BRUT -> ouvrir -> reculer
 *                    -> fermer -> demi-tour cote terrain.
 *
 * Seul reglage a mesurer : Config.AVANCE_PALET_DEPART (il donne la distance
 * centre du robot -> fond de la pince). Bouton central = arret d'urgence.
 */
public class Qualif {

    // ---- Carte (cm) ----
    static final double[] X_PALETS = {90, 150, 210};
    static final double[] Y_PALETS = {50, 100, 150};
    static final double[] ORDRE_LIGNES = {210, 150, 90};
    static final double LIGNE_DEPART = 90;
    static final double[] COULOIRS = {75, 125};

    // ---- Trajets ----
    /** On s'arrete a cette distance (en X) a cote du palet, dans le couloir, avant d'aller le prendre. */
    static final double RECUL_APPROCHE_X = 40;
    /** Pour rejoindre un couloir en diagonale : on avance de ca en X pendant le decalage. */
    static final double DIAGONALE_X = 40;
    /** Position du centre du robot pour lacher le palet (le palet est alors ~15 cm plus loin, dans l'en-but). */
    static final double X_DEPOT_BRUT = 265;
    /** Recul apres avoir lache le palet. */
    static final double RECUL_APRES_DEPOT = 40;

    private final Deplacement dep;
    private final Pince pince;
    private final Competences comp;
    /** Distance centre des roues -> fond de la pince, deduite du palet de depart. */
    private final double centrePince;
    private int marques = 0;

    public Qualif(Deplacement dep, Pince pince, Competences comp) {
        this.dep = dep;
        this.pince = pince;
        this.comp = comp;
        this.centrePince = (LIGNE_DEPART - Config.X_DEPART) - Config.AVANCE_PALET_DEPART;
    }

    /** @param yDepart 50 = R de droite (vu de derriere le robot) */
    public void jouer(double yDepart) {
        long fin = System.currentTimeMillis() + Config.DUREE_MATCH_MS;
        dep.definirPose(Config.X_DEPART, yDepart, Config.CAP_CAGE_ADVERSE);
        boolean[][] pris = new boolean[3][3];

        // 1. Le palet juste devant : petit scan pour CALIBRER le robot (cap et
        //    position) sur ce palet connu, puis saisie -> marquer. Ensuite, tout en brut.
        afficher("Palet devant", LIGNE_DEPART, yDepart);
        comp.prendrePaletDepart(LIGNE_DEPART, yDepart);
        marquer();
        pris[indice(X_PALETS, LIGNE_DEPART)][indice(Y_PALETS, yDepart)] = true;

        // 2. Les autres, ligne par ligne
        for (double x : ORDRE_LIGNES) {
            int i = indice(X_PALETS, x);
            int k;
            while ((k = plusProche(pris[i])) >= 0) {
                if (System.currentTimeMillis() >= fin) { finir(); return; }
                pris[i][k] = true;
                double y = Y_PALETS[k];
                afficher("Vers palet", x, y);

                double couloir = couloirPour(y);
                allerA(dep.getPose().getX(), couloir);   // dans le couloir
                allerA(x + RECUL_APPROCHE_X, couloir);    // a cote du palet
                prendre(x, y);
                if (System.currentTimeMillis() >= fin) { finir(); return; }   // on le garde
                marquer();
            }
        }
        finir();
    }

    // =====================================================================
    // Competences en brut
    // =====================================================================

    /** PRENDRE : se tourner vers le palet -> ouvrir -> avancer jusqu'a l'avoir au fond -> fermer. */
    private void prendre(double x, double y) {
        Pose p = dep.getPose();
        double dx = x - p.getX(), dy = y - p.getY();
        double d = Math.sqrt(dx * dx + dy * dy);
        dep.orienterVers(Math.toDegrees(Math.atan2(dy, dx)));
        ArretUrgence.verifier();
        pince.ouvrirSansAttendre();                // la pince s'ouvre pendant qu'on avance
        dep.avancer(d - centrePince);
        ArretUrgence.verifier();
        pince.fermer();
    }

    /** MARQUER : couloir en diagonale -> face a la cage -> rouler -> lacher -> reculer -> demi-tour. */
    private void marquer() {
        LCD.clear();
        LCD.drawString("Vers en-but", 0, 0);
        Pose p = dep.getPose();
        double xCouloir = Math.min(p.getX() + DIAGONALE_X, X_DEPOT_BRUT - 20);
        allerA(Math.max(xCouloir, p.getX()), couloirPour(p.getY()));
        dep.orienterVers(Config.CAP_CAGE_ADVERSE);
        ArretUrgence.verifier();
        dep.avancer(X_DEPOT_BRUT - dep.getPose().getX());
        ArretUrgence.verifier();
        pince.ouvrir();
        dep.reculer(RECUL_APRES_DEPOT);
        pince.fermer();
        marques++;
        demiTourCoteTerrain();
    }

    /** ALLER A (x, y) : se tourner vers le point -> avancer. */
    private void allerA(double x, double y) {
        ArretUrgence.verifier();
        Pose p = dep.getPose();
        double dx = x - p.getX(), dy = y - p.getY();
        double d = Math.sqrt(dx * dx + dy * dy);
        if (d < 2) return;
        dep.orienterVers(Math.toDegrees(Math.atan2(dy, dx)));
        ArretUrgence.verifier();
        dep.avancer(d);
        ArretUrgence.verifier();
    }

    /** Demi-tour vers notre camp, en tournant du cote du terrain (jamais vers le mur proche). */
    private void demiTourCoteTerrain() {
        double delta = Deplacement.normaliser(Config.CAP_CAGE_PERSO - dep.getCap());
        double y = dep.getPose().getY();
        if (y < 100 && delta < 0) delta += 360;
        if (y > 100 && delta > 0) delta -= 360;
        dep.tourner(delta);
        ArretUrgence.verifier();
    }

    // =====================================================================
    // Outils
    // =====================================================================

    private static double couloirPour(double y) {
        return (Math.abs(y - COULOIRS[0]) <= Math.abs(y - COULOIRS[1])) ? COULOIRS[0] : COULOIRS[1];
    }

    /** Rangee pas encore prise la plus proche du robot (en Y), ou -1. */
    private int plusProche(boolean[] pris) {
        double y = dep.getPose().getY();
        int meilleur = -1;
        for (int k = 0; k < Y_PALETS.length; k++) {
            if (pris[k]) continue;
            if (meilleur < 0 || Math.abs(Y_PALETS[k] - y) < Math.abs(Y_PALETS[meilleur] - y)) meilleur = k;
        }
        return meilleur;
    }

    private static int indice(double[] t, double v) {
        for (int i = 0; i < t.length; i++) if (t[i] == v) return i;
        return -1;
    }

    private void afficher(String texte, double x, double y) {
        LCD.clear();
        LCD.drawString(texte, 0, 0);
        LCD.drawString("x" + (int) x + " y" + (int) y, 0, 1);
        LCD.drawString("Marques : " + marques, 0, 2);
    }

    private void finir() {
        LCD.clear();
        LCD.drawString("Fin qualif", 0, 0);
        LCD.drawString("Marques : " + marques, 0, 1);
    }

    /** Lance la qualification avec l'arret d'urgence (bouton central). */
    public static void jouerAvecArret(Deplacement dep, Pince pince, Capteurs capteurs,
                                      Attrapeur attrapeur, double yDepart) {
        ArretUrgence.armer(dep);
        try {
            new Qualif(dep, pince, new Competences(dep, pince, capteurs, attrapeur)).jouer(yDepart);
        } catch (ArretUrgence.Arret a) {
            LCD.clear();
            LCD.drawString("Arret demande", 0, 0);
        } finally {
            ArretUrgence.desarmer();
            dep.arreter();
        }
    }
}
