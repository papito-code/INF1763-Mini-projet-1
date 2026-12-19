import java.time.LocalDate;

public class Tache {

    private int id;
    private String titre;
    private String priorite;     // "Basse", "Normale" ou "Élevée"
    private LocalDate echeance;  // null si la tâche n'a pas d'échéance
    private Statut statut;

    public Tache(int id, String titre, String priorite, LocalDate echeance) {
        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.echeance = echeance;
        this.statut = Statut.A_FAIRE;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getPriorite() {
        return priorite;
    }

    public void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public void retirerEcheance(){
        this.echeance = null;
    }

    public boolean estEnRetard(LocalDate aujourdhui) {
        if (aujourdhui == null) {
            throw new IllegalArgumentException("La date du jour est obligatoire.");
        }
        return echeance != null && echeance.isBefore(aujourdhui) && statut == Statut.A_FAIRE;
    }

}
