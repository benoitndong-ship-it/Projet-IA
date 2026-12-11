package org.lejos.ev3.pcsample.charts;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

import lejos.remote.ev3.RMISampleProvider;
import lejos.remote.ev3.RMIRegulatedMotor;
import lejos.remote.ev3.RemoteEV3;
import lejos.utility.Delay;

/** Balaye 360 degres avec le capteur ultrason et regroupe les mesures en detections. */
public class Scanner {
    private static final int SCAN_ANGLE = 360;
    private static final int MOTOR_SPEED = 100;
    private static final int SAMPLE_DELAY_MS = 100;
    private static final float MAX_DISTANCE_METERS = 1.0f;
    private static final float MIN_DISTANCE_METERS = 0.03f;
    private static final int MAX_ANGLE_GAP = 25;

    public static class Detection {
        public final int angle;
        public final float distanceMeters;

        public Detection(int angle, float distanceMeters) {
            this.angle = angle;
            this.distanceMeters = distanceMeters;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "Angle : %d degres, distance : %.2f m",
                    angle, distanceMeters);
        }
    }

    private static class Measurement {
        final int angle;
        final float distance;

        Measurement(int angle, float distance) {
            this.angle = angle;
            this.distance = distance;
        }
    }

    public static List<Detection> scan(RemoteEV3 ev3, String sensorPort,
            String motorPort) throws Exception {
        RMISampleProvider sensor = null;
        RMIRegulatedMotor motor = null;
        List<Measurement> measurements = new ArrayList<Measurement>();

        try {
            sensor = ev3.createSampleProvider(sensorPort,
                    "lejos.hardware.sensor.EV3UltrasonicSensor", "Distance");
            motor = ev3.createRegulatedMotor(motorPort, 'L');
            motor.setSpeed(MOTOR_SPEED);
            motor.resetTachoCount();

            System.out.println("Balayage en cours...");
            motor.rotate(SCAN_ANGLE, true);

            // Le true dans rotate lance le mouvement sans attendre.
            while (motor.getTachoCount() < SCAN_ANGLE) {
                float[] sample = sensor.fetchSample();
                int angle = motor.getTachoCount();
                float distance = sample[0];

                if (!Float.isNaN(distance) && !Float.isInfinite(distance)
                        && distance >= MIN_DISTANCE_METERS
                        && distance <= MAX_DISTANCE_METERS) {
                    measurements.add(new Measurement(angle, distance));
                    // nous donne la liste des elements scanner à 1m apres une rotation complete.
                    System.out.println("Angle : " + angle + " degres, distance : "
                            + String.format(Locale.US, "%.2f", distance) + " m");
                }
                Delay.msDelay(SAMPLE_DELAY_MS);
            }
        } finally {
            if (motor != null) {
                motor.stop(false);
                motor.close();
            }
            if (sensor != null) {
                sensor.close();
            }
        }
        return groupMeasurements(measurements);
    }

    private static List<Detection> groupMeasurements(List<Measurement> measurements) {
        List<Detection> detections = new ArrayList<Detection>();
        if (measurements.isEmpty()) return detections;

        int firstAngle = measurements.get(0).angle;
        int lastAngle = firstAngle;
        float distanceSum = 0;
        int count = 0;

        for (int i = 0; i < measurements.size(); i++) {
            Measurement m = measurements.get(i);
            if (count > 0 && m.angle - lastAngle > MAX_ANGLE_GAP) {
                detections.add(new Detection((firstAngle + lastAngle) / 2,
                        distanceSum / count));
                distanceSum = 0;
                count = 0;
            }
            if (count == 0) firstAngle = m.angle;
            lastAngle = m.angle;
            distanceSum += m.distance;
            count++;
        }
        if (count > 0) {
            detections.add(new Detection((firstAngle + lastAngle) / 2,
                    distanceSum / count));
        }
        return detections;
    }

    public static void main(String[] args) throws Exception {
        Properties p = new Properties();
        FileReader reader = new FileReader("chart.properties");
        try {
            p.load(reader);
        } finally {
            reader.close();
        }

        String host = p.getProperty("host");
        String sensorPort = p.getProperty("sensorPort");
        String motorPort = p.getProperty("motor");
        if (host == null || sensorPort == null || motorPort == null) {
            throw new IllegalArgumentException(
                    "chart.properties doit contenir host, sensorPort et motor");
        }

        RemoteEV3 ev3 = new RemoteEV3(host);
        List<Detection> detections = scan(ev3, sensorPort, motorPort);
        System.out.println("\nObjets detectes (obstacles probables) :");
        if (detections.isEmpty()) {
            System.out.println("Aucun obstacle detecte a moins de 1 m.");
        } else {
            for (int i = 0; i < detections.size(); i++) {
                System.out.println((i + 1) + ". " + detections.get(i));
            }
        }
    }
}