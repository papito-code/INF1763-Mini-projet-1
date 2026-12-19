import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrioriteTest {

    @Test
    @DisplayName("Les trois priorités officielles sont acceptées")
    void prioritesOfficiellesValides() {
        // Arrange : les libellés exacts définis dans Priorite
        String basse = Priorite.BASSE;
        String normale = Priorite.NORMALE;
        String elevee = Priorite.ELEVEE;

        // Act et Assert
        assertAll(
            () -> assertTrue(Priorite.estValide(basse)),
            () -> assertTrue(Priorite.estValide(normale)),
            () -> assertTrue(Priorite.estValide(elevee))
        );
    }

    @ParameterizedTest(name = "« {0} » est refusé")
    @CsvSource({
        "basse",
        "NORMALE",
        "elevee",
        "Haute",
        "''"
    })
    @DisplayName("Un libellé qui n'est pas exactement une priorité officielle est refusé")
    void libelleInvalideRefuse(String libelle) {
        // Act
        boolean resultat = Priorite.estValide(libelle);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une priorité absente (null) est refusée sans erreur")
    void prioriteNullRefusee() {
        // Arrange
        String libelle = null;

        // Act
        boolean resultat = Priorite.estValide(libelle);

        // Assert
        assertFalse(resultat);
    }
}
