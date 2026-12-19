import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MasqueCleTest {

    @ParameterizedTest(name = "« {0} » devient « {1} »")
    @CsvSource({
            "abcd1234, abcd****",
            "abcde, abcd****",
            "abcd, ****",
            "ab, ****"
    })
    @DisplayName("Seuls les quatre premiers caractères d'une clé de plus de quatre caractères restent visibles")
    void masquerCle(String cle, String attendu) {
        // Arrange
        String cleSaisie = cle;

        // Act
        String resultat = MasqueCle.masquer(cleSaisie);

        // Assert
        assertEquals(attendu, resultat);
    }

    @Test
    @DisplayName("Une clé absente est entièrement masquée")
    void cleAbsente() {
        // Arrange
        String cle = null;

        // Act
        String resultat = MasqueCle.masquer(cle);

        // Assert
        assertEquals("****", resultat);
    }
}
