import java.util.Locale;

public class NomExport {
    private static final String PAR_DEFAUT = "taches.xlsx";
    private static final String EXTENSION = ".xlsx";

    // Renvoie le nom du fichier d'export à partir de la saisie de l'utilisateur.
    public static String completer(String saisie) {
        String nom = saisie.trim();
        if (nom.isEmpty()) {
            return PAR_DEFAUT;
        }
        if (!nom.toLowerCase(Locale.ROOT).endsWith(EXTENSION)) {
            return nom + EXTENSION;
        }
        return nom;
    }
}
