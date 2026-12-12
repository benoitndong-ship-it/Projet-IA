package robot;

/**
 * Match, depart sur le R de gauche (vu de derriere le robot, face a la cage adverse).
 * Meme boucle que la qualif, avec l'ordre QualifCapteurs.ORDRE_MATCH.
 * A lancer depuis l'ordinateur : demarre tout de suite. Bouton central = arret d'urgence.
 */
public class MatchGauche {
    public static void main(String[] args) {
        QualifCapteurs.lancerMatch("Match gauche", 50);   // Y = 50 : carte en miroir sur ce robot (verifie sur le terrain)
    }
}