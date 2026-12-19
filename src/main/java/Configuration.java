import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

public final class Configuration {
    private static final String ENVIRONNEMENT_PAR_DEFAUT = "dev";
    private static final List<String> ENVIRONNEMENTS = List.of("dev", "test", "prod");

    private static final String CLE_DONNEES = "taskflow.donnees";
    private static final String CLE_EXPORTS = "taskflow.exports";
    private static final String CLE_RAPPORTS_URL = "rapports.url";
    private static final String CLE_RAPPORTS_CLE = "rapports.cle";

    private final String environnement;
    private final Path fichierDonnees;
    private final Path dossierExports;
    private final String rapportsUrl;
    private final String rapportsCle;

    private Configuration(String environnement, Path fichierDonnees, Path dossierExports,
                          String rapportsUrl, String rapportsCle) {
        this.environnement = environnement;
        this.fichierDonnees = fichierDonnees;
        this.dossierExports = dossierExports;
        this.rapportsUrl = rapportsUrl;
        this.rapportsCle = rapportsCle;
    }

    public static Configuration chargerDepuisSysteme() {
        Map<String, String> parametres = new HashMap<>();
        Properties proprietes = System.getProperties();
        for (String nom : proprietes.stringPropertyNames()) {
            parametres.put(nom, proprietes.getProperty(nom));
        }
        return charger(System.getenv(), parametres);
    }

    public static Configuration charger(Map<String, String> variables, Map<String, String> parametres) {
        String environnement = lireEnvironnement(variables);
        Properties base = chargerFichier("application.properties");
        Properties propresALEnvironnement = chargerFichier("application-" + environnement + ".properties");

        String donnees = resoudre(CLE_DONNEES, parametres, variables, propresALEnvironnement, base);
        String exports = resoudre(CLE_EXPORTS, parametres, variables, propresALEnvironnement, base);
        String url = resoudre(CLE_RAPPORTS_URL, parametres, variables, propresALEnvironnement, base);
        String cle = resoudre(CLE_RAPPORTS_CLE, parametres, variables, propresALEnvironnement, base);

        if (cle == null) {
            throw new ConfigurationException(messageAbsence("la clé du service de rapports est absente", CLE_RAPPORTS_CLE));
        }
        if (donnees == null) {
            throw new ConfigurationException(messageAbsence("le fichier de données est absent", CLE_DONNEES));
        }
        if (exports == null) {
            throw new ConfigurationException(messageAbsence("le dossier des exports est absent", CLE_EXPORTS));
        }
        if (url == null) {
            throw new ConfigurationException(messageAbsence("l'adresse du service de rapports est absente", CLE_RAPPORTS_URL));
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new ConfigurationException("Configuration invalide : l'adresse du service de rapports doit commencer par "
                    + "http:// ou https://. Corrigez la variable " + nomVariable(CLE_RAPPORTS_URL)
                    + " (fichier .env) ou le paramètre -D" + CLE_RAPPORTS_URL + ".");
        }

        return new Configuration(environnement, Path.of(donnees), Path.of(exports), url, cle);
    }

    private static String lireEnvironnement(Map<String, String> variables) {
        String valeur = nettoyer(variables.get("APP_ENV"));
        if (valeur == null) {
            return ENVIRONNEMENT_PAR_DEFAUT;
        }
        if (!ENVIRONNEMENTS.contains(valeur)) {
            throw new ConfigurationException("Configuration invalide : APP_ENV=" + valeur
                    + " est inconnu. Valeurs permises : dev, test, prod.");
        }
        return valeur;
    }

    private static Properties chargerFichier(String nom) {
        InputStream flux = Configuration.class.getClassLoader().getResourceAsStream(nom);
        if (flux == null) {
            throw new ConfigurationException("Configuration invalide : le fichier " + nom
                    + " est introuvable dans le classpath.");
        }
        // Properties.load(InputStream) lit en ISO-8859-1 : le Reader garde les accents des fichiers UTF-8.
        try (Reader lecteur = new InputStreamReader(flux, StandardCharsets.UTF_8)) {
            Properties proprietes = new Properties();
            proprietes.load(lecteur);
            return proprietes;
        } catch (IOException e) {
            throw new ConfigurationException("Configuration invalide : le fichier " + nom
                    + " ne peut pas être lu.", e);
        }
    }

    private static String resoudre(String cle, Map<String, String> parametres, Map<String, String> variables,
                                   Properties propresALEnvironnement, Properties base) {
        String valeur = nettoyer(parametres.get(cle));
        if (valeur == null) {
            valeur = nettoyer(variables.get(nomVariable(cle)));
        }
        if (valeur == null) {
            valeur = nettoyer(propresALEnvironnement.getProperty(cle));
        }
        if (valeur == null) {
            valeur = nettoyer(base.getProperty(cle));
        }
        return valeur;
    }

    private static String nomVariable(String cle) {
        return cle.replace('.', '_').toUpperCase(Locale.ROOT);
    }

    private static String nettoyer(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return valeur.strip();
    }

    private static String messageAbsence(String sujet, String cle) {
        return "Configuration invalide : " + sujet + ". Définissez la variable " + nomVariable(cle)
                + " (fichier .env) ou le paramètre -D" + cle + ".";
    }

    public String environnement() {
        return environnement;
    }

    public Path fichierDonnees() {
        return fichierDonnees;
    }

    public Path dossierExports() {
        return dossierExports;
    }

    public String rapportsUrl() {
        return rapportsUrl;
    }

    public String rapportsCle() {
        return rapportsCle;
    }

    @Override
    public String toString() {
        return "Configuration[environnement=" + environnement
                + ", fichierDonnees=" + fichierDonnees
                + ", dossierExports=" + dossierExports
                + ", rapportsUrl=" + rapportsUrl
                + ", rapportsCle=<masquée>]";
    }
}
