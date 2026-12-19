import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GestionnaireDeTachesTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 6, 15);

    private GestionnaireDeTaches gestionnaire;

    @BeforeEach
    void initialiserGestionnaireAvecQuatreTaches() {
        // Arrange
        gestionnaire = new GestionnaireDeTaches();
        gestionnaire.ajouterTache("Échue à faire", Priorite.NORMALE, AUJOURDHUI.minusDays(1));
        Tache terminee = gestionnaire.ajouterTache("Échue terminée", Priorite.NORMALE, AUJOURDHUI.minusDays(1));
        terminee.setStatut(Statut.TERMINEE);
        gestionnaire.ajouterTache("Échéance aujourd'hui", Priorite.NORMALE, AUJOURDHUI);
        gestionnaire.ajouterTache("Sans échéance", Priorite.NORMALE, null);
    }

    @Test
    @DisplayName("Compte une tâche en retard parmi quatre tâches")
    void compteUneTacheEnRetard() {
        // Act
        int nombre = gestionnaire.compterTachesEnRetard(AUJOURDHUI);

        // Assert
        assertEquals(1, nombre);
    }

    @Test
    @DisplayName("Une liste vide contient zéro tâche en retard")
    void listeVideNeCompteAucuneTacheEnRetard() {
        // Arrange
        GestionnaireDeTaches gestionnaireVide = new GestionnaireDeTaches();

        // Act
        int nombre = gestionnaireVide.compterTachesEnRetard(AUJOURDHUI);

        // Assert
        assertEquals(0, nombre);
    }

    @Test
    @DisplayName("Une date du jour nulle provoque une exception")
    void dateDuJourNulleProvoqueUneException() {
        // Act et Assert
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.compterTachesEnRetard(null));
    }
}
