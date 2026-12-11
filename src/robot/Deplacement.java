package robot;

import lejos.hardware.motor.EV3LargeRegulatedMotor;
import lejos.robotics.chassis.Chassis;
import lejos.robotics.chassis.Wheel;
import lejos.robotics.chassis.WheeledChassis;
import lejos.robotics.localization.OdometryPoseProvider;
import lejos.robotics.navigation.MovePilot;
import lejos.robotics.navigation.Pose;

/**
 * Deplacements et position du robot, avec les classes de leJOS :
 * WheeledChassis (les deux roues), MovePilot (avancer, tourner)
 * et OdometryPoseProvider (position et cap).
 *
 * Cap 0 = face a la cage adverse. Angles positifs = vers la gauche.
 */
public class Deplacement {

    private final MovePilot pilote;
    private final OdometryPoseProvider odometrie;

    public Deplacement() {
        EV3LargeRegulatedMotor gauche = new EV3LargeRegulatedMotor(Config.PORT_ROUE_GAUCHE);
        EV3LargeRegulatedMotor droite = new EV3LargeRegulatedMotor(Config.PORT_ROUE_DROITE);

        // Chaque roue est a DEMI_ECART_ROUES du centre du robot
        Wheel roueG = WheeledChassis.modelWheel(gauche, Config.DIAMETRE_ROUE)
                .offset(-Config.DEMI_ECART_ROUES)
                .invert(Config.INVERSER_MOTEURS);
        Wheel roueD = WheeledChassis.modelWheel(droite, Config.DIAMETRE_ROUE)
                .offset(Config.DEMI_ECART_ROUES)
                .invert(Config.INVERSER_MOTEURS);
        Chassis chassis = new WheeledChassis(new Wheel[]{roueG, roueD}, WheeledChassis.TYPE_DIFFERENTIAL);

        pilote = new MovePilot(chassis);
        odometrie = new OdometryPoseProvider(pilote);
        vitessesNormales();
    }

    // ---------- Avancer, reculer, tourner ----------

    /** Avance de cm centimetres et attend la fin du mouvement. */
    public void avancer(double cm) { pilote.travel(cm); }

    /** Avance de cm centimetres ; si immediat, rend la main tout de suite. */
    public void avancer(double cm, boolean immediat) { pilote.travel(cm, immediat); }

    public void reculer(double cm) { pilote.travel(-cm); }

    /** Tourne sur place de angle degres (positif = gauche). */
    public void tourner(double angle) { pilote.rotate(angle); }

    /** Tourne sur place ; si immediat, rend la main tout de suite. */
    public void tourner(double angle, boolean immediat) { pilote.rotate(angle, immediat); }

    /** Se tourne vers un cap absolu, par le plus court chemin. */
    public void orienterVers(double capAbsolu) {
        tourner(normaliser(capAbsolu - getCap()));
    }

    // ---------- Controle ----------

    public void arreter() { pilote.stop(); }

    public boolean enMouvement() { return pilote.isMoving(); }

    public void vitessesNormales() {
        pilote.setLinearSpeed(Config.VITESSE_LINEAIRE);
        pilote.setAngularSpeed(Config.VITESSE_ANGULAIRE);
    }

    /** Vitesse de rotation en deg/s (scan). */
    public void vitesseRotation(double degParSeconde) { pilote.setAngularSpeed(degParSeconde); }

    // ---------- Position ----------

    public Pose getPose() { return odometrie.getPose(); }

    public double getCap() { return getPose().getHeading(); }

    /** Fixe la position du robot sur le terrain (cm) et son cap (deg). */
    public void definirPose(double x, double y, double cap) {
        odometrie.setPose(new Pose((float) x, (float) y, (float) cap));
    }

    /** Angle deja parcouru par la rotation en cours (encodeurs des roues), pour le scan. */
    public double angleTourne() { return pilote.getMovement().getAngleTurned(); }

    /** Ramene un angle dans ]-180 ; 180]. */
    public static double normaliser(double angle) {
        angle %= 360;
        if (angle > 180) angle -= 360;
        if (angle <= -180) angle += 360;
        return angle;
    }
}
