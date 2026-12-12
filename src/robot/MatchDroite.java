package robot;

/**
 * Match, depart sur le R de droite (vu de derriere le robot, face a la cage adverse).
 * Meme boucle que la qualif, avec l'ordre QualifCapteurs.ORDRE_MATCH.
 * A lancer depuis l'ordinateur : demarre tout de suite. Bouton central = arret d'urgence.
 */
public class MatchDroite {
    public static void main(String[] args) {
        QualifCapteurs.lancerMatch("Match droite", 150);   // Y = 150 : carte en miroir sur ce robot (verifie sur le terrain)
    }
}