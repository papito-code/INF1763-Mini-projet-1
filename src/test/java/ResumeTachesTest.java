import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class ResumeTachesTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 6, 15);

    private GestionnaireDeTaches gestionnaire;

    @BeforeEach
    void creerGestionnaire() {
        gestionnaire = new GestionnaireDeTaches();
    }

    @Test
    @DisplayName("Avec une liste vide, tous les compteurs valent zéro")
    void listeVide() {
        // Arrange
        GestionnaireDeTaches vide = gestionnaire;

        // Act
        ResumeTaches resume = ResumeTaches.calculer(vide, AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(0, resume.nombreAFaire()),
                () -> assertEquals(0, resume.nombreTerminees()),
                () -> assertEquals(0, resume.nombreEnRetard()));
    }

    @Test
    @DisplayName("Le résumé compte les tâches par statut et les tâches en retard")
    void compteParStatut() {
        // Arrange
        gestionnaire.ajouterTache("Échue hier, à faire", Priorite.NORMALE, AUJOURDHUI.minusDays(1));
        Tache terminee = gestionnaire.ajouterTache("Échue hier, terminée", Priorite.NORMALE, AUJOURDHUI.minusDays(1));
        gestionnaire.terminerTache(terminee.getId());
        gestionnaire.ajouterTache("Sans échéance", Priorite.NORMALE, null);
        gestionnaire.ajouterTache("Échue demain", Priorite.NORMALE, AUJOURDHUI.plusDays(1));

        // Act
        ResumeTaches resume = ResumeTaches.calculer(gestionnaire, AUJOURDHUI);

        // Assert
        assertAll(
                () -> assertEquals(3, resume.nombreAFaire()),
                () -> assertEquals(1, resume.nombreTerminees()),
                () -> assertEquals(1, resume.nombreEnRetard()));
    }

    @Test
    @DisplayName("Un gestionnaire absent est refusé")
    void gestionnaireAbsentRefuse() {
        // Arrange
        GestionnaireDeTaches absent = null;

        // Act
        Executable calcul = () -> ResumeTaches.calculer(absent, AUJOURDHUI);

        // Assert
        assertThrows(IllegalArgumentException.class, calcul);
    }

    @Test
    @DisplayName("Une date du jour absente est refusée")
    void dateAbsenteRefusee() {
        // Arrange
        LocalDate dateAbsente = null;

        // Act
        Executable calcul = () -> ResumeTaches.calculer(gestionnaire, dateAbsente);

        // Assert
        assertThrows(IllegalArgumentException.class, calcul);
    }
}
