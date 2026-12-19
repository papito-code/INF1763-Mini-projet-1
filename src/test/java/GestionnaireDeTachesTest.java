import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @Nested
    class LogiqueDesTaches {
        private GestionnaireDeTaches gestionnaire;
        private Tache premiere;

        @BeforeEach
        void preparerGestionnaire() {
            gestionnaire = new GestionnaireDeTaches();
            premiere = gestionnaire.ajouterTache("Relire", Priorite.NORMALE, null);
        }

        @Test
        @DisplayName("Les identifiants commencent à 1 et suivent l'ordre des ajouts")
        void ajoutSuccessif() {
            Tache seconde = gestionnaire.ajouterTache("Envoyer", Priorite.BASSE, null);

            assertAll(
                () -> assertEquals(1, premiere.getId()),
                () -> assertEquals(2, seconde.getId()),
                () -> assertEquals(List.of(premiere, seconde), gestionnaire.getTaches())
            );
        }

        @Test
        @DisplayName("Après rechargement, le prochain identifiant suit le maximum même si la liste est désordonnée")
        void ajoutApresChargement() {
            Tache huit = new Tache(8, "Relire", Priorite.BASSE, null);
            Tache trois = new Tache(3, "Corriger", Priorite.NORMALE, null);
            gestionnaire.chargerTaches(new ArrayList<>(List.of(huit, trois)));

            Tache ajout = gestionnaire.ajouterTache("Envoyer", Priorite.ELEVEE, null);

            assertEquals(9, ajout.getId());
            assertNull(gestionnaire.trouverParId(1));
            assertSame(trois, gestionnaire.trouverParId(3));
        }

        @Test
        @DisplayName("Terminer la seconde tâche laisse la première à faire")
        void terminerTacheCiblee() {
            Tache seconde = gestionnaire.ajouterTache("Envoyer", Priorite.BASSE, null);

            gestionnaire.terminerTache(seconde.getId());

            assertEquals(Statut.TERMINEE, seconde.getStatut());
            assertEquals(Statut.A_FAIRE, premiere.getStatut());
        }

        @ParameterizedTest(name = "Identifiant absent {0}")
        @CsvSource({"0", "2"})
        @DisplayName("Les identifiants juste avant et après l'unique tâche sont refusés")
        void identifiantHorsLimites(int id) {
            assertThrows(IllegalArgumentException.class, () -> gestionnaire.terminerTache(id));
            assertEquals(Statut.A_FAIRE, premiere.getStatut());
        }

        @Test
        @DisplayName("Une tâche ne peut pas être terminée deux fois")
        void dejaTerminee() {
            gestionnaire.terminerTache(premiere.getId());

            assertThrows(IllegalStateException.class, () -> gestionnaire.terminerTache(premiere.getId()));
        }

        @ParameterizedTest(name = "« {0} » devient « {1} »")
        @CsvSource({
            "basse, Basse, true",
            "ÉLEVÉE, Élevée, true",
            "elevee, Élevée, true",
            "'  normale  ', Normale, false"
        })
        @DisplayName("La priorité ignore la casse, les accents et les espaces extérieurs")
        void normaliserPriorite(String saisie, String attendue, boolean changementAttendu) {
            boolean changement = gestionnaire.modifierPriorite(premiere.getId(), saisie);

            assertEquals(changementAttendu, changement);
            assertEquals(attendue, premiere.getPriorite());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = "Urgente")
        @DisplayName("Une priorité invalide est refusée sans écraser la priorité existante")
        void prioriteInvalide(String saisie) {
            assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.modifierPriorite(premiere.getId(), saisie));
            assertEquals(Priorite.NORMALE, premiere.getPriorite());
        }

        @Test
        @DisplayName("Une tâche sans échéance reçoit la date demandée")
        void attribuerEcheance() {
            LocalDate date = LocalDate.of(2027, 12, 31);

            gestionnaire.attribuerEcheance(premiere.getId(), date);

            assertEquals(date, premiere.getEcheance());
        }

        @Test
        @DisplayName("Une deuxième attribution est refusée et conserve la date initiale")
        void echeanceDejaPresente() {
            LocalDate date = LocalDate.of(2027, 12, 31);
            gestionnaire.attribuerEcheance(premiere.getId(), date);

            assertThrows(IllegalStateException.class,
                () -> gestionnaire.attribuerEcheance(premiere.getId(), date.plusDays(1)));
            assertEquals(date, premiere.getEcheance());
        }

        @Test
        @DisplayName("Modifier une échéance permet de la reporter à l'année suivante")
        void modifierEcheance() {
            gestionnaire.attribuerEcheance(premiere.getId(), LocalDate.of(2027, 12, 31));
            LocalDate nouvelleDate = LocalDate.of(2028, 1, 1);

            gestionnaire.modifierEcheance(premiere.getId(), nouvelleDate);

            assertEquals(nouvelleDate, premiere.getEcheance());
        }

        @Test
        @DisplayName("Une échéance peut être retirée une seule fois")
        void retirerEcheance() {
            gestionnaire.attribuerEcheance(premiere.getId(), LocalDate.of(2027, 12, 31));

            gestionnaire.retirerEcheance(premiere.getId());

            assertNull(premiere.getEcheance());
            assertThrows(IllegalStateException.class, () -> gestionnaire.retirerEcheance(premiere.getId()));
        }
    }
}
