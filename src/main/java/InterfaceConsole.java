import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.nio.file.InvalidPathException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InterfaceConsole {

    private static final Logger LOG = LoggerFactory.getLogger(InterfaceConsole.class);

    private static final int AJOUTER_TACHE = 1;
    private static final int AFFICHER_TACHES = 2;
    private static final int TERMINER_TACHE = 3;
    private static final int MODIFIER_PRIORITE = 4;
    private static final int ATTRIBUER_ECHEANCE = 5;
    private static final int MODIFIER_ECHEANCE = 6;
    private static final int RETIRER_ECHEANCE = 7;
    private static final int SAUVEGARDER = 8;
    private static final int QUITTER = 9;
    private static final int EXPORTER_EXCEL = 10;
    private static final int ENVOYER_RESUME = 11;

    private final Scanner scanner;
    private final GestionnaireDeTaches gestionnaire;
    private final FichierTaches fichier;
    private final Path dossierExports;
    private final String rapportsUrl;
    private final String rapportsCle;
    private final ExportExcel exportExcel = new ExportExcel();

    public InterfaceConsole(Scanner scanner, GestionnaireDeTaches gestionnaire, FichierTaches fichier) {
        this(scanner, gestionnaire, fichier, Path.of("."));
    }

    public InterfaceConsole(Scanner scanner, GestionnaireDeTaches gestionnaire,
                            FichierTaches fichier, Path dossierExports) {
        this(scanner, gestionnaire, fichier, dossierExports, null, null);
    }

    public InterfaceConsole(Scanner scanner, GestionnaireDeTaches gestionnaire, FichierTaches fichier,
                            Path dossierExports, String rapportsUrl, String rapportsCle) {
        this.scanner = scanner;
        this.gestionnaire = gestionnaire;
        this.fichier = fichier;
        this.dossierExports = dossierExports;
        this.rapportsUrl = rapportsUrl;
        this.rapportsCle = rapportsCle;
    }


    public void demarrer() {
        while (true) {
            System.out.print(
                    "\n" + AJOUTER_TACHE + ". Ajouter une tâche "
                    + "\n" + AFFICHER_TACHES + ". Afficher les tâches "
                    + "\n" + TERMINER_TACHE + ". Terminer une tâche "
                    + "\n" + MODIFIER_PRIORITE + ". Modifier la priorité "
                    + "\n" + ATTRIBUER_ECHEANCE + ". Attribuer une échéance "
                    + "\n" + MODIFIER_ECHEANCE + ". Modifier une échéance "
                    + "\n" + RETIRER_ECHEANCE + ". Retirer une échéance "
                    + "\n" + SAUVEGARDER + ". Sauvergarder "
                    + "\n" + EXPORTER_EXCEL + ". Exporter vers Excel "
                    + "\n" + ENVOYER_RESUME + ". Envoyer le résumé "
                    + "\n" + QUITTER + ". Quitter "
                    + "\n\nChoix : ");
            String saisiechoixMenu = scanner.nextLine();
            int choix;
            try {
                choix = Integer.parseInt(saisiechoixMenu);

            } catch (NumberFormatException e) {
                LOG.warn("Choix de menu non numérique refusé");
                System.out.println("Veuillez choisir un numéro de la liste merci.");

                continue;
            }

            if (choix == AJOUTER_TACHE) {
                ajouterTache();

            } else if (choix == AFFICHER_TACHES) {
                afficherTaches(gestionnaire.getTaches());

            } else if (choix == TERMINER_TACHE) {
                terminerTache();

            } else if (choix == MODIFIER_PRIORITE) {
                modifierPriorite();

            } else if (choix == ATTRIBUER_ECHEANCE) {
                attribuerEcheance();

            } else if (choix == MODIFIER_ECHEANCE) {
                modifierEcheance();

            } else if (choix == RETIRER_ECHEANCE) {
                retirerEcheance();

            } else if (choix == SAUVEGARDER) {
                sauvegarder();

            } else if (choix == EXPORTER_EXCEL) {
                exporterExcel();

            } else if (choix == ENVOYER_RESUME) {
                envoyerResume();

            } else if (choix == QUITTER) {
                System.out.println();
                System.out.println("Au revoir !");
                break;

            } else {
                LOG.warn("Choix de menu hors de la liste refusé");
                System.out.println("Veuillez choisir un numéro de la liste merci.");
            }
        }
    }

    private void ajouterTache() {
        System.out.println();


        boolean annulation = false;

        String titre = "";
        while (titre.isEmpty()) {
            System.out.print("Titre : ");
            titre = scanner.nextLine().trim();
            if (titre.equalsIgnoreCase("annuler")) {
                System.out.println("Ajout annulé.");
                annulation = true;
                break;

            }
            if (titre.isEmpty()) {
                LOG.warn("Titre vide refusé à l'ajout d'une tâche");
                System.out.println("Erreur : le titre est obligatoire.");
            }
        }

        if (!annulation){
            String priorite = null;
            while (priorite == null) {
                // On accepte le numéro ou le nom : le numéro évite les problèmes
                // d'accents dans la console Windows.
                System.out.print("Priorité (1 = " + Priorite.BASSE + ", 2 = " + Priorite.NORMALE
                        + ", 3 = " + Priorite.ELEVEE + ") [Entrée = " + Priorite.NORMALE + "] : ");
                String saisie = scanner.nextLine().trim();
                if (saisie.equalsIgnoreCase("annuler")) {
                    System.out.println("Ajout annulé.");
                    annulation = true;
                    break;
                }
                if (saisie.isEmpty() || saisie.equals("2") || saisie.equalsIgnoreCase(Priorite.NORMALE)) {
                    priorite = Priorite.NORMALE;
                } else if (saisie.equals("1") || saisie.equalsIgnoreCase(Priorite.BASSE)) {
                    priorite = Priorite.BASSE;
                } else if (saisie.equals("3") || saisie.equalsIgnoreCase(Priorite.ELEVEE) || saisie.equalsIgnoreCase("elevee")) {
                    priorite = Priorite.ELEVEE;
                } else {
                    LOG.warn("Priorité invalide refusée à l'ajout d'une tâche");
                    System.out.println("Erreur : choisissez 1 (" + Priorite.BASSE + "), 2 ("
                            + Priorite.NORMALE + ") ou 3 (" + Priorite.ELEVEE + ").");
                }
            }

            if (!annulation){
                LocalDate echeance = null;
                boolean echeanceValide = false;
                while (!echeanceValide) {
                    System.out.print("Échéance (AAAA-MM-JJ) [Entrée = aucune] : ");
                    String saisie = scanner.nextLine().trim();
                    if (saisie.equalsIgnoreCase("annuler")) {
                        System.out.println("Ajout annulé.");
                        annulation = true;
                        break; 
                    }
                    if (saisie.isEmpty()) {
                        echeanceValide = true;
                    } else {
                        echeance = analyserDate(saisie);
                        if (echeance != null) {
                            echeanceValide = true;
                            // Une date passée est acceptée (la tâche est en retard), mais on prévient
                            // l'utilisateur.
                            if (echeance.isBefore(LocalDate.now())) {
                                System.out.println(
                                        "Attention : cette date d'échéance est déjà passée. La tâche sera quand même créée.");
                            }
                        }
                    }
                }


                if (!annulation){

                    System.out.println();

                    Tache tache = gestionnaire.ajouterTache(titre, priorite, echeance);

                    System.out.println("Tâche ajoutée avec succès.");
                    System.out.println("Identifiant : " + tache.getId());
                    System.out.println("Titre : " + tache.getTitre());
                    System.out.println("Priorité : " + tache.getPriorite());
                    if (tache.getEcheance() == null) {
                        System.out.println("Échéance : Aucune");
                    } else {
                        System.out.println("Échéance : " + tache.getEcheance());
                    }
                    System.out.println("Statut : " + tache.getStatut());
                    System.out.println();
                }
            }
        }
    }

    private void terminerTache() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        if (signalerListeVide(taches)) {
            return;
        }

        int id = lireIdentifiantDeTacheExistante();

        try {
            Tache tache = gestionnaire.terminerTache(id);
            System.out.println("La tâche " + id + " (« " + tache.getTitre()
                    + " ») est maintenant terminée. Statut : " + Statut.A_FAIRE + " -> " + Statut.TERMINEE + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void modifierPriorite() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        if (signalerListeVide(taches)) {
            return;
        }

        int id = lireIdentifiantDeTacheExistante();

        System.out.print("Nouvelle priorité (" + Priorite.BASSE + ", " + Priorite.NORMALE
                + " ou " + Priorite.ELEVEE + ") : ");
        String priorite = scanner.nextLine();
        try {

           if (!gestionnaire.modifierPriorite(id, priorite)) {
                System.out.println("La tâche " + id + " a déjà la priorité "
                        + gestionnaire.trouverParId(id).getPriorite()
                        + ". Aucune modification n'a été faite.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void attribuerEcheance() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        if (signalerListeVide(taches)) {
            return;
        }

        System.out.println();

        int id = lireIdentifiantDeTacheExistante();

        // On refuse avant de demander la date si la tâche a déjà une échéance.
        Tache tache = gestionnaire.trouverParId(id);
        if (tache.getEcheance() != null) {
            System.out.println("La tâche " + id + " a déjà une échéance (" + tache.getEcheance()
                    + "). Utilisez l'option " + MODIFIER_ECHEANCE + " pour la modifier.");
            return;
        }

        LocalDate echeance = null;
        while (echeance == null) {
            System.out.print("Échéance (AAAA-MM-JJ) [Entrée = annuler] : ");
            String saisie = scanner.nextLine().trim();
            if (saisie.isEmpty()) {
                break;
            }
            echeance = analyserDate(saisie);
        }

        if (echeance == null) {
            System.out.println("Attribution annulée. Aucune échéance n'a été attribuée.");
            return;
        }

        if (echeance.isBefore(LocalDate.now())) {
            System.out.println("Attention : cette date d'échéance est déjà passée. Elle sera quand même attribuée.");
        }

        try {
            gestionnaire.attribuerEcheance(id, echeance);
            System.out.println("La tâche " + id + " (« " + tache.getTitre()
                    + " ») a maintenant l'échéance " + echeance + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void modifierEcheance() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        if (signalerListeVide(taches)) {
            return;
        }

        System.out.println();

        int id = lireIdentifiantDeTacheExistante();

        LocalDate echeance = null;
        boolean echeanceValide = false;
        while (!echeanceValide) {
                    System.out.print("Nouvelle Échéance: (AAAA-MM-JJ) [Entrée = aucune] : ");
                    String saisie = scanner.nextLine().trim();
                    if (saisie.isEmpty()) {
                        echeanceValide = true;
                    } else {
                        echeance = analyserDate(saisie);
                        if (echeance != null) {
                            echeanceValide = true;
                            // Une date passée est acceptée (la tâche est en retard), mais on prévient
                            // l'utilisateur.
                            if (echeance.isBefore(LocalDate.now())) {
                                System.out.println(
                                        "\nAttention : cette date d'échéance est déjà passée. L'échéance sera quand même modifier.");
                            }
                        }
                    }
        }

        System.out.println();

        try {
            Tache tache = gestionnaire.modifierEcheance(id, echeance);
            System.out.println("La tâche " + id + " (« " + tache.getTitre()
                    + " ») a maintenant pour nouvelle echeance : " + (tache.getEcheance() == null ? "aucune écheance": tache.getEcheance()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void retirerEcheance() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        if (signalerListeVide(taches)) {
            return;
        }

        int id = lireIdentifiantDeTacheExistante();
        System.out.println();

        try {
            Tache tache = gestionnaire.retirerEcheance(id);
            System.out.println("La tâche " + id + " (« " + tache.getTitre()
                    + " ») est maintenant sans échéance. Échéance : Aucune.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private void sauvegarder() {
        ArrayList<Tache> taches = gestionnaire.getTaches();

        System.out.println();
        try {
            int nombreTaches = fichier.sauvegarder(taches);
            LOG.info("Sauvegarde réussie : {} tâche(s) enregistrée(s)", nombreTaches);
            System.out.println("Sauvegarde réussie : " + nombreTaches + " tâche(s) enregistrée(s).");
        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde de taches.csv", e);
            System.out.println("Échec de la sauvegarde : Impossible d'écrire dans taches.csv ("
                    + e.getMessage() + "). Vos données n'ont pas été sauvegardées.");
        }
    }

    // US-15 et US-16 : exporte les tâches dans un classeur Excel.
    private void exporterExcel() {
        System.out.println();
        System.out.print("Nom du fichier [Entrée = " + ExportExcel.NOM_PAR_DEFAUT + "] : ");
        String nom = NomExport.completer(scanner.nextLine());

        try {
            Path cheminExport = dossierExports.resolve(nom);
            int nombreTaches = exportExcel.exporter(gestionnaire.getTaches(), cheminExport);
            LOG.info("Export Excel réussi : {} tâche(s) exportée(s)", nombreTaches);
            System.out.println("Export réussi : " + nombreTaches + " tâche(s) exportée(s) dans " + nom + ".");
        } catch (IOException | InvalidPathException e) {
            // Le message de l'exception contient le chemin saisi : on journalise le type et la pile seulement.
            Exception sansChemin = new IOException(e.getClass().getName());
            sansChemin.setStackTrace(e.getStackTrace());
            LOG.error("Échec de l'export Excel", sansChemin);
            System.out.println("Échec de l'export vers " + nom
                    + ". Vérifiez que le dossier existe et que le fichier n'est pas ouvert dans Excel.");
        }
    }

    private void envoyerResume() {
        ResumeTaches resume = ResumeTaches.calculer(gestionnaire, LocalDate.now());

        System.out.println();
        System.out.println("=== Résumé des tâches ===");
        System.out.println(Statut.A_FAIRE + " : " + resume.nombreAFaire());
        System.out.println("Terminées : " + resume.nombreTerminees());
        System.out.println("En retard : " + resume.nombreEnRetard());
        System.out.println();
        System.out.println("Service : " + rapportsUrl);
        System.out.println("Clé : " + MasqueCle.masquer(rapportsCle));
        System.out.println("Envoi simulé avec succès.");
        LOG.info("Résumé envoyé (simulation) : {} à faire, {} terminée(s), {} en retard",
                resume.nombreAFaire(), resume.nombreTerminees(), resume.nombreEnRetard());
    }

    private void afficherTaches(ArrayList<Tache> taches) {
        System.out.println();
        if (taches.isEmpty()) {
            System.out.println("Aucune tâche crée pour l'instant");
            return;
        }

        for (Tache tache : taches) {
            LocalDate echeance = tache.getEcheance();
            System.out.println("Tâche " + tache.getId() + " : "
                    + "\nTitre : " + tache.getTitre()
                    + "\nPriorite : " + tache.getPriorite()
                    + "\nDate d'échéance : " + (echeance == null ? "Aucune" : echeance)
                    + "\nStatut : " + tache.getStatut());
            System.out.println();
        }
    }

    private boolean signalerListeVide(ArrayList<Tache> taches) {
        if (taches.isEmpty()) {
            System.out.println("\nAucune tâche crée pour l'instant");
            return true;
        }
        return false;
    }

    private int lireIdentifiantDeTacheExistante() {
        while (true) {
            System.out.print("Identifiant de la tâche : ");
            int id;
            try {
                id = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                LOG.warn("Identifiant non numérique refusé");
                System.out.println("Identifiant invalide : entrez un nombre entier positif.");
                continue;
            }
            if (id <= 0) {
                LOG.warn("Identifiant négatif ou nul refusé");
                System.out.println("Identifiant invalide : entrez un nombre entier positif.");
                continue;
            }
            if (gestionnaire.trouverParId(id) == null) {
                LOG.warn("Identifiant inconnu : {}", id);
                System.out.println("\nAcune tâche avec l'identifiant " + id + " Réesayez :");
                System.out.println();
                continue;
            }
            return id;
        }
    }

    // Renvoie la date saisie au format AAAA-MM-JJ, ou null après avoir signalé qu'elle est invalide.
    private LocalDate analyserDate(String saisie) {
        try {
            return LocalDate.parse(saisie);
        } catch (DateTimeParseException e) {
            LOG.warn("Date invalide refusée");
            System.out.println("Erreur : date invalide. Utilisez le format AAAA-MM-JJ avec une date qui existe.");
            return null;
        }
    }
}
