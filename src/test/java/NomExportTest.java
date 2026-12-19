import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NomExportTest {

    @ParameterizedTest(name = "« {0} » devient « {1} »")
    @CsvSource({
            "'',            taches.xlsx",
            "'   ',         taches.xlsx",
            "rapport,       rapport.xlsx",
            "rapport.xlsx,  rapport.xlsx",
            "RAPPORT.XLSX,  RAPPORT.XLSX",
            "'  mon export ', mon export.xlsx"
    })
    @DisplayName("Le nom d'export est complété avec .xlsx ou prend la valeur par défaut")
    void completer(String saisie, String attendu) {
        assertEquals(attendu, NomExport.completer(saisie));
    }
}