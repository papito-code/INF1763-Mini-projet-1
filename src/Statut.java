public enum Statut {

    A_FAIRE("À faire"),
    TERMINEE("Terminée");

    private final String libelle; // texte affiché et écrit dans le CSV

    Statut(String libelle) {
        this.libelle = libelle;
    }

    // Renvoie le statut qui a exactement ce libellé, ou null s'il n'existe pas.
    public static Statut depuisLibelle(String libelle) {
        for (Statut statut : values()) {
            if (statut.libelle.equals(libelle)) {
                return statut;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
