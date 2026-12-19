import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FichierTachesTest {

    @TempDir
    Path dossier;

    private Path fichier;
    private FichierTaches fichierTaches;

    @BeforeEach
    void preparer() {
        fichier = dossier.resolve("taches.csv");
        fichierTaches = new FichierTaches(fichier);
    }

    private void ecrire(String... lignes) throws IOException {
        Files.write(fichier, List.of(lignes), StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("fichierExiste reflète la présence du fichier")
    void fichierExiste() throws IOException {
        // Arrange : le dossier temporaire est vide.
        boolean avant = fichierTaches.fichierExiste();

        // Act
        ecrire("1;A;Basse;;À faire");
        boolean apres = fichierTaches.fichierExiste();

        // Assert
        assertFalse(avant);
        assertTrue(apres);
    }

    @Test
    @DisplayName("Un fichier valide est chargé avec tous ses champs")
    void chargerFichierValide() throws IOException {
        // Arrange
        ecrire("1;Écrire le rapport;Élevée;2026-12-31;À faire",
                "2;Appeler le client;Basse;;Terminée");

        // Act
        ArrayList<Tache> taches = fichierTaches.charger();

        // Assert
        assertAll(
                () -> assertEquals(2, taches.size()),
                () -> assertEquals("Écrire le rapport", taches.get(0).getTitre()),
                () -> assertEquals(Priorite.ELEVEE, taches.get(0).getPriorite()),
                () -> assertEquals(LocalDate.of(2026, 12, 31), taches.get(0).getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, taches.get(0).getStatut()),
                () -> assertNull(taches.get(1).getEcheance()),
                () -> assertEquals(Statut.TERMINEE, taches.get(1).getStatut())
        );
    }

    @Test
    @DisplayName("Le fichier de la version 1.0.0 conserve ses quatre tâches et tous leurs champs")
    void chargerDonneesVersion100() throws IOException {
        // Arrange
        Path source = Path.of("verification", "donnees", "13-donnees-v1.0.0.csv");
        Files.copy(source, fichier);
        Tache cafe = new Tache(2, "Acheter du café", Priorite.BASSE, null);
        cafe.setStatut(Statut.TERMINEE);
        List<Tache> attendues = List.of(
                new Tache(1, "Réviser l'examen de génie logiciel", Priorite.ELEVEE, LocalDate.of(2099, 3, 15)),
                cafe,
                new Tache(3, "Préparer la présentation d'équipe", Priorite.NORMALE, LocalDate.of(2099, 12, 31)),
                new Tache(4, "Écrire le rapport d'étape", Priorite.NORMALE, null)
        );

        // Act
        List<Tache> rechargees = fichierTaches.charger();

        // Assert
        verifierTaches(attendues, rechargees);
    }

    @Test
    @DisplayName("Un titre contenant un point-virgule est rechargé intact")
    void titreAvecPointVirgule() throws IOException {
        // Arrange
        ecrire("1;Acheter pain; lait;Normale;;À faire");

        // Act
        ArrayList<Tache> taches = fichierTaches.charger();

        // Assert
        assertEquals("Acheter pain; lait", taches.get(0).getTitre());
    }

    @Test
    @DisplayName("Les lignes vides sont ignorées")
    void ignorerLignesVides() throws IOException {
        // Arrange
        ecrire("1;A;Basse;;À faire", "", "2;B;Basse;;À faire");

        // Act
        List<Tache> taches = fichierTaches.charger();

        // Assert
        assertEquals(2, taches.size());
    }

    @Test
    @DisplayName("Un fichier vide donne une liste vide")
    void fichierVide() throws IOException {
        // Arrange
        ecrire();

        // Act
        List<Tache> taches = fichierTaches.charger();

        // Assert
        assertTrue(taches.isEmpty());
    }

    @Test
    @DisplayName("Un identifiant en double est refusé avec le numéro de ligne")
    void identifiantEnDouble() throws IOException {
        // Arrange
        ecrire("1;A;Basse;;À faire", "1;B;Basse;;À faire");

        // Act
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, fichierTaches::charger);

        // Assert
        assertAll(
                () -> assertTrue(e.getMessage().contains("ligne 2")),
                () -> assertTrue(e.getMessage().contains("double"))
        );
    }

    @ParameterizedTest(name = "ligne « {0} » : message contenant « {1} »")
    @CsvSource(delimiter = '|', value = {
            "1;A;Basse;À faire              | 5 colonnes",
            "abc;A;Basse;;À faire           | identifiant invalide",
            "0;A;Basse;;À faire             | identifiant invalide",
            "-3;A;Basse;;À faire            | identifiant invalide",
            "1;   ;Basse;;À faire           | titre vide",
            "1;A;Urgente;;À faire           | priorité invalide",
            "1;A;Basse;2026-02-30;À faire   | échéance invalide",
            "1;A;Basse;10/08/2026;À faire   | échéance invalide",
            "1;A;Basse;;Fini                | statut invalide"
    })
    @DisplayName("Une ligne mal formée est refusée avec un message précis")
    void ligneMalFormee(String ligne, String messageAttendu) throws IOException {
        // Arrange
        ecrire(ligne);

        // Act
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, fichierTaches::charger);

        // Assert
        assertAll(
                () -> assertTrue(e.getMessage().contains("ligne 1")),
                () -> assertTrue(e.getMessage().contains(messageAttendu.trim()), e.getMessage())
        );
    }

    @Test
    @DisplayName("Charger un fichier absent lève une IOException")
    void chargerFichierAbsent() {
        // Arrange
        assertFalse(Files.exists(fichier));

        // Act et Assert
        assertThrows(NoSuchFileException.class, fichierTaches::charger);
    }

    @Test
    @DisplayName("Sauvegarder puis recharger redonne les mêmes tâches")
    void sauvegarderPuisRecharger() throws IOException {
        // Arrange
        GestionnaireDeTaches gestionnaire = new GestionnaireDeTaches();
        gestionnaire.ajouterTache("Écrire le rapport", Priorite.ELEVEE, LocalDate.of(2026, 12, 31));
        gestionnaire.ajouterTache("Appeler le client", Priorite.BASSE, null);
        gestionnaire.terminerTache(2);

        // Act
        int nombre = fichierTaches.sauvegarder(gestionnaire.getTaches());
        List<Tache> rechargees = fichierTaches.charger();

        // Assert
        assertEquals(2, nombre);
        verifierTaches(gestionnaire.getTaches(), rechargees);
    }

    private static void verifierTaches(List<Tache> attendues, List<Tache> rechargees) {
        assertEquals(attendues.size(), rechargees.size(), "Nombre de tâches");
        for (int i = 0; i < attendues.size(); i++) {
            Tache attendue = attendues.get(i);
            Tache obtenue = rechargees.get(i);
            assertAll("Tâche " + attendue.getId(),
                    () -> assertEquals(attendue.getId(), obtenue.getId(), "Identifiant"),
                    () -> assertEquals(attendue.getTitre(), obtenue.getTitre(), "Titre"),
                    () -> assertEquals(attendue.getPriorite(), obtenue.getPriorite(), "Priorité"),
                    () -> assertEquals(attendue.getEcheance(), obtenue.getEcheance(), "Échéance"),
                    () -> assertEquals(attendue.getStatut(), obtenue.getStatut(), "Statut")
            );
        }
    }

    @Test
    @DisplayName("tacheEnLigne produit le format id;titre;priorité;échéance;statut")
    void tacheEnLigne() {
        // Arrange
        Tache avec = new Tache(3, "A", Priorite.NORMALE, LocalDate.of(2027, 1, 5));
        Tache sans = new Tache(4, "B", Priorite.BASSE, null);

        // Act
        String ligneAvec = fichierTaches.tacheEnLigne(avec);
        String ligneSans = fichierTaches.tacheEnLigne(sans);

        // Assert
        assertAll(
                () -> assertEquals("3;A;Normale;2027-01-05;À faire", ligneAvec),
                () -> assertEquals("4;B;Basse;;À faire", ligneSans)
        );
    }
}
