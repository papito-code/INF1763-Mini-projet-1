final class Priorite {
    static final String BASSE = "Basse";
    static final String NORMALE = "Normale";
    static final String ELEVEE = "Élevée";

    private Priorite() {
    }

    static boolean estValide(String libelle) {
        return BASSE.equals(libelle) || NORMALE.equals(libelle) || ELEVEE.equals(libelle);
    }
}
