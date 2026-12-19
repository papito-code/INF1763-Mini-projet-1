import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Simule un utilisateur : on écrit les saisies au clavier, on lit ce qui s'affiche.
class InterfaceConsoleTest {

    @TempDir
    Path dossier;

    private GestionnaireDeTaches gestionnaire;
    private FichierTaches fichier;

    @BeforeEach
    void preparer() {
        gestionnaire = new GestionnaireDeTaches();
        fichier = new FichierTaches(dossier.resolve("taches.csv"));
    }

    // Joue les saisies (une par ligne), puis quitte avec l'option 9. Renvoie l'affichage.
    private String executer(String... saisies) {
        String entree = String.join("\n", saisies) + "\n9\n";
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        PrintStream ancienne = System.out;
        System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));
        try {
            new InterfaceConsole(new Scanner(entree), gestionnaire, fichier).demarrer();
        } finally {
            System.setOut(ancienne);
        }
        return sortie.toString(StandardCharsets.UTF_8);
    }

    private void ajouterRapport() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, null);
    }

    // ----- Menu -----

    @Test
    @DisplayName("L'option 9 quitte l'application")
    void quitter() {
        assertTrue(executer().contains("Au revoir"));
    }

    @ParameterizedTest(name = "choix « {0} » refusé")
    @CsvSource({"abc", "42", "0", "-1"})
    @DisplayName("Un choix de menu invalide est refusé sans plantage")
    void choixInvalide(String choix) {
        assertTrue(executer(choix).contains("Veuillez choisir un numéro de la liste"));
    }

    // ----- Afficher -----

    @Test
    @DisplayName("Afficher avec une liste vide donne un message explicite")
    void afficherListeVide() {
        assertTrue(executer("2").contains("Aucune tâche"));
    }

    @Test
    @DisplayName("Afficher montre les champs de chaque tâche")
    void afficherTaches() {
        ajouterRapport();
        gestionnaire.ajouterTache("Appel", Priorite.BASSE, LocalDate.of(2099, 1, 1));

        String affichage = executer("2");

        assertAll(
                () -> assertTrue(affichage.contains("Titre : Rapport")),
                () -> assertTrue(affichage.contains("Date d'échéance : Aucune")),
                () -> assertTrue(affichage.contains("Titre : Appel")),
                () -> assertTrue(affichage.contains("Date d'échéance : 2099-01-01"))
        );
    }

    // ----- Ajouter -----

    @Test
    @DisplayName("Ajout complet : titre, priorité Élevée (3), échéance")
    void ajoutComplet() {
        String affichage = executer("1", "Rapport", "3", "2099-12-31");

        Tache tache = gestionnaire.trouverParId(1);
        assertAll(
                () -> assertTrue(affichage.contains("Tâche ajoutée avec succès")),
                () -> assertEquals("Rapport", tache.getTitre()),
                () -> assertEquals(Priorite.ELEVEE, tache.getPriorite()),
                () -> assertEquals(LocalDate.of(2099, 12, 31), tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Ajout avec Entrée partout : priorité Normale et aucune échéance")
    void ajoutParDefaut() {
        String affichage = executer("1", "Rapport", "", "");

        Tache tache = gestionnaire.trouverParId(1);
        assertAll(
                () -> assertTrue(affichage.contains("Échéance : Aucune")),
                () -> assertEquals(Priorite.NORMALE, tache.getPriorite()),
                () -> assertNull(tache.getEcheance())
        );
    }

    @Test
    @DisplayName("Un titre vide est refusé puis la saisie continue")
    void ajoutTitreVide() {
        String affichage = executer("1", "", "Rapport", "", "");

        assertAll(
                () -> assertTrue(affichage.contains("le titre est obligatoire")),
                () -> assertEquals(1, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("Une priorité invalide est refusée puis la saisie continue")
    void ajoutPrioriteInvalide() {
        String affichage = executer("1", "Rapport", "x", "1", "");

        assertAll(
                () -> assertTrue(affichage.contains("Erreur : choisissez")),
                () -> assertEquals(Priorite.BASSE, gestionnaire.trouverParId(1).getPriorite())
        );
    }

    @Test
    @DisplayName("Une date invalide est refusée, une date passée est acceptée avec un avertissement")
    void ajoutDates() {
        String affichage = executer("1", "Rapport", "", "2026-02-30", "2020-01-01");

        assertAll(
                () -> assertTrue(affichage.contains("date invalide")),
                () -> assertTrue(affichage.contains("déjà passée")),
                () -> assertEquals(LocalDate.of(2020, 1, 1), gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @ParameterizedTest(name = "annulation à l''étape : {0}")
    @CsvSource({
            "titre,    'annuler'",
            "priorité, 'Rapport|annuler'",
            "échéance, 'Rapport||annuler'"
    })
    @DisplayName("Écrire « annuler » à n'importe quelle étape n'ajoute aucune tâche")
    void ajoutAnnule(String etape, String saisies) {
        String[] lignes = ("1|" + saisies).split("\\|", -1);

        String affichage = executer(lignes);

        assertAll(
                () -> assertTrue(affichage.contains("Ajout annulé")),
                () -> assertTrue(gestionnaire.getTaches().isEmpty())
        );
    }

    // ----- Terminer -----

    @Test
    @DisplayName("Terminer une tâche existante")
    void terminer() {
        ajouterRapport();

        String affichage = executer("3", "1");

        assertAll(
                () -> assertTrue(affichage.contains("est maintenant terminée")),
                () -> assertEquals(Statut.TERMINEE, gestionnaire.trouverParId(1).getStatut())
        );
    }

    @Test
    @DisplayName("Terminer une tâche déjà terminée affiche un message")
    void terminerDejaTerminee() {
        ajouterRapport();
        gestionnaire.terminerTache(1);

        assertTrue(executer("3", "1").contains("déjà terminée"));
    }

    @Test
    @DisplayName("Terminer avec une liste vide donne un message explicite")
    void terminerListeVide() {
        assertTrue(executer("3").contains("Aucune tâche"));
    }

    @Test
    @DisplayName("Un identifiant invalide ou inconnu est redemandé")
    void identifiantRedemande() {
        ajouterRapport();

        String affichage = executer("3", "abc", "0", "99", "1");

        assertAll(
                () -> assertTrue(affichage.contains("Identifiant invalide")),
                () -> assertTrue(affichage.contains("99")),
                () -> assertEquals(Statut.TERMINEE, gestionnaire.trouverParId(1).getStatut())
        );
    }

    // ----- Priorité -----

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void modifierPriorite() {
        ajouterRapport();

        executer("4", "1", "elevee");

        assertEquals(Priorite.ELEVEE, gestionnaire.trouverParId(1).getPriorite());
    }

    @Test
    @DisplayName("Remettre la même priorité affiche un message")
    void modifierPrioriteIdentique() {
        ajouterRapport();

        assertTrue(executer("4", "1", "normale").contains("a déjà la priorité"));
    }

    @Test
    @DisplayName("Une priorité invalide affiche l'erreur")
    void modifierPrioriteInvalide() {
        ajouterRapport();

        assertTrue(executer("4", "1", "urgente").contains("Priorité invalide"));
    }

    @Test
    @DisplayName("Modifier la priorité avec une liste vide donne un message explicite")
    void modifierPrioriteListeVide() {
        assertTrue(executer("4").contains("Aucune tâche"));
    }

    // ----- Échéances -----

    @Test
    @DisplayName("Attribuer une échéance")
    void attribuerEcheance() {
        ajouterRapport();

        String affichage = executer("5", "1", "2099-05-05");

        assertAll(
                () -> assertTrue(affichage.contains("a maintenant l'échéance 2099-05-05")),
                () -> assertEquals(LocalDate.of(2099, 5, 5), gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @Test
    @DisplayName("Attribuer une échéance à une tâche qui en a déjà une est refusé")
    void attribuerEcheanceDejaPresente() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, LocalDate.of(2099, 1, 1));

        assertTrue(executer("5", "1").contains("a déjà une échéance"));
    }

    @Test
    @DisplayName("Attribuer : date invalide redemandée, puis Entrée annule")
    void attribuerEcheanceAnnulee() {
        ajouterRapport();

        String affichage = executer("5", "1", "pas-une-date", "");

        assertAll(
                () -> assertTrue(affichage.contains("date invalide")),
                () -> assertTrue(affichage.contains("Attribution annulée")),
                () -> assertNull(gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @Test
    @DisplayName("Attribuer une date passée affiche un avertissement")
    void attribuerEcheancePassee() {
        ajouterRapport();

        assertTrue(executer("5", "1", "2020-01-01").contains("déjà passée"));
    }

    @Test
    @DisplayName("Modifier une échéance")
    void modifierEcheance() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, LocalDate.of(2099, 1, 1));

        String affichage = executer("6", "1", "2099-02-02");

        assertAll(
                () -> assertTrue(affichage.contains("2099-02-02")),
                () -> assertEquals(LocalDate.of(2099, 2, 2), gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @Test
    @DisplayName("Modifier une échéance : date invalide redemandée, date passée avertie")
    void modifierEcheanceInvalideEtPassee() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, LocalDate.of(2099, 1, 1));

        String affichage = executer("6", "1", "n'importe quoi", "2020-01-01");

        assertAll(
                () -> assertTrue(affichage.contains("date invalide")),
                () -> assertTrue(affichage.contains("déjà passée")),
                () -> assertEquals(LocalDate.of(2020, 1, 1), gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @Test
    @DisplayName("Modifier une échéance avec Entrée retire l'échéance")
    void modifierEcheanceVide() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, LocalDate.of(2099, 1, 1));

        executer("6", "1", "");

        assertNull(gestionnaire.trouverParId(1).getEcheance());
    }

    @Test
    @DisplayName("Retirer une échéance")
    void retirerEcheance() {
        gestionnaire.ajouterTache("Rapport", Priorite.NORMALE, LocalDate.of(2099, 1, 1));

        String affichage = executer("7", "1");

        assertAll(
                () -> assertTrue(affichage.contains("est maintenant sans échéance")),
                () -> assertNull(gestionnaire.trouverParId(1).getEcheance())
        );
    }

    @Test
    @DisplayName("Retirer l'échéance d'une tâche qui n'en a pas affiche un message")
    void retirerEcheanceAbsente() {
        ajouterRapport();

        assertTrue(executer("7", "1").contains("n'a déjà pas d'échéance"));
    }

    // ----- Sauvegarde et export -----

    @Test
    @DisplayName("Sauvegarder écrit le fichier et indique le nombre de tâches")
    void sauvegarder() {
        ajouterRapport();

        String affichage = executer("8");

        assertAll(
                () -> assertTrue(affichage.contains("Sauvegarde réussie : 1 tâche(s)")),
                () -> assertTrue(Files.exists(dossier.resolve("taches.csv")))
        );
    }

    @Test
    @DisplayName("Un échec d'écriture est signalé à l'utilisateur")
    void sauvegarderEchec() {
        fichier = new FichierTaches(dossier.resolve("inexistant").resolve("taches.csv"));
        ajouterRapport();

        assertTrue(executer("8").contains("Échec de la sauvegarde"));
    }

    @Test
    @DisplayName("Exporter vers Excel crée le fichier .xlsx")
    void exporterExcel() {
        ajouterRapport();
        String nom = dossier.resolve("export").toString();

        String affichage = executer("10", nom);

        assertAll(
                () -> assertTrue(affichage.contains("Export réussi : 1 tâche(s)")),
                () -> assertTrue(Files.exists(dossier.resolve("export.xlsx")))
        );
    }

    @Test
    @DisplayName("Un échec d'export est signalé à l'utilisateur")
    void exporterExcelEchec() {
        ajouterRapport();
        String nom = dossier.resolve("inexistant").resolve("export").toString();

        assertTrue(executer("10", nom).contains("Échec de l'export"));
    }
}