package robot;

import lejos.hardware.Button;
import lejos.hardware.lcd.LCD;
import lejos.robotics.navigation.Pose;
import lejos.utility.Delay;

/**
 * Qualification AVEC capteurs : UNE SEULE BOUCLE. A chaque tour, le robot
 * prend une seule decision, la premiere de cette liste qui s'applique :
 *
 *   1. ARRET      : temps fini (ou bouton central)  -> stop
 *   2. JE TIENS   : un palet dans la pince          -> le marquer
 *   3. JE CHERCHE : choisir le palet suivant         -> aller le chercher
 *                   (s'approcher -> scan en tournant -> sinon bonne distance
 *                    + scan de visee -> saisie)
 *
 * QUEL PALET ? L'ordre du dessin sert de guide :
 *
 *        cage adverse
 *     4     3     2        X = 210
 *     5     6     7        X = 150
 *     9     8     1        X = 90
 *        notre cage        (depart sur le R de droite, sous le 1)
 *
 * Au premier PROBLEME, on passe au palet restant LE PLUS PROCHE du robot,
 * jusqu'a la fin. Un probleme, c'est : palet pas vu, depot sans voir le mur,
 * palet perdu en route.
 *
 * PAS D'ACHARNEMENT : ECHECS_MAX echecs sur un palet -> il est raye (absent).
 *
 * Journal : chaque etape va dans journal.csv. Bouton central = arret d'urgence.
 */
public class QualifCapteurs {

    /** L'ordre du dessin, depart a droite : {X, Y} de chaque palet. */
    static final double[][] ORDRE_DROITE = {
        {90, 50},                            // 1 : devant le robot
        {210, 50}, {210, 100}, {210, 150},   // 2, 3, 4
        {150, 150}, {150, 100}, {150, 50},   // 5, 6, 7
        {90, 100}, {90, 150}                 // 8, 9
    };

    /**
     * L'ordre en MATCH, depart a droite. Les 3 premiers comme en qualif (le
     * robot adverse part en face, de l'autre cote) -> la ligne du milieu de
     * notre cote vers le sien (7, 6, 5) -> ceux qu'il a sans doute deja pris
     * (8, 9, 4) : pas vus au scan -> on passe au suivant.
     */
    static final double[][] ORDRE_MATCH = {
        {90, 50}, {210, 50}, {210, 100},     // 1, 2, 3
        {150, 50}, {150, 100}, {150, 150},   // 7, 6, 5
        {90, 100}, {90, 150}, {210, 150}     // 8, 9, 4
    };

    /** Echecs sur un meme palet avant de le rayer. */
    static final int ECHECS_MAX = 2;

    static final int A_PRENDRE = 0, MARQUE = 1, ABSENT = 2, PERDU = 3;
    static final char[] SYMBOLES = {'o', 'X', '.', '?'};

    private final Deplacement dep;
    private final Competences comp;
    private final double[][] ordre;
    /** true en MATCH : un palet pas vu a ete pris par l'adversaire -> raye tout de suite, on garde l'ordre. */
    private final boolean match;
    private final int[] etat, echecs;
    private final double[][] palets;
    private int marques = 0;
    private boolean probleme = false;
    private String raison = null;

    public QualifCapteurs(Deplacement dep, Competences comp) {
        this(dep, comp, ORDRE_DROITE, false);
    }

    public QualifCapteurs(Deplacement dep, Competences comp, double[][] ordre, boolean match) {
        this.dep = dep;
        this.comp = comp;
        this.ordre = ordre;
        this.match = match;
        etat = new int[ordre.length];
        echecs = new int[ordre.length];
        palets = new double[ordre.length][];
    }

    /** @param yDepart 50 = droite (ordre du dessin), 150 = gauche (miroir) */
    public void jouer(double yDepart) {
        long fin = System.currentTimeMillis() + Config.DUREE_MATCH_MS;
        boolean miroir = yDepart > 100;
        for (int n = 0; n < palets.length; n++) {
            palets[n] = new double[] {ordre[n][0], miroir ? 200 - ordre[n][1] : ordre[n][1]};
        }
        dep.definirPose(Config.X_DEPART, yDepart, Config.CAP_CAGE_ADVERSE);
        comp.apprendreCouleurDepart(yDepart);
        Journal.nouveauMatch((match ? "match" : "qualif") + " y=" + (int) yDepart);

        int tenu = -1;              // numero du palet dans la pince, -1 = aucun
        boolean premiereAction = true;

        while (true) {
            ArretUrgence.verifier();

            // 1. ARRET : temps fini (un palet tenu est garde)
            if (System.currentTimeMillis() >= fin) break;

            // 2. JE TIENS un palet -> le marquer
            if (tenu >= 0) {
                marquer(tenu);
                tenu = -1;
                continue;
            }

            // 3. JE CHERCHE : le suivant du dessin, ou le plus proche apres un probleme
            int n = prochain(-1);
            if (n < 0) break;                          // plus rien a prendre
            afficher((probleme ? "Plus proche: " : "Dessin: ") + (n + 1));
            comp.definirObstacles(restants(n));
            boolean pris = (premiereAction && n == 0)
                    ? comp.prendrePaletDepart(palets[n][0], palets[n][1])
                    : comp.allerChercher(palets[n][0], palets[n][1]);
            premiereAction = false;

            if (pris) {
                tenu = n;
            } else {
                echecs[n]++;
                noter("palet " + (n + 1), "pas vu (" + echecs[n] + ")");
                if (match) {
                    etat[n] = ABSENT;                  // pris par l'adversaire : au suivant
                } else {
                    if (echecs[n] >= ECHECS_MAX) etat[n] = ABSENT;
                    signaler("palet " + (n + 1) + " pas vu");
                }
            }
        }
        finir();
    }

    /** MARQUER le palet n, en preparant deja le trajet vers le suivant. */
    private void marquer(int n) {
        afficher("Marquer: " + (n + 1));
        comp.definirObstacles(restants(n));
        int suivant = prochain(n);
        double ySuivant = (suivant >= 0) ? palets[suivant][1] : Double.NaN;
        if (comp.marquer(ySuivant)) {
            etat[n] = MARQUE;
            marques++;
            noter("palet " + (n + 1), "marque");
            if (!comp.dernierDepotSurMur()) signaler("depot sans mur");
        } else {
            etat[n] = PERDU;
            noter("palet " + (n + 1), "perdu");
            signaler("palet perdu");
        }
    }

    /**
     * Le prochain palet a prendre (sauf le numero sauf) : le suivant du dessin,
     * ou, apres un probleme, le plus proche du robot. -1 s'il n'y en a plus.
     */
    private int prochain(int sauf) {
        Pose p = dep.getPose();
        int meilleur = -1;
        double dMin = Double.MAX_VALUE;
        for (int n = 0; n < palets.length; n++) {
            if (etat[n] != A_PRENDRE || n == sauf) continue;
            if (!probleme) return n;                   // ordre du dessin
            double d = Math.hypot(palets[n][0] - p.getX(), palets[n][1] - p.getY());
            if (d < dMin) { dMin = d; meilleur = n; }
        }
        return meilleur;
    }

    /** Premier probleme : on passe au plus proche, jusqu'a la fin. */
    private void signaler(String pourquoi) {
        if (probleme) return;
        probleme = true;
        raison = pourquoi;
        noter("PROBLEME", pourquoi + " -> plus proche");
    }

    /** Les palets encore sur le terrain (a prendre), sauf le numero sauf. */
    private double[][] restants(int sauf) {
        int k = 0;
        for (int n = 0; n < palets.length; n++) if (etat[n] == A_PRENDRE && n != sauf) k++;
        double[][] r = new double[k][];
        k = 0;
        for (int n = 0; n < palets.length; n++) if (etat[n] == A_PRENDRE && n != sauf) r[k++] = palets[n];
        return r;
    }

    // =====================================================================
    // Ecran et journal
    // =====================================================================

    private void noter(String etape, String resultat) {
        Pose p = dep.getPose();
        Journal.ecrire(etape, resultat, p.getX(), p.getY(), p.getHeading());
    }

    private String resume() {
        StringBuilder sb = new StringBuilder();
        for (int e : etat) sb.append(SYMBOLES[e]);
        return sb.toString();
    }

    private void afficher(String texte) {
        LCD.clear();
        LCD.drawString(texte, 0, 0);
        LCD.drawString("Marques : " + marques, 0, 1);
        LCD.drawString(resume(), 0, 3);
        if (raison != null) LCD.drawString("! " + raison, 0, 5);
    }

    private void finir() {
        LCD.clear();
        LCD.drawString(match ? "Fin match" : "Fin qualif", 0, 0);
        LCD.drawString("Marques : " + marques, 0, 1);
        LCD.drawString(resume(), 0, 3);
        LCD.drawString(raison == null ? "Dessin sans probleme" : "! " + raison, 0, 5);
        LCD.drawString("Couleurs ignorees " + comp.incoherences(), 0, 7);
        noter("FIN", marques + " marques");
    }

    /**
     * false : la qualif demarre DES QUE le programme est lance depuis
     * l'ordinateur (regle des qualifs). true : il affiche PRET et attend le
     * bouton central.
     */
    static final boolean ATTENDRE_BOUTON = false;

    /**
     * LANCEMENT DIRECT (programmes QualifCapteursDroite / Gauche) : tout
     * preparer (moteurs, capteurs, premieres lectures) -> demarrer.
     */
    public static void lancer(String nom, double yDepart) {
        lancer(nom, yDepart, ORDRE_DROITE, false);
    }

    /** MATCH (programmes MatchDroite / MatchGauche) : meme boucle, ordre du match. */
    public static void lancerMatch(String nom, double yDepart) {
        lancer(nom, yDepart, ORDRE_MATCH, true);
    }

    private static void lancer(String nom, double yDepart, double[][] ordre, boolean match) {
        Deplacement dep = new Deplacement();
        Pince pince = new Pince();
        Capteurs capteurs = new Capteurs();
        Attrapeur attrapeur = new Attrapeur(dep, pince, capteurs);
        for (int i = 0; i < 5; i++) {           // premieres lectures : capteurs "reveilles"
            capteurs.distanceCm();
            capteurs.couleurSol();
            capteurs.estTouche();
        }
        LCD.clear();
        LCD.drawString(nom, 0, 0);
        if (ATTENDRE_BOUTON) {
            LCD.drawString("PRET  Centre = GO", 0, 2);
            while (!Button.ENTER.isDown()) Delay.msDelay(5);
        }
        try {
            jouerAvecArret(dep, pince, capteurs, attrapeur, yDepart, ordre, match);
        } finally {
            capteurs.fermer();
        }
    }

    /** Lance la qualification avec l'arret d'urgence (bouton central). */
    public static void jouerAvecArret(Deplacement dep, Pince pince, Capteurs capteurs,
                                      Attrapeur attrapeur, double yDepart) {
        jouerAvecArret(dep, pince, capteurs, attrapeur, yDepart, ORDRE_DROITE, false);
    }

    public static void jouerAvecArret(Deplacement dep, Pince pince, Capteurs capteurs,
                                      Attrapeur attrapeur, double yDepart,
                                      double[][] ordre, boolean match) {
        ArretUrgence.armer(dep);
        try {
            Competences comp = new Competences(dep, pince, capteurs, attrapeur);
            comp.modeMatch = match;
            new QualifCapteurs(dep, comp, ordre, match).jouer(yDepart);
        } catch (ArretUrgence.Arret a) {
            LCD.clear();
            LCD.drawString("Arret demande", 0, 0);
        } finally {
            ArretUrgence.desarmer();
            dep.arreter();
        }
    }
}