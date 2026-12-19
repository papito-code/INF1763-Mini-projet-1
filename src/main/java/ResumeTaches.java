import java.time.LocalDate;

public final class ResumeTaches {

    private final int aFaire;
    private final int terminees;
    private final int enRetard;

    private ResumeTaches(int aFaire, int terminees, int enRetard) {
        this.aFaire = aFaire;
        this.terminees = terminees;
        this.enRetard = enRetard;
    }

    public static ResumeTaches calculer(GestionnaireDeTaches gestionnaire, LocalDate aujourdhui) {
        if (gestionnaire == null) {
            throw new IllegalArgumentException("Le gestionnaire de tâches est obligatoire.");
        }
        int enRetard = gestionnaire.compterTachesEnRetard(aujourdhui);
        int aFaire = 0;
        int terminees = 0;
        for (Tache tache : gestionnaire.getTaches()) {
            if (tache.getStatut() == Statut.A_FAIRE) {
                aFaire++;
            } else if (tache.getStatut() == Statut.TERMINEE) {
                terminees++;
            }
        }
        return new ResumeTaches(aFaire, terminees, enRetard);
    }

    public int nombreAFaire() {
        return aFaire;
    }

    public int nombreTerminees() {
        return terminees;
    }

    public int nombreEnRetard() {
        return enRetard;
    }
}
