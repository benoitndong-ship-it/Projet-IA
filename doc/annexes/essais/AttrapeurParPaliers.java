package robot;

import java.util.ArrayList;
import java.util.Arrays;

import lejos.hardware.lcd.LCD;
import lejos.utility.Delay;

/**
 * Detection d'un palet par balayage ultrasons, puis approche et saisie.
 *
 * Principe : on ne fonce jamais d'un seul trait vers le palet. Le cone
 * d'emission du capteur fait ~30 degres, donc la direction trouvee n'est
 * connue qu'a +/- 15 degres. A 60 cm, cela represente 16 cm d'ecart lateral,
 * soit bien plus que la largeur d'un palet. On avance donc par paliers en
 * revisant a chaque fois : plus on est pres, plus la visee est precise.
 *
 * Utilise Deplacement (avancer / tourner), Pince (ouvrir / fermer) et Capteurs.
 *
 * Cette classe n'ouvre AUCUN capteur elle-meme : elle recoit l'objet Capteurs
 * deja construit par Main. Un port ne peut etre ouvert qu'une fois, donc deux
 * objets qui ouvriraient S1 chacun de leur cote se marcheraient dessus.
 */
public class AttrapeurParPaliers {

    // ---- Reglages a ajuster apres essais ----
    /** Pas angulaire du balayage, en degres. Plus fin = creux mieux dessine. */
    static final double PAS = 5.0;
    /** Au dela, le capteur devient trop imprecis pour etre exploite. */
    static final double DIST_MAX_CM = 32.0;
    /** Ecart minimal avec les voisins pour parler d'un creux, en cm. */
    static final double SEUIL_CREUX_CM = 10.0;
    /** Distance entre le capteur et le fond de la pince, en cm. */
    static final double OFFSET_CAPTEUR_CM = 5.0;
    /** On s'arrete a cette distance pour reviser avant l'approche finale. */
    static final double DIST_PALIER_CM = 20.0;
    /** Amplitude du balayage local de revisee, en degres (de part et d'autre). */
    static final double AMPLITUDE_REVISEE = 30.0;
    /** Nombre maximal de paliers avant d'abandonner. */
    static final int PALIERS_MAX = 4;
    // -----------------------------------------

    /** Un palet candidat : une direction et une distance. */
    public static class Candidat {
        public final double angle;      // degres, relatif au cap actuel du robot
        public final double distance;   // cm, mesuree depuis le capteur

        Candidat(double angle, double distance) {
            this.angle = angle;
            this.distance = distance;
        }
    }

    private final Deplacement dep;
    private final Pince pince;
    private final Capteurs capteurs;

    public AttrapeurParPaliers(Deplacement dep, Pince pince, Capteurs capteurs) {
        this.dep = dep;
        this.pince = pince;
        this.capteurs = capteurs;

        // Premiere lecture systematiquement fausse : le capteur n'est pas stabilise
        this.capteurs.distanceCm();
        Delay.msDelay(200);
    }

    // =====================================================================
    // Mesure
    // =====================================================================

    /**
     * Une mesure fiable : on laisse le capteur rafraichir, puis on prend la
     * mediane de trois lectures pour eliminer les valeurs aberrantes.
     */
    public double mesurer() {
        Delay.msDelay(80);
        float[] trois = new float[3];
        for (int k = 0; k < 3; k++) {
            trois[k] = capteurs.distanceCm();   // deja converti en cm
            Delay.msDelay(30);
        }
        Arrays.sort(trois);   // l'infini se classe en dernier, sans gener la mediane
        return trois[1];
    }

    // =====================================================================
    // Balayage et detection
    // =====================================================================

    /**
     * Balaye une plage angulaire et renvoie les candidats trouves.
     * Le robot revient a son orientation de depart a la fin.
     *
     * @param debut angle de depart, relatif au cap actuel (ex. -30)
     * @param fin   angle de fin, relatif au cap actuel (ex. +30)
     */
    public ArrayList<Candidat> balayer(double debut, double fin) {
        int n = (int) Math.round((fin - debut) / PAS) + 1;
        double[] angles = new double[n];
        double[] dist = new double[n];

        dep.tourner(debut);                 // on se place au debut de la plage
        for (int i = 0; i < n; i++) {
            angles[i] = debut + i * PAS;
            dist[i] = mesurer();
            if (i < n - 1) dep.tourner(PAS);
        }
        dep.tourner(-fin);                  // retour a l'orientation initiale

        return detecter(angles, dist);
    }

    /** Balayage complet sur 360 degres. */
    public ArrayList<Candidat> balayerTout() {
        return balayer(0, 360 - PAS);
    }

    /**
     * Cherche les creux nets dans le profil : une valeur nettement inferieure
     * a ses voisines, avec remontee franche des deux cotes. Un mur donne une
     * distance qui varie progressivement et ne produit pas ce motif.
     *
     * L'angle retenu est le CENTRE du creux, pas celui du minimum : avec un
     * cone aussi large, l'angle du minimum est biaise.
     */
    private ArrayList<Candidat> detecter(double[] angles, double[] dist) {
        ArrayList<Candidat> trouves = new ArrayList<Candidat>();
        int n = dist.length;

        int i = 1;
        while (i < n - 1) {
            if (dist[i] >= DIST_MAX_CM || dist[i - 1] - dist[i] < SEUIL_CREUX_CM) {
                i++;
                continue;
            }

            // Debut d'un creux : on avance tant qu'on reste en bas
            int debut = i;
            double fond = dist[i];
            int j = i;
            while (j + 1 < n && dist[j + 1] - fond < SEUIL_CREUX_CM) {
                j++;
                if (dist[j] < fond) fond = dist[j];
            }

            // Le creux doit se refermer : remontee franche a droite aussi
            if (j + 1 < n && dist[j + 1] - fond >= SEUIL_CREUX_CM) {
                double centre = (angles[debut] + angles[j]) / 2.0;
                trouves.add(new Candidat(centre, fond));
            }
            i = j + 1;
        }
        return trouves;
    }

    /** Le candidat le plus proche, ou null si la liste est vide. */
    public Candidat plusProche(ArrayList<Candidat> candidats) {
        Candidat meilleur = null;
        for (Candidat c : candidats) {
            if (meilleur == null || c.distance < meilleur.distance) meilleur = c;
        }
        return meilleur;
    }

    // =====================================================================
    // Approche et saisie
    // =====================================================================

    /**
     * Tourne vers un angle en prenant toujours le plus court chemin.
     * Un palet a 350 degres est a 10 degres sur la gauche : inutile de faire
     * presque un tour complet et d'accumuler de la derive d'odometrie.
     */
    private void viser(double angle) {
        double delta = angle % 360.0;
        if (delta > 180.0) delta -= 360.0;
        if (delta < -180.0) delta += 360.0;
        dep.tourner(delta);
    }

    /**
     * Va chercher un palet et le saisit.
     * La pince est ouverte AVANT l'approche : pince fermee, le robot pousserait
     * le palet devant lui, ce que le reglement interdit pour marquer.
     *
     * @return true si la pince s'est refermee sur quelque chose
     */
    public boolean attraper(Candidat cible) {
        pince.ouvrir();
        Candidat c = cible;

        for (int palier = 0; palier < PALIERS_MAX; palier++) {
            viser(c.angle);

            double utile = c.distance - OFFSET_CAPTEUR_CM;

            // Assez pres : approche finale et saisie
            if (utile <= DIST_PALIER_CM) {
                dep.avancer(utile);
                pince.fermer();

                // Le capteur tactile confirme que la pince tient vraiment
                // quelque chose : sans lui, on repartirait les pinces vides
                // en croyant avoir reussi.
                boolean tient = capteurs.estTouche();
                LCD.clear();
                LCD.drawString(tient ? "Palet saisi" : "Pince vide", 0, 0);
                return tient;
            }

            // Sinon on avance jusqu'au palier suivant, puis on revise
            dep.avancer(utile - DIST_PALIER_CM);

            ArrayList<Candidat> revus = balayer(-AMPLITUDE_REVISEE, AMPLITUDE_REVISEE);
            Candidat suivant = plusProche(revus);
            if (suivant == null) {
                // Perdu de vue : il est peut-etre juste devant, trop pres
                LCD.clear();
                LCD.drawString("Cible perdue", 0, 0);
                return false;
            }
            c = suivant;
        }
        return false;
    }

    /** Enchaine : balayage complet, choix du plus proche, approche et saisie. */
    public boolean chercherEtAttraper() {
        ArrayList<Candidat> candidats = balayerTout();
        Candidat cible = plusProche(candidats);
        if (cible == null) {
            LCD.clear();
            LCD.drawString("Aucun palet vu", 0, 0);
            return false;
        }
        LCD.clear();
        LCD.drawString("Cible " + (int) cible.angle + "deg", 0, 0);
        LCD.drawString((int) cible.distance + " cm", 0, 1);
        return attraper(cible);
    }
}