import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FichierTaches {

    private static final Logger LOG = LoggerFactory.getLogger(FichierTaches.class);

    private static final Path CHEMIN_PAR_DEFAUT = Path.of("taches.csv");

    private final Path CHEMIN;

    public FichierTaches() {
        this(CHEMIN_PAR_DEFAUT);
    }

    // Permet aux tests (et plus tard à la configuration) de choisir le fichier.
    public FichierTaches(Path chemin) {
        this.CHEMIN = chemin;
    }

    public boolean fichierExiste() {
        return Files.exists(CHEMIN);
    }

    public String tacheEnLigne(Tache tache) {
        return tache.getId() + ";" + tache.getTitre() + ";" + tache.getPriorite() + ";"
                + (tache.getEcheance() == null ? "" : tache.getEcheance()) + ";" + tache.getStatut();
    }

    public int sauvegarder(ArrayList<Tache> taches) throws IOException {
        ArrayList<String> lignesCsv = new ArrayList<>();

        for (Tache tache : taches) {
            lignesCsv.add(tacheEnLigne(tache));
        }

        Files.write(CHEMIN, lignesCsv, StandardCharsets.UTF_8);
        return lignesCsv.size();
    }

    // Lève IllegalArgumentException avec le numéro de ligne si une ligne est mal formée.
    public ArrayList<Tache> charger() throws IOException {
        ArrayList<Tache> taches = new ArrayList<>();
        Set<Integer> identifiantsVus = new HashSet<>();
        int numero = 0;

        List<String> lignes;
        try {
            lignes = Files.readAllLines(CHEMIN, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.error("Fichier de données {} illisible", CHEMIN, e);
            throw e;
        }

        for (String ligne : lignes) {
            numero++;
            if (ligne.isBlank()) {
                continue;
            }
            try {
                Tache tache = ligneEnTache(ligne, numero);
                if (!identifiantsVus.add(tache.getId())) {
                    throw new IllegalArgumentException(
                            "ligne " + numero + ", identifiant en double (" + tache.getId() + ")");
                }
                taches.add(tache);
            } catch (IllegalArgumentException e) {
                LOG.error("Fichier de données {} mal formé à la ligne {}", CHEMIN, numero, e);
                throw e;
            }
        }
        return taches;
    }

    private Tache ligneEnTache(String ligne, int numero) {
        String[] champs = ligne.split(";", -1);
        if (champs.length < 5) {
            throw new IllegalArgumentException(
                    "ligne " + numero + ", 5 colonnes attendues au lieu de " + champs.length);
        }

        // AN-01 : le titre peut contenir « ; ». Les autres colonnes n'en contiennent jamais,
        // donc le titre correspond à tout ce qui se trouve entre la première colonne et les trois dernières.
        int nbChamps = champs.length;
        String titre = String.join(";", Arrays.copyOfRange(champs, 1, nbChamps - 3));
        String texteEcheance = champs[nbChamps - 2];
        String texteStatut = champs[nbChamps - 1];

        int id;
        try {
            id = Integer.parseInt(champs[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ligne " + numero + ", identifiant invalide");
        }
        if (id <= 0) {
            throw new IllegalArgumentException("ligne " + numero + ", identifiant invalide");
        }

        if (titre.isBlank()) {
            throw new IllegalArgumentException("ligne " + numero + ", titre vide");
        }

        String priorite = champs[nbChamps - 3];
        if (!Priorite.estValide(priorite)) {
            throw new IllegalArgumentException("ligne " + numero + ", priorité invalide");
        }

        LocalDate echeance = null;
        if (!texteEcheance.isEmpty()) {
            try {
                echeance = LocalDate.parse(texteEcheance);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("ligne " + numero + ", échéance invalide");
            }
        }

        Statut statut = Statut.depuisLibelle(texteStatut);
        if (statut == null) {
            throw new IllegalArgumentException("ligne " + numero + ", statut invalide");
        }

        Tache tache = new Tache(id, titre, priorite, echeance);
        tache.setStatut(statut);
        return tache;
    }

}
