import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigurationTest {
    private static final String CLE_FACTICE = "cle-de-test-factice";

    @Test
    @DisplayName("Sans APP_ENV, l'environnement est dev et l'adresse des rapports vient du fichier dev")
    void sansAppEnvLEnvironnementEstDev() {
        // Arrange
        Map<String, String> variables = Map.of("RAPPORTS_CLE", CLE_FACTICE);
        Map<String, String> parametres = Map.of();

        // Act
        Configuration configuration = Configuration.charger(variables, parametres);

        // Assert
        assertEquals("dev", configuration.environnement());
        assertEquals("http://localhost:8081/rapports", configuration.rapportsUrl());
    }

    @Test
    @DisplayName("Avec APP_ENV=test, le fichier test remplace l'adresse de base et garde les autres valeurs de base")
    void avecAppEnvTestLeFichierTestRemplaceLaBase() {
        // Arrange
        Map<String, String> variables = Map.of("APP_ENV", "test", "RAPPORTS_CLE", CLE_FACTICE);
        Map<String, String> parametres = Map.of();

        // Act
        Configuration configuration = Configuration.charger(variables, parametres);

        // Assert
        assertAll(
                () -> assertEquals("test", configuration.environnement()),
                () -> assertEquals("https://rapports-test.example.com/api", configuration.rapportsUrl()),
                () -> assertFalse(configuration.rapportsUrl().equals("http://localhost:8080/rapports")),
                () -> assertEquals(Path.of("taches.csv"), configuration.fichierDonnees()));
    }

    @Test
    @DisplayName("Un paramètre -D l'emporte sur RAPPORTS_URL, qui l'emporte sur le fichier")
    void ordreDePrioritePourLAdresseDesRapports() {
        // Arrange
        Map<String, String> sansSurcharge = Map.of("RAPPORTS_CLE", CLE_FACTICE);
        Map<String, String> avecVariable = Map.of(
                "RAPPORTS_CLE", CLE_FACTICE, "RAPPORTS_URL", "https://variable.example.com");
        Map<String, String> avecParametre = Map.of("rapports.url", "https://parametre.example.com");

        // Act
        Configuration depuisFichier = Configuration.charger(sansSurcharge, Map.of());
        Configuration depuisVariable = Configuration.charger(avecVariable, Map.of());
        Configuration depuisParametre = Configuration.charger(avecVariable, avecParametre);

        // Assert
        assertAll(
                () -> assertEquals("http://localhost:8081/rapports", depuisFichier.rapportsUrl()),
                () -> assertEquals("https://variable.example.com", depuisVariable.rapportsUrl()),
                () -> assertEquals("https://parametre.example.com", depuisParametre.rapportsUrl()));
    }

    @Test
    @DisplayName("Une clé de rapports absente est refusée avec un message qui nomme RAPPORTS_CLE")
    void uneCleAbsenteEstRefusee() {
        // Arrange
        Map<String, String> variables = Map.of();
        Map<String, String> parametres = Map.of();

        // Act
        ConfigurationException erreur = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variables, parametres));

        // Assert
        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Une clé de rapports vide ou faite d'espaces est refusée comme une clé absente")
    void uneCleVideOuFaiteDEspacesEstRefusee() {
        // Arrange
        Map<String, String> variablesVides = Map.of("RAPPORTS_CLE", "");
        Map<String, String> parametresEspaces = Map.of("rapports.cle", "   ");

        // Act
        ConfigurationException erreurVide = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variablesVides, Map.of()));
        ConfigurationException erreurEspaces = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(Map.of(), parametresEspaces));

        // Assert
        assertAll(
                () -> assertTrue(erreurVide.getMessage().contains("RAPPORTS_CLE")),
                () -> assertTrue(erreurEspaces.getMessage().contains("RAPPORTS_CLE")));
    }

    @Test
    @DisplayName("APP_ENV=staging est refusé avec un message qui nomme APP_ENV")
    void unEnvironnementInconnuEstRefuse() {
        // Arrange
        Map<String, String> variables = Map.of("APP_ENV", "staging", "RAPPORTS_CLE", CLE_FACTICE);
        Map<String, String> parametres = Map.of();

        // Act
        ConfigurationException erreur = assertThrows(ConfigurationException.class,
                () -> Configuration.charger(variables, parametres));

        // Assert
        assertTrue(erreur.getMessage().contains("APP_ENV"));
    }

    @Test
    @DisplayName("toString() n'affiche jamais la valeur de la clé de rapports")
    void toStringNAffichePasLaCle() {
        // Arrange
        Configuration configuration = Configuration.charger(Map.of("RAPPORTS_CLE", CLE_FACTICE), Map.of());

        // Act
        String texte = configuration.toString();

        // Assert
        assertFalse(texte.contains(CLE_FACTICE));
    }
}
