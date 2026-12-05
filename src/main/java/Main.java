import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        LOG.info("Démarrage de TaskFlow");
        // On lit le clavier avec l'encodage de la console (sous Windows, ce n'est pas
        // UTF-8).
        // Sans cela, les accents tapés (ex. « révision », « Élevée ») arrivent
        // déformés.
        Charset encodage = Charset.defaultCharset();
        if (System.console() != null) {
            encodage = System.console().charset();
        }
        Scanner scanner = new Scanner(System.in, encodage);
        GestionnaireDeTaches gestionnaire = new GestionnaireDeTaches();
        FichierTaches fichier = new FichierTaches();

        if (!fichier.fichierExiste()) {
            LOG.info("Aucun fichier de données trouvé, démarrage avec une liste vide");
            System.out.println("Aucun fichier de données trouvé (taches.csv). Démarrage avec une liste vide.");
        } else {
            try {
                gestionnaire.chargerTaches(fichier.charger());
                LOG.info("{} tâche(s) chargée(s) depuis taches.csv", gestionnaire.getTaches().size());
                System.out.println("Chargement réussi : " + gestionnaire.getTaches().size()
                        + " tâche(s) chargée(s) depuis taches.csv.");
            } catch (IllegalArgumentException e) {
                System.out.println("Impossible de charger taches.csv : " + e.getMessage()
                        + ". Le fichier n'a pas été modifié. Arrêt de l'application.");
                LOG.info("Arrêt de TaskFlow après l'échec du chargement");
                return;
            } catch (IOException e) {
                System.out.println("Impossible de charger taches.csv : erreur de lecture du fichier."
                        + " Le fichier n'a pas été modifié. Arrêt de l'application.");
                LOG.info("Arrêt de TaskFlow après l'échec du chargement");
                return;
            }
        }

        new InterfaceConsole(scanner, gestionnaire, fichier).demarrer();

        scanner.close();
        LOG.info("Arrêt de TaskFlow");
    }

}
