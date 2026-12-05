import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

// US-15 : exporte la liste des tâches dans un classeur Excel (.xlsx) avec Apache POI.
public class ExportExcel {

    public static final String NOM_PAR_DEFAUT = "taches.xlsx";

    private static final String[] EN_TETES = {"Identifiant", "Titre", "Priorité", "Échéance", "Statut"};

    // Écrit une ligne d'en-tête, puis une ligne par tâche. Une tâche sans échéance
    // laisse la cellule « Échéance » vide. Renvoie le nombre de tâches exportées.
    // Lève IOException si le fichier ne peut pas être écrit (dossier inexistant,
    // fichier déjà ouvert dans Excel...).
    public int exporter(List<Tache> taches, Path chemin) throws IOException {
        try (Workbook classeur = new XSSFWorkbook()) {
            Sheet feuille = classeur.createSheet("Tâches");

            Row entete = feuille.createRow(0);
            for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
                entete.createCell(colonne).setCellValue(EN_TETES[colonne]);
            }

            int numeroLigne = 1;
            for (Tache tache : taches) {
                Row ligne = feuille.createRow(numeroLigne);
                ligne.createCell(0).setCellValue(tache.getId());
                ligne.createCell(1).setCellValue(tache.getTitre());
                ligne.createCell(2).setCellValue(tache.getPriorite());
                LocalDate echeance = tache.getEcheance();
                if (echeance != null) {
                    ligne.createCell(3).setCellValue(echeance.toString());
                }
                ligne.createCell(4).setCellValue(tache.getStatut().toString());
                numeroLigne++;
            }

            try (OutputStream sortie = Files.newOutputStream(chemin)) {
                classeur.write(sortie);
            }
        }
        return taches.size();
    }
}
