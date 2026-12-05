# INF1763-Mini-projet-1
INF1763 — Techniques et outils professionnels de développement logiciel Projet

# TaskFlow

Application Java en console pour gérer une liste de tâches (INF1763, mini-projets 1 et 2).

Version actuelle : 1.1.0 — [release v1.1.0 avec le JAR exécutable](https://github.com/papito-code/INF1763-Mini-projet-1/releases/tag/v1.1.0)

## Équipe
- Abdramane Moussa Doumbia
- Florian Yann Ollo Hien
- Elafissou Noham Gnanvo
- Ibrahima Kalil Soumaoro
- Dalaké Armel Landry Yoda

## Prérequis
- JDK : openjdk version "25" `java -version`
- Maven n'a pas besoin d'être installé : le Maven Wrapper (`mvnw`) est fourni avec le projet.

## Compiler et exécuter
Depuis la racine du projet :

    ./mvnw clean package
    java -jar target/taskflow-1.1.0.jar

Sous Windows, remplacez `./mvnw` par `mvnw.cmd`.

Lancez toujours l'application depuis la racine du projet : le fichier de données `taches.csv` est créé et lu dans le dossier courant.

## Fonctionnalités
Menu principal :

1. Ajouter une tâche (titre obligatoire, priorité et échéance facultatives, « annuler » pour revenir au menu)
2. Afficher les tâches
3. Terminer une tâche
4. Modifier la priorité
5. Attribuer une échéance
6. Modifier une échéance
7. Retirer une échéance
8. Sauvegarder
9. Quitter
10. Exporter vers Excel

Chaque tâche a : un identifiant (attribué automatiquement), un titre, une priorité (Basse, Normale ou Élevée), une échéance facultative (AAAA-MM-JJ) et un statut (À faire ou Terminée).

## Exemple d'utilisation
1. Démarrer l'application : « Aucun fichier de données trouvé… », liste vide.
2. Choix `1` : titre « Vérifier la sauvegarde du serveur », priorité `3`, échéance `2026-12-01` → identifiant 1.
3. Choix `1` : titre « Mettre à jour le guide utilisateur », Entrée, Entrée → identifiant 2.
4. Choix `2` : les deux tâches s'affichent.
5. Choix `4`, identifiant `2`, priorité `Basse` ; choix `3`, identifiant `1`.
6. Choix `8` : « Sauvegarde réussie : 2 tâche(s) enregistrée(s). »
7. Choix `9`, puis relancer : « Chargement réussi : 2 tâche(s) chargée(s)… ». Les tâches ont les mêmes identifiants.
8. Ajouter une tâche : elle reçoit l'identifiant 3.

## Fichier de données
- **Emplacement :** `taches.csv`, dans le dossier depuis lequel l'application est lancée, aussi bien avec `java -cp` qu'avec `java -jar`. Le fichier est lu au démarrage et écrit à la sauvegarde dans ce dossier : lancer l'application depuis un autre dossier utilise donc un autre fichier. Il est ignoré par Git (`.gitignore`).
- **Écrasement :** chaque sauvegarde remplace le contenu précédent du fichier.
- **Format :** texte UTF-8, une tâche par ligne, 5 colonnes séparées par `;`, sans en-tête : `identifiant;titre;priorité;échéance;statut`
- **Tâche sans échéance :** la colonne de l'échéance est vide.
- **Exemple :** `1;Vérifier la sauvegarde;Élevée;2026-12-01;Terminée`
- **Compatibilité :** les fichiers créés par la version 1.0.0 se rechargent sans conversion (scénario 13 de `docs/verification.md`).

Les titres peuvent contenir des points-virgules (AN-01). Au rechargement, la première colonne donne l’identifiant, les trois dernières donnent la priorité, l’échéance et le statut, et les champs intermédiaires forment le titre.

## Sauvegarde et rechargement
- La sauvegarde est explicite : choix `8`. Rien n'est écrit tant que vous ne la lancez pas.
- Si l'écriture échoue (fichier en lecture seule, par exemple), l'application affiche un message d'échec et n'annonce pas de réussite.
- Au démarrage, si `taches.csv` existe, les tâches sont rechargées automatiquement avec leurs identifiants. Une nouvelle tâche reçoit un identifiant supérieur au plus grand identifiant chargé.
- Si le fichier n'existe pas, l'application démarre avec une liste vide. Le fichier n'est créé qu'à la première sauvegarde.
- Si le fichier est illisible ou mal formé, l'application affiche la cause (avec le numéro de ligne) et s'arrête sans modifier le fichier.

## Export Excel
- **Commande :** choix `10` du menu.
- **Fichier produit :** le nom est demandé (`taches.xlsx` avec Entrée ; `.xlsx` est ajouté s'il manque), relatif au dossier d'où TaskFlow est lancé. Un fichier existant du même nom est remplacé.
- **Liste vide :** le classeur contient seulement la ligne d'en-tête.
- **Échec :** un message s'affiche et l'erreur est journalisée.
- **Contenu :** une ligne d'en-tête (Identifiant, Titre, Priorité, Échéance, Statut), puis une ligne par tâche. Une tâche sans échéance a une cellule « Échéance » vide.
- **Bibliothèque :** Apache POI (`org.apache.poi:poi-ooxml`).

## Journal
L'application écrit son journal dans `logs/taskflow.log`, dans le dossier d'où elle est lancée. Rien du journal ne s'affiche dans la console. Il contient les identifiants des tâches, pas leur contenu.

## Limites connues
- Les modifications non sauvegardées sont perdues à la fermeture, sans avertissement.
- L'export remplace sans avertissement un fichier existant du même nom.

## Documentation
- Construction Maven : `docs/build.md`
- Organisation de l'équipe : `docs/organisation.md`
- Scénarios de vérification : `docs/verification.md`

Les données utilisées dans les exemples sont fictives.