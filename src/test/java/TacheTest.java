import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TacheTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 6, 15);

    @ParameterizedTest(name = "Une échéance à {0} jour(s) donne en retard : {1}")
    @CsvSource({"-1, true", "0, false", "1, false"})
    @DisplayName("Détermine le retard selon la date de l'échéance")
    void determineRetardSelonEcheance(int ecart, boolean retardAttendu) {
        // Arrange
        Tache tache = new Tache(1, "Tâche", Priorite.NORMALE, AUJOURDHUI.plusDays(ecart));

        // Act
        boolean retard = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertEquals(retardAttendu, retard);
    }

    @Test
    @DisplayName("Une tâche terminée échue hier n'est pas en retard")
    void tacheTermineeEchueHierNestPasEnRetard() {
        // Arrange
        Tache tache = new Tache(1, "Tâche", Priorite.NORMALE, AUJOURDHUI.minusDays(1));
        tache.setStatut(Statut.TERMINEE);

        // Act
        boolean retard = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(retard);
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est jamais en retard")
    void tacheSansEcheanceNestJamaisEnRetard() {
        // Arrange
        Tache tache = new Tache(1, "Tâche", Priorite.NORMALE, null);

        // Act
        boolean retard = tache.estEnRetard(AUJOURDHUI);

        // Assert
        assertFalse(retard);
    }

    @Test
    @DisplayName("Une date du jour nulle provoque une exception")
    void dateDuJourNulleProvoqueUneException() {
        // Arrange
        Tache tache = new Tache(1, "Tâche", Priorite.NORMALE, AUJOURDHUI);

        // Act et Assert
        assertThrows(IllegalArgumentException.class, () -> tache.estEnRetard(null));
    }
}
