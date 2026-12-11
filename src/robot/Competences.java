package robot;

import lejos.hardware.lcd.LCD;
import lejos.robotics.navigation.Pose;
import lejos.utility.Delay;

/**
 * Les grosses competences du robot, chacune assemblee a partir de
 * sous-competences (Deplacement, Pince, Attrapeur).
 *
 * Une competence lancee va jusqu'au bout, sauf pour la raison d'arret
 * indiquee dans son commentaire.
 *
 * SOUS-COMPETENCES (briques)
 *   rouler(d)     : avancer de d cm -> a chaque ligne croisee, corriger X ou Y
 *   allerA(x, y)  : se tourner vers le point -> rouler
 *   lacher()      : ouvrir la pince -> reculer -> fermer la pince
 *   (Attrapeur) scanner devant + saisir
 *
 * COMPETENCES
 *   prendrePaletDepart() : lire la distance droit devant (sans balayage) -> ouvrir -> avancer -> fermer
 *   allerChercher(x, y)  : loin ? s'approcher d'un coup -> chercher en tournant (scan du Scan 360)
 *                          -> sinon petit pas + nouveau scan (2 fois au plus) -> saisie
 *   marquer(yProchain)   : rien devant ? tout droit vers la cage
 *                          (sinon couloir) -> recaler le cap sur le mur adverse -> rouler jusqu'au mur (vue)
 *                          -> lacher -> reculer un peu
 *
 * ZONES : un palet est cherche dans un carre de +/- ZONE_LARGE autour de son
 * croisement ; un objet vu hors de cette zone est ignore.
 * COULEURS : la position de chaque couleur est apprise pendant le match ; une
 * couleur lue a un endroit impossible est ignoree (pas de recalage absurde).
 *
 * PRINCIPE : la VUE (ultrasons) decide. Les autres sens (couleur, odometrie,
 * bouton) ne servent qu'a verifier ou a recaler, jamais obligatoires.
 * L'odometrie reste un filet de securite (ne jamais depasser X_DEPOT_MAX).
 *
 * Reperes du terrain : voir Config, section "Terrain".
 */
public class Competences {

    // ---- Carte du terrain (cm) ----
    /** Couloirs sans palet, entre les rangees (Y). */
    static final double[] COULOIRS = {25, 75, 125, 175};   // 25 et 175 : le long des murs
    /** Lignes en travers : vert et bleu (on ne sait pas lequel est ou). */
    static final double[] LIGNES_X_COULEUR = {90, 210};
    /** Lignes en long : jaune et rouge. */
    static final double[] LIGNES_Y_COULEUR = {50, 150};
    static final double LIGNE_X_NOIRE = 150, LIGNE_Y_NOIRE = 100;
    static final double[] LIGNES_X_BLANCHES = {30, 270};

    /** Pour scanner un palet, on s'arrete a cette distance (en X) a cote de lui. */
    static final double RECUL_SCAN_X = 75;   // avant : 60
    /** On ne recale que si la ligne attendue est a moins de ca (cm). */
    static final double ECART_MAX_RECALAGE = 12;
    /** Lectures identiques de suite pour valider une couleur. */
    static final int LECTURES_CONFIRMATION = 3;
    /** La ligne blanche ne compte que dans cette zone, cote adverse (X > ...). */
    static final double X_ZONE_ADVERSE = 200;
    /**
     * Le mur adverse ne peut etre a moins de MUR_DEPOT_CM que si le robot est deja
     * presque dans l'en-but : avant ce X (odometrie), une lecture courte aux
     * ultrasons est ignoree (ce n'est pas le mur).
     */
    static final double X_MUR_PLAUSIBLE = 255;
    /** Lectures courtes de suite aux ultrasons pour croire au mur. */
    static final int LECTURES_MUR = 3;
    /** Pour rejoindre un couloir en diagonale : on avance de ca en X pendant le decalage (cm). */
    static final double DIAGONALE_X = 25;   // 25 cm en avant pour 25 cm de cote = 45 degres
    /** Le dernier depot a-t-il ete decide par la vue (mur) et non par le filet ? */
    private boolean dernierDepotSurMur = true;

    /** false si le dernier depot s'est fait au filet de securite (mur jamais vu). */
    public boolean dernierDepotSurMur() { return dernierDepotSurMur; }

    /** Rayon d'un palet (cm) : le capteur voit son bord, on vise son centre. */
    static final double RAYON_PALET = 3;
    /** Rangees de palets le long d'un mur (Y) : le mur est a Y = 0 ou Y = 200. */
    static final double Y_RANGEE_MUR_DROIT = 50, Y_RANGEE_MUR_GAUCHE = 150;

    /** Recul apres avoir lache le palet (cm), avec un demi-tour ensuite. */
    static final double RECUL_APRES_DEPOT = 40;
    /** Recul apres un depot quand on enchaine sur le palet suivant (cm) : juste de quoi tourner. */
    static final double RECUL_COURT = 10;
    /** Recalage du cap sur le mur adverse : balayage de +/- ce nombre de degres. */
    static final double AMPLITUDE_CAP_MUR = 20;
    /** ... correction maximale acceptee (deg) ; au-dela, on l'ignore. */
    static final double CAP_MUR_MAX = 12;
    /** ... seulement si la distance lue est a moins de ca de la distance attendue du mur (cm). */
    static final double ECART_MUR_MAX = 15;
    /** ... seulement si le mur est a portee (X du robot au-dela de ca). */
    static final double X_MIN_CAP_MUR = 120;
    /** Un trajet est libre si aucun palet restant n'est a moins de ca de la ligne droite (cm). */
    static final double MARGE_PASSAGE = 22;
    /** Approche directe : on s'arrete a cette distance du palet (centre du robot) pour le scanner. */
    static final double APPROCHE_DIRECTE = 80;   // avant : 65

    /** Palets encore sur le terrain {x, y}, donnes par le planificateur. null = inconnus (couloirs). */
    private double[][] obstacles = null;

    /** Le planificateur donne les palets encore sur le terrain, pour tester si une ligne droite est libre. */
    public void definirObstacles(double[][] palets) {
        obstacles = palets;
    }

    // ---- Raisons d'arret de rouler() ----
    static final int FIN_DISTANCE = 0, MUR_ADVERSE = 2, CONTACT = 3, PALET_PERDU = 4, OBSTACLE = 5;

    /** Ce qui a provoque le dernier arret de rouler() vers la cage (pour l'ecran). */
    private String indicesArret = "distance";

    private final Deplacement dep;
    private final Pince pince;
    private final Capteurs capteurs;
    private final Attrapeur attrapeur;

    public Competences(Deplacement dep, Pince pince, Capteurs capteurs, Attrapeur attrapeur) {
        this.dep = dep;
        this.pince = pince;
        this.capteurs = capteurs;
        this.attrapeur = attrapeur;
    }

    // =====================================================================
    // Competences
    // =====================================================================

    /**
     * PRENDRE LE PALET DE DEPART (juste devant le robot, a l'aveugle).
     * Ouvrir la pince -> avancer tout droit -> fermer la pince.
     * Avec le bouton : arret au contact, AVANCE_PALET_DEPART + MARGE au plus.
     * Sans le bouton : on avance exactement AVANCE_PALET_DEPART.
     * @return true si le palet est tenu (toujours true sans le bouton)
     */
    public boolean prendrePaletDepart(double px, double py) {
        ArretUrgence.verifier();
        // Pas de balayage : on lit la distance droit devant (vue). Si le palet est
        // vu, on avance de cette distance ; sinon, distance prevue AVANCE_PALET_DEPART.
        double avance = Config.AVANCE_PALET_DEPART;
        double vu = distanceDevant();
        if (vu >= Config.DISTANCE_MIN_PALET && vu <= Config.DISTANCE_MAX_PALET) {
            avance = vu - Config.OFFSET_CAPTEUR_PINCE;
        }
        pince.ouvrir();
        // Premier palet seulement : on avance jusqu'au BOUTON (palet au fond de la
        // pince), au plus MARGE_APPROCHE cm de plus que prevu.
        int raison = rouler(avance + Config.MARGE_APPROCHE, false, true);
        LCD.drawString(raison == CONTACT ? "Bouton touche" : "Bouton pas touche", 0, 2);
        pince.fermer();
        return paletTenu();
    }

    /** Distance droit devant : mediane de 5 lectures (cm). */
    private double distanceDevant() {
        float[] l = new float[5];
        for (int i = 0; i < l.length; i++) {
            l[i] = capteurs.distanceCm();
            Delay.msDelay(30);
        }
        java.util.Arrays.sort(l);
        return l[2];
    }


    /**
     * ALLER CHERCHER LE PALET (x, y). Le robot n'est pas precis : on se fie au
     * SCAN, la carte dit seulement de quel cote regarder.
     * 0. TRES LOIN (plus de APPROCHE_LOIN d'apres la carte) -> s'approcher sans
     *    scanner, en s'arretant a APPROCHE_LOIN (loin : la carte peut se tromper).
     * 1. SCAN LARGE : +/- DEPASSEMENT_SCAN autour de la direction
     *    prevue, pendant le virage vers elle.
     * 2. PAS VU -> petits pas : palet encore loin -> PAS_AVANCE vers lui ; sinon
     *    -> PAS_RECUL en arriere. Puis rescan large. ESSAIS_RECHERCHE fois au plus.
     * 3. TOUJOURS RIEN -> scan 360 -> le palet le plus proche vu, ou qu'il soit.
     * 4. Vu -> saisie directe. Rien -> false (on passe a un autre palet).
     * QUEL OBJET ? Par intervalles : d'abord celui dans la zone du palet ; sinon
     * celui le plus dans la direction prevue (+/- ANGLE_CIBLE_MAX), a une
     * distance de palet ([DISTANCE_MIN ; DISTANCE_MAX], deja verifie au scan).
     */
    public boolean allerChercher(double x, double y) {
        ArretUrgence.verifier();

        // 0. Tres loin (hors de vue) : s'approcher sans scanner, mais en s'arretant
        //    LOIN (APPROCHE_LOIN) : si la carte se trompe, on ne se colle pas au palet.
        if (distanceA(x, y) > APPROCHE_LOIN) avancerUnPasVers(x, y, distanceA(x, y) - APPROCHE_LOIN);

        // 1. Scanner LARGE, d'ici
        Attrapeur.Candidat cible = chercherEnTournant(x, y);

        // 2. Pas vu : par PETITS PAS. Palet encore loin -> un pas vers lui ;
        //    sinon (trop pres pour le capteur) -> un pas en arriere. Puis rescan large.
        noter("scan", cible != null ? "vu" : "rien");
        boolean dejaRecule = false;
        int essais = modeMatch ? ESSAIS_RECHERCHE_MATCH : ESSAIS_RECHERCHE;
        for (int essai = 0; cible == null && essai < essais; essai++) {
            double d = distanceA(x, y);
            if (d > APPROCHE_DIRECTE || dejaRecule) {
                // Vers le palet. Deja recule une fois : on ne recule plus (sinon,
                // si la position est fausse, il recule jusque dans un coin)
                avancerUnPasVers(x, y, Math.min(PAS_AVANCE, Math.max(d - APPROCHE_DIRECTE, 10)));
                noter("pas avant", "");
            } else {
                Pose p = dep.getPose();
                orienter(Math.toDegrees(Math.atan2(y - p.getY(), x - p.getX())));
                dep.reculer(PAS_RECUL);
                dejaRecule = true;
                noter("pas arriere", "");
            }
            cible = chercherEnTournant(x, y);
            noter("scan", cible != null ? "vu" : "rien");
        }
        // 3. Toujours rien : le robot est sans doute perdu -> SCAN 360 -> on prend
        //    le palet le plus proche qu'il voit, ou qu'il soit
        if (cible == null) {
            LCD.clear();
            LCD.drawString("Scan 360", 0, 0);
            cible = plusProche(attrapeur.balayerTout());
            noter("scan 360", cible != null ? "vu" : "rien");
        }
        if (cible == null) {
            LCD.clear();
            LCD.drawString("Palet pas vu", 0, 0);
            return false;
        }
        return attrapeur.viserEtSaisir(cible);        // saisie directe, sans second scan
    }

    /** Le palet le plus proche parmi ceux vus (null s'il n'y en a aucun). */
    private Attrapeur.Candidat plusProche(java.util.ArrayList<Attrapeur.Candidat> vus) {
        Attrapeur.Candidat meilleur = null;
        for (Attrapeur.Candidat c : vus) if (meilleur == null || c.distance < meilleur.distance) meilleur = c;
        return meilleur;
    }

    /**
     * UN PAS VERS LE PALET : tout droit si la voie est libre ; sinon par le
     * couloir (sans traverser de palet), a cote du palet cote en-but adverse.
     */
    private void avancerUnPasVers(double x, double y, double pas) {
        Pose p = dep.getPose();
        double dx = x - p.getX(), dy = y - p.getY();
        double d = Math.sqrt(dx * dx + dy * dy);
        if (voieLibre(p.getX(), p.getY(), x, y)) {
            allerA(p.getX() + dx / d * pas, p.getY() + dy / d * pas);
        } else {
            double couloir = couloirPour(y);
            allerA(p.getX(), couloir);
            allerA(x + RECUL_SCAN_X, couloir);
        }
    }

    /** Distance du centre du robot au point (x, y), en cm. */
    private double distanceA(double x, double y) {
        Pose p = dep.getPose();
        return Math.hypot(x - p.getX(), y - p.getY());
    }

    /** Palet tres loin : on s'en approche sans scanner, jusqu'a cette distance de la carte (cm). */
    static final double APPROCHE_LOIN = 110;
    /** Recherche, palet loin : on avance au plus de ca entre deux scans (cm). */
    static final double PAS_AVANCE = 30;
    /** Recherche, palet trop pres pour le capteur : on recule de ca avant de rescanner (cm). */
    static final double PAS_RECUL = 20;
    /** Recherche : nombre de scans en plus apres le premier, avant d'abandonner ce palet. */
    static final int ESSAIS_RECHERCHE = 2;   // avant : 3. Ensuite : scan 360
    /** En match, un palet pas vu a sans doute ete pris : on cherche moins longtemps. */
    static final int ESSAIS_RECHERCHE_MATCH = 1;
    /**
     * MATCH : true -> seulement les objets DANS la zone du palet (le robot
     * adverse, hors zone, ne doit pas etre pris pour un palet) et recherche
     * plus courte. Mis a true par les programmes de match.
     */
    public boolean modeMatch = false;
    /** Choix de l'objet hors zone : au plus ca d'ecart avec la direction prevue (deg). */
    static final double ANGLE_CIBLE_MAX = 45;

    /** On tourne un peu plus loin que la direction du palet, pour le voir en entier (deg). */
    static final double DEPASSEMENT_SCAN = 90;   // scan de +/- 90 deg autour de la direction prevue

    /**
     * CHERCHER EN TOURNANT : le scan du Scan 360 (memes reglages capteur), mais
     * seulement sur le virage vers le palet. Tourner vers le palet en scannant
     * (grand virage par le cote du terrain, donc par la gauche au depart a
     * droite) -> le robot reste tourne au bout du virage -> on garde l'objet vu
     * dans la ZONE du palet.
     * @return le palet (angle relatif au cap actuel, distance capteur), ou null
     */
    private Attrapeur.Candidat chercherEnTournant(double x, double y) {
        ArretUrgence.verifier();
        Pose p = dep.getPose();
        double capPalet = Math.toDegrees(Math.atan2(y - p.getY(), x - p.getX()));
        double delta = Deplacement.normaliser(capPalet - dep.getCap());
        if (Math.abs(delta) > 90) {                   // grand virage : cote terrain
            double autre = (delta > 0) ? delta - 360 : delta + 360;
            if (versLeTerrain(autre) > versLeTerrain(delta)) delta = autre;
        }
        double sens = (delta >= 0) ? 1 : -1;
        // Palet presque devant : on commence le scan un peu avant lui
        double debut = (Math.abs(delta) < DEPASSEMENT_SCAN) ? delta - sens * DEPASSEMENT_SCAN : 0;
        double fin = delta + sens * DEPASSEMENT_SCAN;
        java.util.ArrayList<Attrapeur.Candidat> vus = attrapeur.balayer(debut, fin,
                Config.SCAN_TOUR_PAS, Config.SCAN_TOUR_VITESSE, false);
        return choisirCible(vus, x, y);
    }

    /**
     * Parmi les objets vus, lequel prendre ? 1. celui dans la zone du palet ;
     * 2. sinon celui le plus dans la direction prevue, a +/- ANGLE_CIBLE_MAX.
     */
    private Attrapeur.Candidat choisirCible(java.util.ArrayList<Attrapeur.Candidat> vus, double x, double y) {
        Attrapeur.Candidat c = dansLaZone(vus, x, y);
        if (c != null || modeMatch) return c;            // en match : la zone seulement
        Pose p = dep.getPose();
        double capPalet = Math.toDegrees(Math.atan2(y - p.getY(), x - p.getX()));
        Attrapeur.Candidat meilleur = null;
        double ecartMin = ANGLE_CIBLE_MAX;
        for (Attrapeur.Candidat v : vus) {
            double ecart = Math.abs(Deplacement.normaliser(p.getHeading() + v.angle - capPalet));
            if (ecart <= ecartMin) { ecartMin = ecart; meilleur = v; }
        }
        return meilleur;
    }

    /**
     * Zone du palet (cm) : les coordonnees sont APPROXIMATIVES (le robot n'est pas
     * precis). Un objet vu a moins de ca du croisement, sur X et sur Y, est pris
     * pour le palet ; plus loin, il est ignore (a 44 cm, il voyait des fantomes).
     */
    static final double ZONE_LARGE = 30;

    /**
     * Parmi les objets vus au scan, celui qui tombe dans la zone du palet (x, y)
     * (carre de +/- ZONE_LARGE), le plus pres du croisement. null si aucun :
     * un mur, un autre palet ou l'autre robot hors zone sont ignores.
     */
    private Attrapeur.Candidat dansLaZone(java.util.ArrayList<Attrapeur.Candidat> vus, double x, double y) {
        Pose p = dep.getPose();
        Attrapeur.Candidat meilleur = null;
        double ecartMin = Double.MAX_VALUE;
        for (Attrapeur.Candidat c : vus) {
            // Position de l'objet sur le terrain : robot + distance dans la direction vue
            double a = Math.toRadians(p.getHeading() + c.angle);
            double d = c.distance + Config.DIST_CENTRE_CAPTEUR_US + RAYON_PALET;
            double xo = p.getX() + d * Math.cos(a);
            double yo = p.getY() + d * Math.sin(a);
            if (Math.abs(xo - x) > ZONE_LARGE || Math.abs(yo - y) > ZONE_LARGE) continue;
            double ecart = Math.hypot(xo - x, yo - y);
            if (ecart < ecartMin) { ecartMin = ecart; meilleur = c; }
        }
        return meilleur;
    }

    /**
     * MARQUER : amener le palet tenu dans l'en-but adverse.
     * Rien devant ? -> se tourner vers la cage adverse et aller TOUT DROIT.
     * Sinon : rejoindre le couloir en diagonale -> se tourner vers la cage -> rouler jusqu'a ce
     * que la VUE (ultrasons) voie le mur adverse a moins de MUR_DEPOT_CM
     * -> lacher -> demi-tour du cote du terrain.
     * Verifications non obligatoires (affichees) : ligne blanche vue, X plausible.
     * Filet de securite : jamais au-dela de X_DEPOT_MAX (odometrie).
     * S'arrete si : avec le bouton, le palet n'est plus tenu (perdu en route).
     * @return true si le palet a ete lache dans l'en-but
     */
    public boolean marquer() {
        return marquer(Double.NaN);
    }

    /** Nombre de trajets vers la cage deja faits (le 1er : pas de balayage du mur). */
    private int depots = 0;

    /**
     * MARQUER en preparant la suite : on depose EN FACE du palet suivant
     * (a son Y), on prend la ligne droite si elle est libre, et apres le depot
     * on recule juste de quoi degager le palet, sans demi-tour (le trajet
     * suivant tournera directement vers le palet suivant).
     * @param yProchain Y du palet suivant, ou NaN si on ne sait pas (couloirs + demi-tour)
     */
    public boolean marquer(double yProchain) {
        ArretUrgence.verifier();
        LCD.clear();
        LCD.drawString("Vers en-but", 0, 0);
        Pose p = dep.getPose();
        double xApproche = Config.X_DEPOT_MAX - 40;          // juste avant l'en-but
        double yDest = Double.isNaN(yProchain) ? Double.NaN
                     : Math.max(Y_RANGEE_MUR_DROIT, Math.min(Y_RANGEE_MUR_GAUCHE, yProchain));

        boolean ok;
        if (voieLibre(p.getX(), p.getY(), Config.X_DEPOT_MAX, p.getY())) {
            ok = true;                                        // rien devant : face a la cage, tout droit
        } else if (!Double.isNaN(yDest) && p.getX() < xApproche && voieLibre(p.getX(), p.getY(), xApproche, yDest)) {
            ok = allerA(xApproche, yDest);                    // ligne droite, en face du suivant
        } else {
            // Couloir en DIAGONALE (on avance en meme temps qu'on se decale)
            double couloir = couloirPour(Double.isNaN(yDest) ? p.getY() : yDest);
            double xCouloir = Math.min(p.getX() + DIAGONALE_X, Config.X_DEPOT_MAX - 20);
            if (!voieLibre(p.getX(), p.getY(), xCouloir, couloir)) couloir = couloirPour(p.getY());
            ok = allerA(Math.max(xCouloir, p.getX()), couloir);
        }
        if (!ok) return abandon();
        orienter(Config.CAP_CAGE_ADVERSE);
        // Petit balayage du mur pour corriger le cap : pas pour le 1er palet (le robot
        // vient de partir, son cap est encore bon)
        if (Config.RECALAGE_CAP_MUR && depots > 0 && dep.getPose().getX() > X_MIN_CAP_MUR) recalerCapSurMur();
        depots++;

        // On roule jusqu'au mur adverse (ultrasons). Filet de securite : on ne
        // depasse jamais X_DEPOT_MAX, meme si le mur n'est pas vu.
        double reste = Config.X_DEPOT_MAX - dep.getPose().getX();
        int raison = (reste > 0) ? rouler(reste, true, false) : FIN_DISTANCE;
        dernierDepotSurMur = (raison == MUR_ADVERSE);
        if (raison == PALET_PERDU) return abandon();

        // Ecran : "mur" + les verifications qui confirment (+blanc, +X), ou "filet"
        LCD.drawString("Arret: " + (raison == MUR_ADVERSE ? indicesArret : "filet X"), 0, 1);

        // Securite : le palet doit etre AU-DELA de la ligne blanche avant de lacher
        if (!ligneBlanchePassee) passerLaLigneBlanche();

        if (Double.isNaN(yProchain)) {
            lacher();
            seRetournerCoteTerrain();                // demi-tour, en tournant vers le terrain
        } else {
            lacherEtReculerUnPeu();                  // le demi-tour se fera en scannant (allerChercher)
        }
        return true;
    }

    // =====================================================================
    // Sous-competences
    // =====================================================================

    /** LACHER : ouvrir la pince -> reculer -> fermer la pince. */
    public void lacher() {
        lacher(RECUL_APRES_DEPOT);
    }

    /** LACHER en reculant de recul cm. */
    public void lacher(double recul) {
        ArretUrgence.verifier();
        pince.ouvrir();
        dep.reculer(recul);
        pince.fermer();
    }

    /**
     * ALLER A (x, y) : se tourner vers le point -> rouler.
     * @return false si le palet tenu a ete perdu en route (avec le bouton)
     */
    public boolean allerA(double x, double y) {
        ArretUrgence.verifier();
        Pose p = dep.getPose();
        double dx = x - p.getX(), dy = y - p.getY();
        double d = Math.sqrt(dx * dx + dy * dy);
        if (d < 2) return true;
        orienter(Math.toDegrees(Math.atan2(dy, dx)));
        return rouler(d, false, false) != PALET_PERDU;
    }

    /** Contournement d'un robot qui ne part pas : recul (cm), ecart (deg), avance de cote (cm). */
    static final double CONTOURNER_RECUL = 15, CONTOURNER_ANGLE = 60, CONTOURNER_AVANCE = 35;
    /** Contournements de suite au plus (apres, on fait comme avant : on continue). */
    static final int CONTOURNEMENTS_MAX = 2;
    private int contournements = 0;

    /**
     * CONTOURNER UN ROBOT QUI NE PART PAS (2e detection, apres l'attente) :
     * reculer -> tourner de CONTOURNER_ANGLE du cote du milieu du terrain (la
     * ou il y a de la place), ou de l'autre cote si le detour passerait sur un
     * palet -> avancer de cote. Le trajet est ensuite
     * recalcule d'ici. Au plus CONTOURNEMENTS_MAX fois de suite.
     * @return true si le contournement a ete fait
     */
    private boolean contourner() {
        if (contournements >= CONTOURNEMENTS_MAX) return false;
        // De quel cote ? D'abord celui du milieu du terrain (plus de place), mais
        // seulement si le detour ne passe pas sur un palet ; sinon l'autre cote ;
        // si aucun n'est libre, pas de contournement (on ne pousse jamais un palet).
        Pose p = dep.getPose();
        double h = Math.toRadians(p.getHeading());
        double xr = p.getX() - CONTOURNER_RECUL * Math.cos(h), yr = p.getY() - CONTOURNER_RECUL * Math.sin(h);
        double milieu = (Math.sin(h + Math.PI / 2) * (100 - p.getY()) >= 0) ? 1 : -1;   // +1 = a gauche
        double cote = 0;
        for (double c : new double[] {milieu, -milieu}) {
            double a = h + Math.toRadians(c * CONTOURNER_ANGLE);
            double xf = xr + CONTOURNER_AVANCE * Math.cos(a), yf = yr + CONTOURNER_AVANCE * Math.sin(a);
            boolean dansTerrain = xf > 15 && xf < 285 && yf > 15 && yf < 185;
            if (dansTerrain && voieLibre(xr, yr, xf, yf)) { cote = c; break; }
        }
        if (cote == 0) { noter("obstacle", "contournement impossible"); return false; }
        contournements++;
        LCD.drawString("Contournement    ", 0, 6);
        noter("obstacle", "contournement");
        dep.reculer(CONTOURNER_RECUL);
        dep.tourner(cote * CONTOURNER_ANGLE);
        rouler(CONTOURNER_AVANCE, false, false);
        contournements--;
        LCD.drawString("                 ", 0, 6);
        return true;
    }

    /** Ligne blanche de l'en-but adverse (X). Apres elle, un obstacle proche est toujours un mur. */
    static final double X_LIGNE_BLANCHE_ADVERSE = 270;

    /**
     * ROBOT ADVERSE DEVANT : arrete -> attendre au plus ATTENTE_OBSTACLE_MS qu'il
     * s'en aille (3 lectures libres de suite).
     * @return true si la voie est libre, false s'il est toujours la
     */
    private boolean attendreQueCaSeLibere() {
        LCD.drawString("Obstacle: attente", 0, 6);
        noter("obstacle", "attente");
        long fin = System.currentTimeMillis() + Config.ATTENTE_OBSTACLE_MS;
        int libre = 0;
        while (System.currentTimeMillis() < fin) {
            ArretUrgence.verifier();
            libre = (capteurs.distanceCm() >= Config.OBSTACLE_CM + 5) ? libre + 1 : 0;
            if (libre >= LECTURES_CONFIRMATION) {
                LCD.drawString("                 ", 0, 6);
                noter("obstacle", "parti");
                return true;
            }
            Delay.msDelay(30);
        }
        noter("obstacle", "toujours la");
        return false;
    }

    /** Distance que le capteur devrait lire devant lui jusqu'au mur du terrain (cm, d'apres la position). */
    private double murAttenduDevant() {
        Pose p = dep.getPose();
        double h = Math.toRadians(p.getHeading());
        double c = Math.cos(h), sn = Math.sin(h), t = Double.MAX_VALUE;
        if (c > 1e-6)  t = Math.min(t, (300 - p.getX()) / c);
        if (c < -1e-6) t = Math.min(t, -p.getX() / c);
        if (sn > 1e-6)  t = Math.min(t, (200 - p.getY()) / sn);
        if (sn < -1e-6) t = Math.min(t, -p.getY() / sn);
        return t - Config.DIST_CENTRE_CAPTEUR_US;
    }

    /** Une ligne dans journal.csv, avec la position du robot. */
    private void noter(String etape, String resultat) {
        Pose p = dep.getPose();
        Journal.ecrire(etape, resultat, p.getX(), p.getY(), p.getHeading());
    }

    /**
     * ROULER : avancer de d cm. A chaque ligne croisee, corrige X ou Y.
     * @param versCage  arret devant le mur adverse (ultrasons), le blanc sert de confirmation
     * @param auContact arret des que le bouton avant est enfonce
     * @return la raison de l'arret (FIN_DISTANCE, MUR_ADVERSE, CONTACT, PALET_PERDU)
     */
    public int rouler(double d, boolean versCage, boolean auContact) {
        // Avec le bouton, un palet tenu au depart doit le rester tout le trajet
        boolean surveillerPalet = false;
        if (Config.UTILISER_BOUTON) {
            surveillerPalet = !auContact && capteurs.estTouche();
        }
        int precedente = Capteurs.GRIS, candidate = Capteurs.GRIS, vues = 0;
        int murVu = 0;
        boolean blancVu = false;
        if (versCage) ligneBlanchePassee = false;
        indicesArret = "distance";

        // Bouton (auContact) : il ne compte que s'il a d'abord ete relache, et apres
        // la moitie du trajet (au depart, la pince fermee peut l'enfoncer).
        double x0 = dep.getPose().getX(), y0 = dep.getPose().getY();
        boolean boutonRelache = false;
        int obstacleVu = 0;
        dep.avancer(d, true);
        while (dep.enMouvement()) {
            ArretUrgence.verifier();
            if (auContact) {
                boolean touche = capteurs.estTouche();
                if (!touche) boutonRelache = true;
                double fait = Math.hypot(dep.getPose().getX() - x0, dep.getPose().getY() - y0);
                if (touche && boutonRelache && fait >= d / 2) { dep.arreter(); return CONTACT; }
            }
            if (surveillerPalet && !capteurs.estTouche()) { dep.arreter(); return PALET_PERDU; }

            double x = dep.getPose().getX();
            double fait = Math.hypot(x - x0, dep.getPose().getY() - y0);

            // ROBOT ADVERSE : quelque chose tout pres devant, AVANT le mur prevu
            // (un palet a moins de 32 cm passe sous le faisceau : ce n'en est pas un)
            // (dans l'en-but adverse, apres la ligne blanche : que des murs, pas de robot)
            if (!versCage && !auContact && x < X_LIGNE_BLANCHE_ADVERSE) {
                double v = capteurs.distanceCm();
                obstacleVu = (v < Config.OBSTACLE_CM && v < murAttenduDevant() - 15) ? obstacleVu + 1 : 0;
                if (obstacleVu >= LECTURES_CONFIRMATION) {
                    dep.arreter();
                    if (attendreQueCaSeLibere()) return rouler(Math.max(d - fait, 0), versCage, auContact);   // parti : on repart
                    contourner();                         // toujours la : on le contourne
                    return OBSTACLE;                      // et on recalcule le chemin d'ici
                }
            }

            // Couleurs : recalage de la position, et le blanc adverse sert de confirmation
            int c = capteurs.couleurSol();
            if (c == Capteurs.NOIR && !Config.RECALAGE_NOIR) c = Capteurs.GRIS;  // ombres
            vues = (c == candidate) ? vues + 1 : 1;
            if (vues >= LECTURES_CONFIRMATION && c != precedente) {
                // Ligne blanche adverse : vue, puis depassee (on repasse sur autre chose)
                if (versCage && x > X_ZONE_ADVERSE) {
                    if (c == Capteurs.BLANC) blancVu = true;
                    else if (precedente == Capteurs.BLANC && c == Capteurs.GRIS) ligneBlanchePassee = true;
                }
                precedente = c;
                if (c != Capteurs.GRIS) recaler(c);
            }
            candidate = c;

            // SENS PRINCIPAL : la vue (ultrasons). Le mur adverse a moins de
            // MUR_DEPOT_CM, lu LECTURES_MUR fois de suite = on est dans l'en-but.
            if (versCage) {
                murVu = (capteurs.distanceCm() < Config.MUR_DEPOT_CM) ? murVu + 1 : 0;
                if (murVu >= LECTURES_MUR) {
                    dep.arreter();
                    // Trop loin du mur pour que ce soit lui : sans doute un robot -> on attend.
                    // Mais ligne blanche deja lue : on est dans l'en-but, c'est forcement un mur.
                    if (!blancVu && dep.getPose().getX() < X_MUR_PLAUSIBLE - 40) {
                        if (attendreQueCaSeLibere()) return rouler(Math.max(d - fait, 0), versCage, auContact);
                        // Toujours la apres l'attente : on le contourne, puis on repart vers la cage
                        if (contourner()) {
                            orienter(Config.CAP_CAGE_ADVERSE);
                            return rouler(Math.max(Config.X_DEPOT_MAX - dep.getPose().getX(), 0), versCage, auContact);
                        }
                    }
                    // Verifications supplementaires, non obligatoires : affichees seulement
                    indicesArret = "mur" + (blancVu ? "+blanc" : "")
                                 + (dep.getPose().getX() > X_MUR_PLAUSIBLE ? "+X" : "");
                    return MUR_ADVERSE;
                }
            }
            Delay.msDelay(10);
        }
        ArretUrgence.verifier();
        return FIN_DISTANCE;
    }

    // =====================================================================
    // Outils
    // =====================================================================

    /**
     * SE TOURNER vers un cap. Petit virage : par le plus court. Grand virage
     * (plus de 90 degres) : par le cote du TERRAIN, c'est-a-dire le sens ou
     * l'avant du robot passe face au milieu du terrain, jamais face au mur proche.
     */
    private void orienter(double cap) {
        double delta = Deplacement.normaliser(cap - dep.getCap());
        if (Math.abs(delta) > 90) {
            double autre = (delta > 0) ? delta - 360 : delta + 360;
            if (versLeTerrain(autre) > versLeTerrain(delta)) delta = autre;
        }
        dep.tourner(delta);
    }

    /** A mi-virage, a quel point l'avant du robot regarde-t-il vers le milieu du terrain (Y = 100) ? */
    private double versLeTerrain(double delta) {
        double milieu = Math.toRadians(dep.getCap() + delta / 2);
        return Math.sin(milieu) * (LIGNE_Y_NOIRE - dep.getPose().getY());
    }

    /** Pendant le dernier trajet vers la cage : la ligne blanche a-t-elle ete vue PUIS depassee ? */
    private boolean ligneBlanchePassee = false;
    /** Pour passer la ligne blanche : limite de securite (cm), le robot s'arrete bien avant (ligne ou mur). */
    static final double PASSER_BLANC_MAX = 150;
    /** Pour passer la ligne blanche : jamais plus pres du mur que ca (cm, ultrasons, 3 lectures). */
    static final double MUR_MIN_CM = 10;

    /**
     * PASSER LA LIGNE BLANCHE (securite avant de lacher) : tant que la ligne
     * blanche n'a pas ete vue PUIS depassee, on CONTINUE d'avancer dans la cage :
     * le capteur de couleur voit le BLANC (3 lectures) -> puis le GRIS (3
     * lectures) -> stop. Le capteur de couleur est derriere le palet : s'il a
     * passe la ligne, le palet aussi.
     * Seule autre raison de s'arreter : le mur a moins de MUR_MIN_CM (3 lectures).
     */
    private void passerLaLigneBlanche() {
        LCD.drawString("Passer le blanc ", 0, 2);
        int blancs = 0, gris = 0, murs = 0;
        boolean blancVu = false, passee = false;
        dep.avancer(PASSER_BLANC_MAX, true);
        while (dep.enMouvement()) {
            ArretUrgence.verifier();
            int c = capteurs.couleurSol();
            if (c == Capteurs.BLANC) {
                gris = 0;
                if (++blancs >= LECTURES_CONFIRMATION) blancVu = true;
            } else {
                blancs = 0;
                if (blancVu && c == Capteurs.GRIS && ++gris >= LECTURES_CONFIRMATION) {
                    passee = true;                      // blanc puis gris : ligne passee
                    break;
                }
            }
            murs = (capteurs.distanceCm() < MUR_MIN_CM) ? murs + 1 : 0;
            if (murs >= LECTURES_CONFIRMATION) break;   // mur vraiment trop pres
            Delay.msDelay(10);
        }
        dep.arreter();
        LCD.drawString(passee ? "Blanc passe     " : "Blanc: arret mur", 0, 2);
    }

    /**
     * LACHER ET RECULER UN PEU : ouvrir la pince -> reculer de RECUL_COURT
     * (juste de quoi faire le demi-tour) -> fermer la pince.
     */
    public void lacherEtReculerUnPeu() {
        ArretUrgence.verifier();
        pince.ouvrir();
        dep.reculer(RECUL_COURT);
        pince.fermer();
    }

    /**
     * RECALER LE CAP SUR LE MUR ADVERSE : face a la cage, petit balayage ->
     * la direction ou le mur est le plus proche est perpendiculaire au mur,
     * donc c'est exactement le cap 0 -> on corrige le cap du robot et on se
     * remet droit, pile perpendiculaire au mur des cages. Securites : correction
     * ignoree au-dela de CAP_MUR_MAX, ou si l'objet le plus proche n'est pas a
     * la distance attendue du mur (c'est alors un palet ou l'autre robot).
     */
    private void recalerCapSurMur() {
        double[] mur = attrapeur.angleMurDevant(AMPLITUDE_CAP_MUR);
        if (mur == null) return;
        double m = mur[0];
        Pose p = dep.getPose();
        // Le plus proche doit bien etre le MUR (et pas un palet devant) : sa distance
        // doit correspondre a la position du robot
        double murAttendu = 300 - p.getX() - Config.DIST_CENTRE_CAPTEUR_US;
        if (Math.abs(mur[1] - murAttendu) > ECART_MUR_MAX || Math.abs(m) > CAP_MUR_MAX) return;
        dep.definirPose(p.getX(), p.getY(), Config.CAP_CAGE_ADVERSE - m);
        dep.tourner(m);                               // droit face au mur
    }

    /**
     * Demi-tour vers notre camp en tournant du cote du TERRAIN, jamais du cote
     * du mur le plus proche : moitie droite du terrain (Y < 100) -> on tourne a
     * gauche ; moitie gauche -> a droite. Avant, le sens dependait d'un degre
     * pres du cap et le robot pouvait tourner vers le mur.
     */
    private void seRetournerCoteTerrain() {
        double delta = Deplacement.normaliser(Config.CAP_CAGE_PERSO - dep.getCap());
        double y = dep.getPose().getY();
        if (y < LIGNE_Y_NOIRE && delta < 0) delta += 360;   // forcer a gauche (positif)
        if (y > LIGNE_Y_NOIRE && delta > 0) delta -= 360;   // forcer a droite (negatif)
        dep.tourner(delta);
    }


    /** Avec le bouton : le palet est-il au fond de la pince ? Sans le bouton : on suppose que oui. */
    private boolean paletTenu() {
        if (Config.UTILISER_BOUTON) {
            return capteurs.estTouche();
        }
        return true;
    }

    private boolean abandon() {
        LCD.clear();
        LCD.drawString("Palet perdu", 0, 0);
        pince.fermer();
        return false;
    }

    // ---- Carte des couleurs, apprise pendant le match ----
    // On ne sait pas a l'avance de quel cote est le vert ou le jaune. On
    // l'apprend la premiere fois qu'on croise la ligne a un endroit sur ; ensuite
    // une couleur lue au mauvais endroit est jugee ABSURDE et ignoree.
    private double xVert = Double.NaN, xBleu = Double.NaN;
    private double yJaune = Double.NaN, yRouge = Double.NaN;
    private int incoherences = 0;

    /**
     * Au depart, lit la couleur sous le capteur : sur un R de cote, on est sur
     * la ligne jaune ou rouge, ce qui donne tout de suite leur position.
     */
    public void apprendreCouleurDepart(double yDepart) {
        if (yDepart == LIGNE_Y_NOIRE) return;                   // au centre : ligne noire, rien a apprendre
        int c = capteurs.couleurSol();
        double autre = 200 - yDepart;
        if (c == Capteurs.JAUNE) { yJaune = yDepart; yRouge = autre; }
        if (c == Capteurs.ROUGE) { yRouge = yDepart; yJaune = autre; }
    }

    /** Nombre de couleurs lues au mauvais endroit et ignorees (pour l'ecran). */
    public int incoherences() {
        return incoherences;
    }

    /**
     * Corrige X ou Y : le capteur de couleur est sur une ligne de couleur c.
     * Securites : la ligne doit etre a moins de ECART_MAX_RECALAGE de la position
     * estimee, ET etre de la bonne couleur a cet endroit (si on l'a deja apprise).
     */
    private void recaler(int c) {
        Pose p = dep.getPose();
        double cap = Math.toRadians(p.getHeading());
        double off = Config.OFFSET_CAPTEUR_COULEUR;
        double xc = p.getX() + off * Math.cos(cap);   // position du capteur
        double yc = p.getY() + off * Math.sin(cap);
        boolean traverseX = Math.abs(Math.cos(cap)) > 0.5;   // on coupe les lignes en travers
        boolean traverseY = Math.abs(Math.sin(cap)) > 0.5;   // on coupe les lignes en long

        double ligneX = Double.NaN, ligneY = Double.NaN;
        if (c == Capteurs.VERT)  ligneX = ligneCouleur(xc, xVert, xBleu, LIGNES_X_COULEUR, true);
        if (c == Capteurs.BLEU)  ligneX = ligneCouleur(xc, xBleu, xVert, LIGNES_X_COULEUR, false);
        if (c == Capteurs.JAUNE) ligneY = ligneCouleur(yc, yJaune, yRouge, LIGNES_Y_COULEUR, true);
        if (c == Capteurs.ROUGE) ligneY = ligneCouleur(yc, yRouge, yJaune, LIGNES_Y_COULEUR, false);
        if (c == Capteurs.BLANC) ligneX = plusProche(xc, LIGNES_X_BLANCHES);
        if (c == Capteurs.NOIR) {
            if (Math.abs(xc - LIGNE_X_NOIRE) < Math.abs(yc - LIGNE_Y_NOIRE)) ligneX = LIGNE_X_NOIRE;
            else ligneY = LIGNE_Y_NOIRE;
        }

        double x = p.getX(), y = p.getY();
        if (!Double.isNaN(ligneX) && traverseX && Math.abs(xc - ligneX) < ECART_MAX_RECALAGE) {
            x = ligneX - off * Math.cos(cap);
        }
        if (!Double.isNaN(ligneY) && traverseY && Math.abs(yc - ligneY) < ECART_MAX_RECALAGE) {
            y = ligneY - off * Math.sin(cap);
        }
        dep.definirPose(x, y, p.getHeading());
    }

    /**
     * Position de la ligne d'une couleur, avec controle de coherence.
     * @param v       position estimee du capteur (X ou Y)
     * @param connue  position deja apprise pour cette couleur (NaN si inconnue)
     * @param autre   position apprise pour l'autre couleur du meme sens
     * @param lignes  les deux positions possibles
     * @param premiere true pour vert/jaune (premiere variable a remplir)
     * @return la position de la ligne, ou NaN si la lecture est absurde
     */
    private double ligneCouleur(double v, double connue, double autre, double[] lignes, boolean premiere) {
        if (!Double.isNaN(connue)) {
            // Couleur deja situee : elle doit etre la ou on l'attend
            if (Math.abs(v - connue) < ECART_MAX_RECALAGE) return connue;
            if (Math.abs(v - autre) < ECART_MAX_RECALAGE) incoherences++;   // absurde : on ignore
            return Double.NaN;
        }
        // Premiere fois : on apprend, seulement si on est clairement pres d'une des deux lignes
        double l = plusProche(v, lignes);
        if (Math.abs(v - l) >= ECART_MAX_RECALAGE) return Double.NaN;
        double l2 = (l == lignes[0]) ? lignes[1] : lignes[0];
        if (lignes == LIGNES_X_COULEUR) {
            if (premiere) { xVert = l; xBleu = l2; } else { xBleu = l; xVert = l2; }
        } else {
            if (premiere) { yJaune = l; yRouge = l2; } else { yRouge = l; yJaune = l2; }
        }
        return l;
    }

    /**
     * Vrai si la ligne droite (x1, y1) -> (x2, y2) passe a plus de MARGE_PASSAGE
     * de tous les palets restants (sauf celui qui est au bout du trajet).
     * Si les palets restants ne sont pas connus : jamais libre (on prend les couloirs).
     */
    private boolean voieLibre(double x1, double y1, double x2, double y2) {
        if (obstacles == null) return false;
        for (double[] o : obstacles) {
            if (Math.hypot(o[0] - x2, o[1] - y2) < 5) continue;          // c'est la destination
            if (distanceAuSegment(o[0], o[1], x1, y1, x2, y2) < MARGE_PASSAGE) return false;
        }
        return true;
    }

    private static double distanceAuSegment(double px, double py,
                                            double ax, double ay, double bx, double by) {
        double vx = bx - ax, vy = by - ay;
        double l2 = vx * vx + vy * vy;
        if (l2 == 0) return Math.hypot(px - ax, py - ay);
        double t = Math.max(0, Math.min(1, ((px - ax) * vx + (py - ay) * vy) / l2));
        return Math.hypot(px - ax - t * vx, py - ay - t * vy);
    }

    /** Le couloir le plus proche de y. */
    static double couloirPour(double y) {
        // Le couloir le plus proche ; a egalite, celui cote MUR (rangees 50 et 150 :
        // on passe entre le mur et les palets, pas au milieu du terrain)
        double meilleur = COULOIRS[0];
        for (double c : COULOIRS) {
            double ecart = Math.abs(y - c), ecartMeilleur = Math.abs(y - meilleur);
            if (ecart < ecartMeilleur
                    || (ecart == ecartMeilleur && Math.abs(c - 100) > Math.abs(meilleur - 100))) {
                meilleur = c;
            }
        }
        return meilleur;
    }

    private static double plusProche(double v, double[] valeurs) {
        double meilleur = valeurs[0];
        for (double w : valeurs) if (Math.abs(w - v) < Math.abs(meilleur - v)) meilleur = w;
        return meilleur;
    }
}