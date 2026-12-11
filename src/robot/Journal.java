package robot;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Journal d'un match : une ligne par etape dans journal.csv, sur la brique.
 * Colonnes : temps (s) ; etape ; resultat ; x ; y ; cap.
 */
public class Journal {

    private static long debut = System.currentTimeMillis();

    /** Debut d'un match : remet le chrono a zero et ecrit une ligne de separation. */
    public static void nouveauMatch(String nom) {
        debut = System.currentTimeMillis();
        ecrire("---", nom, 0, 0, 0);
    }

    /** Ajoute une ligne au journal (si Config.JOURNAL est vrai). */
    public static void ecrire(String etape, String resultat, double x, double y, double cap) {
        if (!Config.JOURNAL) return;
        PrintWriter out = null;
        try {
            out = new PrintWriter(new FileWriter("journal.csv", true));
            out.println(((System.currentTimeMillis() - debut) / 100) / 10.0 + ";" + etape + ";"
                    + resultat + ";" + Math.round(x) + ";" + Math.round(y) + ";" + Math.round(cap));
        } catch (IOException e) {
            // Fichier impossible a ecrire : le match continue sans journal.
        } finally {
            if (out != null) out.close();
        }
    }
}
