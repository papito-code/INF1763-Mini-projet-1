import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        LOG.info("Démarrage de TaskFlow");

        Configuration configuration;

        try {
            configuration = Configuration.chargerDepuisSysteme();
            LOG.info("Configuration chargée : {}", configuration.environnement());
        } catch (ConfigurationException e) {
            System.out.println("Erreur de configuration : " + e.getMessage());
            LOG.error("Impossible de charger la configuration", e);
            return;
        }

        Charset encodage = Charset.defaultCharset();
        if (System.console() != null) {
            encodage = System.console().charset();
        }

        Scanner scanner = new Scanner(System.in, encodage);
        GestionnaireDeTaches gestionnaire = new GestionnaireDeTaches();

        FichierTaches fichier = new FichierTaches(configuration.fichierDonnees());

        if (!fichier.fichierExiste()) {
            LOG.info("Aucun fichier de données trouvé, démarrage avec une liste vide");
            System.out.println("Aucun fichier de données trouvé ("
                    + configuration.fichierDonnees() + "). Démarrage avec une liste vide.");
        } else {
            try {
                gestionnaire.chargerTaches(fichier.charger());
                LOG.info("{} tâche(s) chargée(s) depuis {}",
                        gestionnaire.getTaches().size(), configuration.fichierDonnees());

                System.out.println("Chargement réussi : "
                        + gestionnaire.getTaches().size()
                        + " tâche(s) chargée(s) depuis "
                        + configuration.fichierDonnees() + ".");

            } catch (IllegalArgumentException e) {
                System.out.println("Impossible de charger "
                        + configuration.fichierDonnees() + " : " + e.getMessage()
                        + ". Le fichier n'a pas été modifié. Arrêt de l'application.");
                LOG.error("Arrêt de TaskFlow après l'échec du chargement", e);
                scanner.close();
                return;

            } catch (IOException e) {
                System.out.println("Impossible de charger "
                        + configuration.fichierDonnees()
                        + " : erreur de lecture du fichier. Arrêt de l'application.");
                LOG.error("Arrêt de TaskFlow après l'échec du chargement", e);
                scanner.close();
                return;
            }
        }

        new InterfaceConsole(scanner, gestionnaire, fichier, configuration.dossierExports(),
                configuration.rapportsUrl(), configuration.rapportsCle()).demarrer();

        scanner.close();
        LOG.info("Arrêt de TaskFlow");
    }
}