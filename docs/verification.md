# Vérification de TaskFlow

Ce document liste les scénarios de vérification de TaskFlow et le résultat de leur exécution sur la branche `main`. Les essais ont été faits le 2026-10-23, au commit `d581d3c`, avec le JDK suivant :

    $ java -version
    openjdk version "25.0.4-ea" 2026-07-21
    OpenJDK Runtime Environment (build 25.0.4-ea+4-1-Debian)
    OpenJDK 64-Bit Server VM (build 25.0.4-ea+4-1-Debian, mixed mode, sharing)

Compilation et lancement, depuis la racine du projet :

    javac -d out src/*.java
    java -cp out Main

Les entrées ont été envoyées au programme par redirection de l'entrée standard, dans un dossier temporaire situé hors du dépôt. Toutes les données de test sont fictives.

Après chaque scénario exécuté, l'état des tâches a été contrôlé avec l'option 2 (Afficher les tâches).

## Scénarios

| N° | Scénario | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | Liste vide | Aucune tâche, choix Afficher | Message explicite indiquant qu'aucune tâche n'est présente | « Aucune tâche crée pour l'instant » | Conforme |
| 2 | Ajout valide | Titre « Vérifier la sauvegarde du serveur », priorité et échéance omises (Entrée) | Identifiant attribué, priorité Normale, sans échéance, statut À faire, message de confirmation avec l'identifiant | « Tâche ajoutée avec succès. » puis Identifiant 1, Priorité Normale, Échéance Aucune, Statut À faire | Conforme |
| 3 | Titre invalide | Titre vide, puis titre composé de trois espaces, puis « annuler » | Refusé avec un message, aucune tâche ajoutée | « Erreur : le titre est obligatoire. » pour chacune des deux saisies, le titre est redemandé ; « annuler » ramène au menu. L'affichage répond ensuite « Aucune tâche crée pour l'instant » | Conforme |
| 4 | Liste de plusieurs tâches | « Tâche test A » (Élevée, échéance 2026-11-30) et « Tâche test B » (Normale, sans échéance), choix Afficher | Toutes affichées avec identifiant, titre, priorité, échéance ou absence d'échéance, statut | Les deux tâches sont affichées : « Tâche 1 », titre, « Priorite : Élevée », « Date d'échéance : 2026-11-30 », « Statut : À faire », puis « Tâche 2 » avec « Date d'échéance : Aucune » | Conforme |
| 5 | Tâche terminée | Tâches 1 et 2 (« Tâche test A », « Tâche test B »), terminer la tâche 1 deux fois | Seul le statut de cette tâche change ; la seconde tentative est signalée sans modification | 1re tentative : « La tâche 1 (« Tâche test A ») est maintenant terminée. Statut : À faire -> Terminée. » 2e tentative : « La tâche 1 est déjà terminée. Aucune modification n'est nécessaire. » L'affichage montre la tâche 1 en Terminée avec titre, priorité, échéance et identifiant inchangés, et la tâche 2 inchangée | Conforme |
| 6 | Identifiant inconnu | Identifiant 99 pour terminer, modifier la priorité et gérer l'échéance | Message clair, données existantes conservées | Terminer et modifier la priorité : « Aucune tâche avec l'identifiant 99. » ; l'affichage montre la tâche 1 inchangée. Pour la priorité, le message arrive après la saisie de la nouvelle priorité. Gestion de l'échéance : non exécuté, fonctionnalité pas encore livrée | Conforme pour terminer et priorité ; À exécuter pour l'échéance |
| 7 | Priorité | Tâche 1 en Normale, puis Basse, Normale, Élevée, puis « urgente » (option 4) | Valeurs autorisées acceptées ; valeur invalide refusée sans modifier la priorité actuelle | Basse, Normale et Élevée sont acceptées, mais sans aucun message de confirmation : le menu revient directement. « urgente » : « Priorité invalide. Choisissez Basse, Normale ou Élevée. » L'affichage montre ensuite la priorité Élevée | Conforme |
| 8 | Échéance | Attribuer 2026-10-08, la modifier, la retirer ; essayer « 10/08/2026 » et « 2026-02-30 » | Ajout, modification et retrait fonctionnent ; format incorrect et date impossible refusés, échéance existante inchangée | À la création de la tâche seulement : « 10/08/2026 » et « 2026-02-30 » refusées avec « Erreur : date invalide. Utilisez le format AAAA-MM-JJ avec une date qui existe. » ; 2026-10-08 acceptée avec l'avertissement « cette date d'échéance est déjà passée » et la tâche est créée avec cette échéance. Modification et retrait de l'échéance sur une tâche existante : non exécuté, fonctionnalité pas encore livrée | À exécuter |
| 9 | Sauvegarde et redémarrage | Deux tâches (une terminée, une sans échéance), sauvegarder, quitter, relancer | Mêmes identifiants, informations, statuts, et échéance absente conservée | « Tâche test A » (Élevée, échéance 2026-11-30, terminée) et « Tâche test B » (Normale, sans échéance) : « Sauvegarde réussie : 2 tâche(s) enregistrée(s). » Le fichier contient `1;Tâche test A;Élevée;2026-11-30;Terminée` et `2;Tâche test B;Normale;;À faire`. Au relancement : « Chargement réussi : 2 tâche(s) chargée(s) depuis taches.csv. » avant le menu ; l'affichage montre la tâche 1 (Élevée, 2026-11-30, Terminée) et la tâche 2 (Normale, « Date d'échéance : Aucune », À faire) avec les mêmes titres. L'empreinte sha256 du fichier est identique avant et après le chargement | Conforme |
| 10 | Ajout après rechargement | Ajouter une tâche après le redémarrage du scénario 9 | Identifiant distinct de ceux déjà chargés | « Tâche test C » ajoutée après le rechargement des tâches 1 et 2 : « Identifiant : 3 » ; l'affichage montre les tâches 1, 2 et 3. Essais complémentaires : avec un fichier écrit à la main contenant les identifiants 1 et 5, la nouvelle tâche reçoit l'identifiant 6 ; avec un fichier vide, « Chargement réussi : 0 tâche(s) chargée(s) depuis taches.csv. » et la nouvelle tâche reçoit l'identifiant 1 | Conforme |
| 11 | Fichier absent ou mal formé | Démarrer sans fichier ; démarrer avec un fichier de données mal formé | Liste vide dans le premier cas ; message et démarrage interrompu sans modifier le fichier dans le second | Sans fichier : « Aucun fichier de données trouvé (taches.csv). Démarrage avec une liste vide. » avant le menu, aucune erreur ; taches.csv n'existe toujours pas après avoir quitté, il n'est créé qu'au choix Sauvegarder ; au relancement avec le fichier présent, aucun message d'absence. Fichier mal formé : non exécuté, fonctionnalité pas encore livrée | Conforme pour le démarrage sans fichier ; À exécuter pour le fichier mal formé |
| 12 | Échec d'écriture | Sauvegarder alors que le fichier est en lecture seule | Échec signalé, aucun message de réussite | Non exécuté : fonctionnalité pas encore livrée | À exécuter |

## Scénario 1 : Liste vide

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 1.1 | Aucun `taches.csv`, démarrer, option 2 | Message de démarrage « Aucun fichier de données trouvé… », puis message explicite indiquant qu'aucune tâche n'existe | Message de démarrage affiché, puis message indiquant qu'aucune tâche n'existe | Conforme |

## Scénario 2 : Ajout valide

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 2.1 | Titre « Vérifier la sauvegarde du serveur », Entrée, Entrée | « Tâche ajoutée avec succès. », identifiant 1, priorité Normale, échéance Aucune, statut À faire | Message de succès, identifiant 1, Normale, Aucune, À faire | Conforme |
| 2.2 | Titre « Mettre à jour le guide utilisateur », priorité `3`, échéance `2026-12-01` | Identifiant 2, priorité Élevée, échéance 2026-12-01, statut À faire | Identifiant 2, Élevée, 2026-12-01, À faire | Conforme |
| 2.3 | Titre « Vérifier la sauvegarde du serveur » (titre déjà utilisé) | Tâche créée avec un identifiant distinct (3) | Tâche créée avec l'identifiant 3 | Conforme |

## Scénario 3 : Titre invalide

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 3.1 | Titre vide (Entrée) | « Erreur : le titre est obligatoire. », titre redemandé | Message d'erreur affiché, titre redemandé | Conforme |
| 3.2 | Titre composé de trois espaces | Même refus, titre redemandé | Même message d'erreur, titre redemandé | Conforme |
| 3.3 | Titre `annuler` | « Ajout annulé. », retour au menu | « Ajout annulé. », retour au menu | Conforme |
| 3.4 | Option 2 après 3.1 à 3.3 | Aucune tâche invalide ajoutée | Aucune nouvelle tâche dans la liste | Conforme |

## Scénario 4 : Liste de plusieurs tâches

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 4.1 | « Tâche A » (Élevée, 2026-11-30), « Tâche B » (Normale, sans échéance), « Tâche B » (Basse), puis option 2 | Trois tâches affichées avec identifiant, titre, priorité, échéance ou « Aucune », statut ; les deux « Tâche B » distinguées par l'identifiant | Trois tâches affichées avec tous leurs champs, identifiants 1, 2 et 3, « Aucune » pour les tâches sans échéance | Conforme |

## Scénario 5 : Tâche terminée

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 5.1 | Tâches 1 et 2 existantes, option 3, identifiant 1 | Confirmation ; l'option 2 montre la tâche 1 « Terminée », ses autres champs et la tâche 2 inchangés | Confirmation affichée ; tâche 1 Terminée, reste inchangé | Conforme |
| 5.2 | Option 3, identifiant 1 une seconde fois | « La tâche 1 est déjà terminée. Aucune modification n'est nécessaire. » | Message affiché, aucune modification | Conforme |

## Scénario 6 : Identifiant inconnu

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 6.1 | Options 3, 4, 5, 6 et 7 avec l'identifiant 99 | Message indiquant qu'aucune tâche n'a cet identifiant | Message d'erreur affiché dans chaque cas | Conforme |
| 6.2 | Option 2 après 6.1 | Toutes les données existantes conservées | Tâches inchangées | Conforme |

## Scénario 7 : Priorité

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 7.1 | Option 4, id `1`, `Basse` | Priorité modifiée, message de succès | Priorité modifiée, message de succès | Conforme |
| 7.2 | id `1`, `ÉLEVÉE` | Accepté (casse et accents ignorés), devient « Élevée » | Accepté, devient « Élevée » | Conforme |
| 7.3 | id `1`, `elevee` | Accepté, devient « Élevée » | Accepté | Conforme |
| 7.4 | id `1`, `Normale` | Accepté, devient « Normale » | Accepté | Conforme |
| 7.5 | id `1`, `urgente` | « Priorité invalide. Choisissez Basse, Normale ou Élevée. », priorité inchangée | Message affiché, priorité inchangée | Conforme |
| 7.6 | id `1`, priorité identique à l'actuelle | Message « a déjà la priorité… », aucune modification | Message affiché | Conforme |
| 7.7 | id `0`, `-3`, `abc` ou vide | « Identifiant invalide : entrez un nombre entier positif. » | Message affiché dans chaque cas | Conforme |

## Scénario 8 : Échéance

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 8.1 | Option 5, id 1 (sans échéance), `2026-12-15` | Échéance attribuée | Échéance attribuée | Conforme |
| 8.2 | Option 5, id 2 (a déjà une échéance) | Refusé, renvoi vers l'option 6 | Refusé avec renvoi vers l'option 6 | Conforme |
| 8.3 | Option 5, `10/08/2026` puis `2026-02-30` | Refusés avec « Erreur : date invalide… », date redemandée | Refusés, date redemandée | Conforme |
| 8.4 | Option 5, `2026-10-08` (date passée) | Avertissement « déjà passée », échéance quand même attribuée | Avertissement affiché, échéance attribuée | Conforme |
| 8.5 | Option 6, id 2, `2027-01-10` | Échéance modifiée | Échéance modifiée | Conforme |
| 8.6 | Option 6, id 2, `2026-02-30` | Refusée, échéance existante inchangée | Refusée, échéance inchangée | Conforme |
| 8.7 | Option 7, id 2 | Échéance retirée, affichée « Aucune » | Échéance retirée, « Aucune » à l'affichage | Conforme |
| 8.8 | Option 7 sur une tâche sans échéance | Signalé, aucune modification | Message affiché, aucune modification | Conforme |

## Scénario 9 : Sauvegarde et redémarrage

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 9.1 | « Tâche A » (Élevée, 2026-11-30, terminée) et « Tâche B » (Normale, sans échéance), option 8 | « Sauvegarde réussie : 2 tâche(s) enregistrée(s). » ; fichier `1;Tâche A;Élevée;2026-11-30;Terminée` et `2;Tâche B;Normale;;À faire` | Message de réussite ; contenu du fichier conforme | Conforme |
| 9.2 | Option 9, relancer, option 2 | « Chargement réussi : 2 tâche(s) chargée(s) depuis taches.csv. » ; mêmes identifiants, titres, priorités, échéances (absente conservée), statuts ; fichier inchangé | Chargement réussi, mêmes données, empreinte identique | Conforme |

## Scénario 10 : Ajout après rechargement

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 10.1 | Après 9.2, ajouter « Tâche C » | Identifiant 3, distinct de 1 et 2 | Identifiant 3 | Conforme |
| 10.2 | Fichier écrit à la main avec les identifiants 1 et 5, ajouter une tâche | Identifiant 6 | Identifiant 6 | Conforme |
| 10.3 | Fichier vide, ajouter une tâche | « Chargement réussi : 0 tâche(s)… », identifiant 1 | Message affiché, identifiant 1 | Conforme |

## Scénario 11 : Fichier absent ou mal formé

| # | Contenu de `taches.csv` | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 11.0 | Fichier absent | « Aucun fichier de données trouvé (taches.csv). Démarrage avec une liste vide. », fichier non créé avant une sauvegarde | Message affiché, fichier non créé | Conforme |
| 11.1 | Deux lignes avec l'identifiant 1 | « ligne 2, identifiant en double (1) », arrêt, fichier inchangé | « Impossible de charger taches.csv : ligne 2, identifiant en double (1). Le fichier n'a pas été modifié. Arrêt de l'application. » | Conforme |
| 11.2 | `1; ;Basse;;À faire` | « ligne 1, titre vide », arrêt, fichier inchangé | « ligne 1, titre vide. Le fichier n'a pas été modifié. Arrêt de l'application. » | Conforme |
| 11.3 | `1;Test;Basse;À faire` | « ligne 1, 5 colonnes attendues au lieu de 4 », arrêt, fichier inchangé | Message attendu affiché, arrêt, fichier inchangé | Conforme |
| 11.4 | `1;Test;urgente;;À faire` | « ligne 1, priorité invalide », arrêt, fichier inchangé | Message attendu affiché, arrêt, fichier inchangé | Conforme |
| 11.5 | `1;Test;Basse;2026-02-30;À faire` | « ligne 1, échéance invalide », arrêt, fichier inchangé | Message attendu affiché, arrêt, fichier inchangé | Conforme |
| 11.6 | `1;Test;Basse;;Fini` | « ligne 1, statut invalide », arrêt, fichier inchangé | Message attendu affiché, arrêt, fichier inchangé | Conforme |
| 11.7 | `abc;Test;Basse;;À faire` | « ligne 1, identifiant invalide », arrêt, fichier inchangé | Message attendu affiché, arrêt, fichier inchangé | Conforme |
| 11.8 | `1;Test;Basse;;À faire` | « Chargement réussi : 1 tâche(s) chargée(s) depuis taches.csv. » | Message affiché | Conforme |

## Scénario 12 : Échec d'écriture

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 12.1 | Sauvegarder une fois, quitter, `chmod 444 taches.csv`, relancer, ajouter une tâche, option 8 | Message d'échec, aucun « Sauvegarde réussie » | Message d'échec affiché, aucun message de réussite | Conforme |
| 12.2 | `chmod 644 taches.csv`, relancer, ajouter une tâche, option 8 | « Sauvegarde réussie : N tâche(s) enregistrée(s). » | Message de réussite affiché | Conforme |

## Scénario 13 : Données de la version 1.0.0

Essai fait le 2026-12-04, à partir du commit `accfcc7` de `main`. Le fichier `verification/donnees/13-donnees-v1.0.0.csv` a été produit par la version 1.0.0 elle-même (étiquette `v1.0.0`), et non écrit à la main. Il contient quatre tâches : priorités Élevée, Basse et Normale, avec et sans échéance (dates en 2099), une tâche terminée et trois à faire, et des titres accentués. Le scénario `verification/scenarios/13-donnees-v1.0.0.txt` affiche les tâches, sauvegarde sans rien modifier, puis quitte ; sa référence a été produite avec `bash verification/rejouer.sh --references v1.0.0`.

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 13.1 | `13-donnees-v1.0.0.csv` comme `taches.csv`, démarrer, option 2 | « Chargement réussi : 4 tâche(s) chargée(s) depuis taches.csv. » ; les quatre tâches affichées avec identifiant, titre, priorité, échéance ou « Aucune », statut | Chargement réussi ; les quatre tâches affichées avec tous leurs champs, accents compris | Conforme |
| 13.2 | Option 8 sans modification, puis option 9 | Fichier réécrit identique à l'original | Avec la version 1.0.0 : le `taches.csv` réécrit, extrait de la référence, est identique octet pour octet au fichier d'origine (`diff` vide, 219 octets). Avec la version actuelle construite par `./mvnw` : `bash verification/rejouer.sh` donne « 13 scénarios rejoués, 0 avec une différence. » | Conforme |

Conclusion : la version actuelle recharge et réécrit un fichier de données de la version 1.0.0 sans perte, exactement comme la version 1.0.0 elle-même.

## Journal

Essai fait le 2026-12-04, au commit `f0c1071` de la branche `feature/T-15-journalisation`, dans un dossier temporaire hors du dépôt, avec le classpath `target/classes` et `target/dependency/*`. Le journal est écrit dans `logs/taskflow.log`, relatif au dossier de lancement.

| # | Données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| J.1 | Démarrage sans `taches.csv` ; ajout de « Appeler Marie Tremblay » après un titre vide, une priorité `x` et une date `2099-02-30` ; choix de menu `abc` et `42` ; option 3 avec les identifiants `abc`, `0`, `99`, puis `1` ; option 3 avec `1` une seconde fois ; option 4, identifiant `1`, priorité `urgente` ; option 8 ; option 9 | INFO pour le démarrage, le fichier absent, l'ajout, la sauvegarde et l'arrêt ; WARN pour chaque saisie refusée, l'identifiant inconnu et la tâche déjà terminée ; aucun titre ni texte saisi dans le journal | `INFO  Main - Démarrage de TaskFlow`, `INFO  Main - Aucun fichier de données trouvé…`, `WARN  InterfaceConsole - Titre vide refusé…`, `WARN  InterfaceConsole - Date invalide refusée`, `INFO  GestionnaireDeTaches - Tâche 1 ajoutée`, `WARN  InterfaceConsole - Choix de menu non numérique refusé`, `WARN  InterfaceConsole - Identifiant inconnu : 99`, `WARN  GestionnaireDeTaches - Tâche 1 déjà terminée…`, `WARN  GestionnaireDeTaches - Priorité invalide refusée pour la tâche 1`, `INFO  InterfaceConsole - Sauvegarde réussie : 1 tâche(s) enregistrée(s)`, `INFO  Main - Arrêt de TaskFlow`. `grep` ne trouve ni « Marie », ni « Tremblay », ni aucune des saisies | Conforme |
| J.2 | Relancer dans le même dossier | INFO avec le nombre de tâches chargées | `INFO  Main - 1 tâche(s) chargée(s) depuis taches.csv` | Conforme |
| J.3 | `taches.csv` contenant `1;Test;urgente;;À faire` ; puis un `taches.csv` sans droit de lecture (`chmod 000`) | ERROR avec l'exception, et le numéro de ligne pour le fichier mal formé ; arrêt journalisé | `ERROR FichierTaches - Fichier de données taches.csv mal formé à la ligne 1` suivi de `java.lang.IllegalArgumentException: ligne 1, priorité invalide` ; `ERROR FichierTaches - Fichier de données taches.csv illisible` suivi de `java.nio.file.AccessDeniedException: taches.csv` ; puis `INFO  Main - Arrêt de TaskFlow après l'échec du chargement` | Conforme |
| J.4 | `chmod 444 taches.csv`, relancer, ajouter une tâche, option 8 | Message d'échec en console ; ERROR avec l'exception dans le journal | Console : « Échec de la sauvegarde : Impossible d'écrire dans taches.csv (taches.csv)… » ; journal : `ERROR InterfaceConsole - Échec de la sauvegarde de taches.csv` suivi de `java.nio.file.AccessDeniedException: taches.csv` | Conforme |
| J.5 | Sorties console des essais J.1 à J.4 ; `bash verification/rejouer.sh` | Aucune ligne du journal dans la console ; sorties identiques aux références | Aucune ligne de journal ni message de Logback dans la console ; « 12 scénarios rejoués, 0 avec une différence. » | Conforme |

## Vérification d’AN-01 — Titres contenant des points-virgules

Le scénario `14-titre-point-virgule` charge un fichier avec le titre `Courses; pain et lait`, affiche les tâches, ajoute `Appeler; puis écrire` et sauvegarde. Les titres attendus sont présents intégralement à l’affichage et dans le CSV. Avec Java 25, les 14 scénarios rejouables passent sans différence.

Un second essai sauvegarde le titre `;Appeler;; puis écrire;`, quitte l’application, puis relance et affiche la liste. Le titre rechargé est identique, y compris les points-virgules au début, au milieu et à la fin.

## Vérifications du mini-projet 2

Essais du 5 décembre 2026 sur `c37286a`, avec Java 25.0.5.1 (Temurin) sous macOS arm64. Le projet a été construit dans un clone local neuf avec Maven Wrapper et un cache Maven déjà alimenté. Les lancements du JAR ont été faits dans des dossiers temporaires distincts. Le tableau reprend la numérotation de la section 8 de l’énoncé.

| # | Scénario et données | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|
| 1 | Non-régression. Exécuter `bash verification/rejouer.sh` avec les données et les références versionnées. | Les sorties correspondent aux références. | 13 scénarios rejoués, 0 différence. Les références du MP2 incluent l’option d’export ajoutée au menu. Le résultat avant cette évolution figure dans le [filet de sécurité du refactoring](refactoring.md#base-de-référence-et-filet-de-sécurité). Sur `v1.1.0`, 14 scénarios rejoués, 0 différence. | Conforme sur la version livrée. |
| 2 | Données de la v1.0.0. Copier `verification/donnees/13-donnees-v1.0.0.csv` vers `taches.csv`. Lancer le JAR, afficher les tâches (option 2), sauvegarder (8) et quitter (9). | Les quatre tâches se rechargent sans perte et la sauvegarde sans modification reproduit le CSV. | Quatre tâches chargées. Avec le JAR publié, `cmp` confirme que le CSV sauvegardé est identique octet pour octet à l’original. | Conforme. |
| 3 | Construction depuis un clone neuf de `v1.1.0`. Exécuter `./mvnw clean package` avec un cache Maven vide, puis lancer une copie du JAR dans un autre dossier avec `java -jar`. | Le Wrapper construit le projet et le JAR démarre sans classpath externe. | `BUILD SUCCESS`. Le Wrapper télécharge Maven et les dépendances. Le JAR reconstruit affiche le menu et quitte normalement avec l’option 9. | Conforme. |
| 4 | JAR de la release. Télécharger l’artefact de la release GitHub `v1.1.0` et le lancer seul, dans un dossier vide, avec `java -jar taskflow-1.1.0.jar`. | Le menu s’ouvre avec Java seul. | Le JAR téléchargé affiche le menu et quitte normalement avec l’option 9. La sortie d’erreur est vide. Son SHA-256 correspond à celui de l’artefact GitHub. | Conforme. |
| 5 | Export nominal. Charger les quatre tâches du scénario 2, choisir l’option 10 et saisir `rapport`. | `rapport.xlsx` s’ouvre dans Excel ou LibreOffice, avec les cinq en-têtes et les valeurs des quatre tâches. Les échéances absentes restent vides. | `rapport.xlsx` créé. La relecture avec Apache POI a confirmé l’en-tête `Identifiant, Titre, Priorité, Échéance, Statut`, les quatre lignes et leurs valeurs, dont deux échéances vides. L’ouverture du classeur dans Excel a été confirmée par Abdramane. | Conforme. |
| 6 | Liste vide. Lancer le JAR sans `taches.csv`, choisir l’option 10 et appuyer sur Entrée au choix du nom. | `taches.xlsx` contient uniquement l’en-tête et la console annonce zéro tâche exportée. | `taches.xlsx` contient une seule ligne avec les cinq en-têtes, confirmée par relecture Apache POI. La console annonce zéro tâche exportée. | Conforme. |
| 7 | Échec d’export. Choisir l’option 10 et saisir `dossier-test-inexistant/suivi`. | La console affiche l’échec sans annoncer de succès, aucun fichier n’est produit et le journal contient une entrée ERROR sans le chemin saisi. | Message d’échec explicite, aucun fichier ni annonce de succès. Le journal contient `NoSuchFileException`, sans le chemin saisi. | Conforme. |
| 8 | Journal. Utiliser les essais 2, 5 et 7. Essayer aussi un choix de menu non numérique, une tâche déjà terminée, un CSV avec une priorité invalide et une sauvegarde avec `taches.csv` en lecture seule. | Les événements INFO, WARN et ERROR figurent dans `logs/taskflow.log` sans les titres ni les chemins de test. Les messages du journal restent hors de la console. | Le journal contient le démarrage et l’arrêt, le chargement, la sauvegarde et l’export réussis, les saisies refusées, la tâche déjà terminée, le CSV mal formé et les échecs d’écriture. Les titres et chemins témoins contrôlés sont absents du journal. La console garde les messages destinés à l’utilisateur. Les essais historiques détaillés figurent dans [Journal](#journal). | Conforme pour les cas rejoués. |
| 9 | Message Log4j. Capturer la sortie standard et la sortie d’erreur du JAR lors des exports des scénarios 5 à 7. | Aucun message Log4j pendant l’export. | Les sorties d’erreur des trois exports sont vides. Aucun message Log4j, et les résultats attendus de l’export restent visibles en console. | Conforme. |

### Reproductibilité de la version publiée (T-19)

Essai du 5 décembre 2026 sous macOS arm64, avec Temurin 25.0.5.1. L’étiquette annotée `v1.1.0` pointe sur le commit `9d1fafd44466a9f78cb37944cbf0937793a4627b`.

1. Cloner le dépôt avec `git clone --branch v1.1.0 --single-branch https://github.com/papito-code/INF1763-Mini-projet-1.git`. Dans le clone neuf, lancer `./mvnw clean package` avec des caches Wrapper et Maven vides. Copier le JAR reconstruit dans un dossier vide et le lancer avec `java -jar taskflow-1.1.0.jar`. Le menu apparaît et l’option 9 quitte normalement.
2. Dans le clone, lancer `bash verification/rejouer.sh`. Résultat observé : **14 scénarios rejoués, aucune différence**.
3. Télécharger `taskflow-1.1.0.jar` depuis la [release GitHub v1.1.0](https://github.com/papito-code/INF1763-Mini-projet-1/releases/tag/v1.1.0). Son SHA-256 est `7fdf53c6bb8ab96f095dc44f9f244f4606b167393971bbb2f6063000bdc5a8ce`. Le lancer dans un autre dossier vide, avec Java seul et sans classpath externe. Le menu apparaît, l’option 9 quitte normalement et la sortie d’erreur est vide.
4. Avec le JAR téléchargé, recharger les quatre tâches de la v1.0.0 et sauvegarder. Le CSV reste identique octet pour octet. L’export produit `rapport.xlsx` avec quatre tâches. Un export vers un dossier inexistant affiche un échec et journalise le type d’exception sans le chemin saisi. Aucun message Log4j n’apparaît.

## Vérification d’AN-02 — Identifiants non consécutifs

| Données | Résultat attendu | Résultat observé | Conclusion |
| --- | --- | --- | --- |
| Créer un `taches.csv` avec deux tâches, d’identifiants 3 et 1 dans cet ordre. À l’option 3, saisir d’abord 2, puis 3. Sur la tâche 3, modifier la priorité, attribuer, modifier puis retirer l’échéance (options 4 à 7), puis sauvegarder (option 8). | L’identifiant 2 est refusé avec un message explicite. La tâche 3 est accessible dans les cinq options, et la tâche 1 reste intacte. | Avec Java 25, le refus de 2 est affiché et journalisé. Le CSV final contient la tâche 3 terminée, de priorité élevée et sans échéance, ainsi que la tâche 1 intacte. Les 13 scénarios rejouables passent sans différence. | Conforme. |

## Anomalies connues
- Les modifications non sauvegardées sont perdues à la fermeture, sans avertissement.
