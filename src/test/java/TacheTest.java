import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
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

    @Test
    @DisplayName("Une nouvelle tâche conserve ses données et commence au statut À faire")
    void creationAvecEcheance() {
        LocalDate date = LocalDate.of(2028, 2, 29);

        Tache tache = new Tache(7, "Remettre le rapport", Priorite.ELEVEE, date);

        assertAll(
            () -> assertEquals(7, tache.getId()),
            () -> assertEquals("Remettre le rapport", tache.getTitre()),
            () -> assertEquals(Priorite.ELEVEE, tache.getPriorite()),
            () -> assertEquals(date, tache.getEcheance()),
            () -> assertEquals(Statut.A_FAIRE, tache.getStatut())
        );
    }

    @Test
    @DisplayName("Retirer l'échéance conserve le statut et la priorité de la tâche")
    void retraitEcheance() {
        Tache tache = new Tache(1, "Relire", Priorite.BASSE, LocalDate.of(2027, 1, 1));
        tache.setStatut(Statut.TERMINEE);

        tache.retirerEcheance();

        assertNull(tache.getEcheance());
        assertEquals(Statut.TERMINEE, tache.getStatut());
        assertEquals(Priorite.BASSE, tache.getPriorite());
    }
}
