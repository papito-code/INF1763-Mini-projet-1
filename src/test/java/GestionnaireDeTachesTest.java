import java.time.LocalDate;
import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GestionnaireDeTachesTest {

    private GestionnaireDeTaches gestionnaire;

    @BeforeEach
    void preparer() {
        gestionnaire = new GestionnaireDeTaches();
    }

    @Test
    @DisplayName("Une tâche ajoutée reçoit l'identifiant 1, le statut À faire et ses données")
    void ajouterTache() {
        Tache tache = gestionnaire.ajouterTache("Écrire le rapport", Priorite.NORMALE, LocalDate.of(2026, 12, 31));

        assertAll(
                () -> assertEquals(1, tache.getId()),
                () -> assertEquals("Écrire le rapport", tache.getTitre()),
                () -> assertEquals(Priorite.NORMALE, tache.getPriorite()),
                () -> assertEquals(LocalDate.of(2026, 12, 31), tache.getEcheance()),
                () -> assertEquals(Statut.A_FAIRE, tache.getStatut())
        );
    }

    @Test
    @DisplayName("Les identifiants sont attribués dans l'ordre")
    void identifiantsSequentiels() {
        Tache premiere = gestionnaire.ajouterTache("A", Priorite.BASSE, null);
        Tache deuxieme = gestionnaire.ajouterTache("B", Priorite.BASSE, null);

        assertAll(
                () -> assertEquals(1, premiere.getId()),
                () -> assertEquals(2, deuxieme.getId()),
                () -> assertEquals(2, gestionnaire.getTaches().size())
        );
    }

    @Test
    @DisplayName("trouverParId renvoie null pour un identifiant inconnu")
    void trouverParIdInconnu() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, null);

        assertNull(gestionnaire.trouverParId(99));
    }

    @Test
    @DisplayName("Terminer une tâche change son statut")
    void terminerTache() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, null);

        Tache tache = gestionnaire.terminerTache(1);

        assertEquals(Statut.TERMINEE, tache.getStatut());
    }

    @Test
    @DisplayName("Terminer une tâche inexistante lève une exception")
    void terminerTacheInconnue() {
        assertThrows(IllegalArgumentException.class, () -> gestionnaire.terminerTache(5));
    }

    @Test
    @DisplayName("Terminer deux fois la même tâche lève une exception")
    void terminerDeuxFois() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, null);
        gestionnaire.terminerTache(1);

        assertThrows(IllegalStateException.class, () -> gestionnaire.terminerTache(1));
    }

    @ParameterizedTest(name = "saisie « {0} » donne {1}")
    @CsvSource({
            "basse,   Basse",
            "BASSE,   Basse",
            "normale, Normale",
            "elevee,  Élevée",
            "ÉLEVÉE,  Élevée",
            "' Élevée ', Élevée"
    })
    @DisplayName("La saisie de la priorité ignore la casse, les accents et les espaces")
    void modifierPrioriteNormalisee(String saisie, String attendue) {
        gestionnaire.ajouterTache("A", Priorite.NORMALE, null);
        // Si la priorité attendue est déjà Normale, on part d'une autre pour voir le changement.
        gestionnaire.trouverParId(1).setPriorite(Priorite.NORMALE.equals(attendue) ? Priorite.BASSE : Priorite.NORMALE);

        boolean modifiee = gestionnaire.modifierPriorite(1, saisie);

        assertAll(
                () -> assertTrue(modifiee),
                () -> assertEquals(attendue, gestionnaire.trouverParId(1).getPriorite())
        );
    }

    @Test
    @DisplayName("Remettre la même priorité renvoie false")
    void memePriorite() {
        gestionnaire.ajouterTache("A", Priorite.NORMALE, null);

        assertFalse(gestionnaire.modifierPriorite(1, "normale"));
    }

    @Test
    @DisplayName("Une priorité invalide lève une exception et ne change rien")
    void prioriteInvalide() {
        gestionnaire.ajouterTache("A", Priorite.NORMALE, null);

        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> gestionnaire.modifierPriorite(1, "urgente")),
                () -> assertThrows(IllegalArgumentException.class, () -> gestionnaire.modifierPriorite(1, null)),
                () -> assertEquals(Priorite.NORMALE, gestionnaire.trouverParId(1).getPriorite())
        );
    }

    @Test
    @DisplayName("Attribuer une échéance à une tâche sans échéance fonctionne")
    void attribuerEcheance() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, null);

        Tache tache = gestionnaire.attribuerEcheance(1, LocalDate.of(2027, 1, 15));

        assertEquals(LocalDate.of(2027, 1, 15), tache.getEcheance());
    }

    @Test
    @DisplayName("Attribuer une échéance à une tâche qui en a déjà une lève une exception")
    void attribuerEcheanceDejaPresente() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, LocalDate.of(2027, 1, 1));

        assertThrows(IllegalStateException.class,
                () -> gestionnaire.attribuerEcheance(1, LocalDate.of(2027, 2, 2)));
    }

    @Test
    @DisplayName("Modifier puis retirer une échéance")
    void modifierEtRetirerEcheance() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, LocalDate.of(2027, 1, 1));

        Tache modifiee = gestionnaire.modifierEcheance(1, LocalDate.of(2027, 3, 3));
        LocalDate apresModification = modifiee.getEcheance();
        Tache retiree = gestionnaire.retirerEcheance(1);

        assertAll(
                () -> assertEquals(LocalDate.of(2027, 3, 3), apresModification),
                () -> assertNull(retiree.getEcheance())
        );
    }

    @Test
    @DisplayName("Retirer l'échéance d'une tâche qui n'en a pas lève une exception")
    void retirerEcheanceAbsente() {
        gestionnaire.ajouterTache("A", Priorite.BASSE, null);

        assertThrows(IllegalStateException.class, () -> gestionnaire.retirerEcheance(1));
    }

    @Test
    @DisplayName("Après un chargement, le prochain identifiant suit le plus grand identifiant chargé")
    void chargerTachesCalculeProchainId() {
        ArrayList<Tache> chargees = new ArrayList<>();
        chargees.add(new Tache(2, "B", Priorite.BASSE, null));
        chargees.add(new Tache(7, "C", Priorite.BASSE, null));

        gestionnaire.ajouterTache("Ancienne", Priorite.BASSE, null);
        gestionnaire.chargerTaches(chargees);
        Tache nouvelle = gestionnaire.ajouterTache("Nouvelle", Priorite.BASSE, null);

        assertAll(
                () -> assertEquals(8, nouvelle.getId()),
                () -> assertEquals(3, gestionnaire.getTaches().size())
        );
    }
}