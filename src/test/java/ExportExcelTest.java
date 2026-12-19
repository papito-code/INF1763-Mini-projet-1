import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExportExcelTest {

    @TempDir
    Path dossier;

    @Test
    @DisplayName("L'export contient l'en-tête et une ligne par tâche")
    void exporter() throws IOException {
        Tache avec = new Tache(1, "Rapport", Priorite.ELEVEE, LocalDate.of(2026, 12, 31));
        Tache sans = new Tache(2, "Appel", Priorite.BASSE, null);
        Path chemin = dossier.resolve("export.xlsx");

        int nombre = new ExportExcel().exporter(List.of(avec, sans), chemin);

        try (InputStream entree = Files.newInputStream(chemin);
             XSSFWorkbook classeur = new XSSFWorkbook(entree)) {
            Sheet feuille = classeur.getSheetAt(0);
            assertAll(
                    () -> assertEquals(2, nombre),
                    () -> assertEquals("Identifiant", feuille.getRow(0).getCell(0).getStringCellValue()),
                    () -> assertEquals("Statut", feuille.getRow(0).getCell(4).getStringCellValue()),
                    () -> assertEquals(1.0, feuille.getRow(1).getCell(0).getNumericCellValue()),
                    () -> assertEquals("Rapport", feuille.getRow(1).getCell(1).getStringCellValue()),
                    () -> assertEquals("2026-12-31", feuille.getRow(1).getCell(3).getStringCellValue()),
                    () -> assertEquals("À faire", feuille.getRow(1).getCell(4).getStringCellValue()),
                    () -> assertNull(feuille.getRow(2).getCell(3))
            );
        }
    }

    @Test
    @DisplayName("Une liste vide produit un classeur avec seulement l'en-tête")
    void exporterListeVide() throws IOException {
        Path chemin = dossier.resolve("vide.xlsx");

        int nombre = new ExportExcel().exporter(List.of(), chemin);

        try (InputStream entree = Files.newInputStream(chemin);
             XSSFWorkbook classeur = new XSSFWorkbook(entree)) {
            assertAll(
                    () -> assertEquals(0, nombre),
                    () -> assertEquals(0, classeur.getSheetAt(0).getLastRowNum())
            );
        }
    }

    @Test
    @DisplayName("Un dossier inexistant lève une IOException")
    void exporterDossierInexistant() {
        Path chemin = dossier.resolve("inexistant").resolve("export.xlsx");

        assertThrows(IOException.class, () -> new ExportExcel().exporter(List.of(), chemin));
    }
}