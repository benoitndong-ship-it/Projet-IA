package robot;

/**
 * MATCH, depart sur le R de droite. Meme boucle que la qualif, avec l'ordre du
 * match (QualifCapteurs.ORDRE_MATCH) et les securites sur ce qui bouge :
 *  - en roulant : obstacle a moins de OBSTACLE_CM devant -> stop, attente,
 *    puis on repart ou on abandonne ce trajet ;
 *  - devant la cage : "mur" vu trop tot -> c'est un robot -> attente ;
 *  - pendant la saisie : quelque chose apparait devant le palet -> on arrete ;
 *  - palet pas vu (deja pris par l'adversaire) -> raye, on passe au suivant.
 * Lancer cette classe depuis l'ordinateur : elle demarre tout de suite.
 * Bouton central = arret d'urgence.
 */
public class MatchDroite {
    public static void main(String[] args) {
        QualifCapteurs.lancerMatch("Match droite", 150);   // carte en miroir sur ce robot
    }
}