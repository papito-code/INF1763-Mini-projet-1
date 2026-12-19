import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestionnaireDeTaches {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireDeTaches.class);

    private ArrayList<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    // US-01 : Crée une tâche avec le prochain identifiant et l'ajouter à la liste.
    public Tache ajouterTache(String titre, String priorite, LocalDate echeance) {
        Tache tache = new Tache(prochainId, titre, priorite, echeance);
        taches.add(tache);
        prochainId++;
        LOG.info("Tâche {} ajoutée", tache.getId());
        return tache;
    }

    public ArrayList<Tache> getTaches() {
        return taches;
    }

    // Renvoie la tâche qui a cet identifiant, ou null si elle n'existe pas.
    public Tache trouverParId(int id) {
        for (Tache tache : taches) {
            if (tache.getId() == id) {
                return tache;
            }
        }
        return null;
    }

    // Renvoie la tâche qui a cet identifiant, ou lève une exception si elle n'existe pas.
    private Tache trouverTacheExistante(int id) {
        Tache tache = trouverParId(id);
        if (tache == null) {
            LOG.warn("Identifiant inconnu : {}", id);
            throw new IllegalArgumentException("Aucune tâche avec l'identifiant " + id + ".");
        }
        return tache;
    }

    // US-03 : marque une tâche existante comme terminée.
    public Tache terminerTache(int id) {
        Tache tache = trouverTacheExistante(id);
        if (tache.getStatut() == Statut.TERMINEE) {
            LOG.warn("Tâche {} déjà terminée, aucune modification", id);
            throw new IllegalStateException(
                    "La tâche " + id + " est déjà terminée. Aucune modification n'est nécessaire.");
        }
        tache.setStatut(Statut.TERMINEE);
        return tache;
    }

    // US-04 : modifie la priorité d'une tâche existante.
    // Renvoie false si la tâche avait déjà cette priorité.
    public boolean modifierPriorite(int id, String saisie) {
        Tache tache = trouverTacheExistante(id);
        String priorite = normaliserPriorite(saisie);
        if (priorite == null) {
            LOG.warn("Priorité invalide refusée pour la tâche {}", id);
            throw new IllegalArgumentException("Priorité invalide. Choisissez " + Priorite.BASSE
                    + ", " + Priorite.NORMALE + " ou " + Priorite.ELEVEE + ".");
        }
        if (tache.getPriorite().equals(priorite)) {
            return false;
        }
        tache.setPriorite(priorite);
        return true;
    }

    // Accepte la saisie sans tenir compte de la casse ni des accents.
    private String normaliserPriorite(String saisie) {
        if (saisie == null) {
            return null;
        }
        String texte = Normalizer.normalize(saisie.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        switch (texte) {
            case "basse":   return Priorite.BASSE;
            case "normale": return Priorite.NORMALE;
            case "elevee":  return Priorite.ELEVEE;
            default:        return null;
        }
    }

    // US-05 : attribuer une échéance à une tâche qui n'en a pas encore.
    public Tache attribuerEcheance(int id, LocalDate echeance) {
        Tache tache = trouverTacheExistante(id);

        if (tache.getEcheance() != null) {
            throw new IllegalStateException("La tâche " + id + " a déjà une échéance (" + tache.getEcheance()
                    + ").");
        }

        tache.setEcheance(echeance);
        return tache;
    }

    //US-06 : Modifier une échéance
    public Tache modifierEcheance(int id, LocalDate echeance){

        Tache tache = trouverTacheExistante(id);

        tache.setEcheance(echeance);
        return tache;

    }

    // US-07 : retirer une echéance
    public Tache retirerEcheance(int id) {
        Tache tache = trouverTacheExistante(id);

        if (tache.getEcheance() == null) {
            throw new IllegalStateException(
                    "La tâche " + id + " n'a déjà pas d'échéance.");
        }

        tache.retirerEcheance();

        return tache;
        
    }

    // US-09 : remplace la liste par les tâches rechargées depuis le fichier.
    public void chargerTaches(ArrayList<Tache> tachesChargees) {
        taches.clear();
        taches.addAll(tachesChargees);
        prochainId = 1;
        for (Tache tache : taches) {
            if (tache.getId() >= prochainId) {
                prochainId = tache.getId() + 1;
            }
        }
    }

    public int compterTachesEnRetard(LocalDate aujourdhui) {
        if (aujourdhui == null) {
            throw new IllegalArgumentException("La date du jour est obligatoire.");
        }
        int nombre = 0;
        for (Tache tache : taches) {
            if (tache.estEnRetard(aujourdhui)) {
                nombre++;
            }
        }
        return nombre;
    }


}
