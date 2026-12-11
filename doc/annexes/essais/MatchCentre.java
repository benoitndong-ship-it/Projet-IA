package robot;

/**
 * Programme de match, depart sur le R de centre (vu de derriere le robot,
 * face a la cage adverse). Lancer ce programme a distance au coup d'envoi.
 * Bouton central = arret d'urgence.
 */
public class MatchCentre {
    public static void main(String[] args) {
        Deplacement dep = new Deplacement();
        Pince pince = new Pince();
        Capteurs capteurs = new Capteurs();
        Attrapeur attrapeur = new Attrapeur(dep, pince, capteurs);
        try {
            Match.jouerAvecArret(dep, pince, capteurs, attrapeur, 100);
        } finally {
            capteurs.fermer();   // libere les ports
        }
    }
}
