# INF1763-Mini-projet-1
INF1763 — Techniques et outils professionnels de développement logiciel Projet

# TaskFlow

Application Java en console pour gérer une liste de tâches (INF1763, mini-projets 1 à 3).

Version actuelle : **1.2.0**

**Documentation complète : [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx)** — construction, tests, configuration, Docker, intégration et livraison continues, retour arrière.

Image Docker publiée : `ghcr.io/papito-code/taskflow` (page du paquet : https://github.com/papito-code/INF1763-Mini-projet-1/pkgs/container/taskflow)

## Nouveautés de la version 1.2.0
- **Tests automatisés** : JUnit 5 et couverture de code avec JaCoCo.
- **Configuration par environnement** : `dev`, `test` et `prod`, sans modifier le code ni recompiler.
- **Résumé des tâches** envoyé au service de rapports (envoi simulé, clé d'accès masquée).
- **Image Docker** : TaskFlow s'installe de la même façon partout.
- **Pipeline GitHub Actions** : chaque pull request est construite et testée ; chaque fusion sur `main` publie une image sur le GitHub Container Registry.

## Équipe
- Abdramane Moussa Doumbia
- Florian Yann Ollo Hien
- Elafissou Noham Gnanvo
- Ibrahima Kalil Soumaoro
- Dalaké Armel Landry Yoda

## Prérequis
- JDK : openjdk version "25" `java -version`
- Maven n'a pas besoin d'être installé : le Maven Wrapper (`mvnw`) est fourni avec le projet.
- Docker Desktop, pour lancer TaskFlow dans un conteneur.

## Configurer la clé du service de rapports
TaskFlow refuse de démarrer sans la clé `RAPPORTS_CLE`. Depuis la racine du projet :

    cp .env.example .env

Ouvrez `.env` et remplissez `RAPPORTS_CLE` avec la valeur de test fournie par l'équipe. Le fichier `.env` est ignoré par Git : la clé n'est jamais versionnée.

## Compiler, tester et exécuter
Depuis la racine du projet, dans Git Bash :

    ./mvnw clean verify
    set -a; source .env; set +a
    java -jar target/taskflow-*.jar

- `./mvnw clean verify` compile, lance les tests et produit le rapport de couverture `target/site/jacoco/index.html`.
- `set -a; source .env; set +a` charge les variables du fichier `.env` dans le terminal.
- `target/taskflow-*.jar` désigne le JAR exécutable, quelle que soit la version construite.

Sous Windows sans Git Bash, remplacez `./mvnw` par `mvnw.cmd`.

## Choisir l'environnement
L'environnement est choisi par la variable `APP_ENV` : `dev` (par défaut), `test` ou `prod`. Le même JAR sert dans tous les environnements :

    APP_ENV=prod java -jar target/taskflow-*.jar

Ordre de priorité, du plus fort au plus faible : paramètre `-D`, variable d'environnement, fichier `application-<env>.properties`, fichier `application.properties`. Si `RAPPORTS_CLE` manque ou si `APP_ENV` est inconnu, TaskFlow s'arrête au démarrage avec un message qui nomme la variable à définir.

## Lancer avec Docker
Depuis la racine du projet, après `./mvnw clean package` :

    docker build -t taskflow:1.2.0 .
    docker run -it --rm --env-file .env taskflow:1.2.0

Avec cette commande, les tâches sont perdues à la suppression du conteneur (`--rm`). Pour les conserver d'un lancement à l'autre, montez un volume nommé et placez-y le fichier de données :

    docker run -it --rm --env-file .env -e TASKFLOW_DONNEES=/donnees/taches.csv -v taskflow-donnees:/donnees taskflow:1.2.0

Pour utiliser Docker Compose, récupérer les exports Excel sur le poste, ou installer une version publiée et revenir à la précédente : voir la documentation Word (sections 6 et 8).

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
11. Envoyer le résumé

Chaque tâche a : un identifiant (attribué automatiquement), un titre, une priorité (Basse, Normale ou Élevée), une échéance facultative (AAAA-MM-JJ) et un statut (À faire ou Terminée). Une tâche est en retard si son échéance est passée et qu'elle n'est pas terminée.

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
- **Emplacement :** par défaut `taches.csv`, dans le dossier depuis lequel l'application est lancée. Il se change avec la variable `TASKFLOW_DONNEES` (dans Docker, elle pointe dans le volume des données). Il est ignoré par Git (`.gitignore`).
- **Écrasement :** chaque sauvegarde remplace le contenu précédent du fichier.
- **Format :** texte UTF-8, une tâche par ligne, 5 colonnes séparées par `;`, sans en-tête : `identifiant;titre;priorité;échéance;statut`
- **Tâche sans échéance :** la colonne de l'échéance est vide.
- **Exemple :** `1;Vérifier la sauvegarde;Élevée;2026-12-01;Terminée`
- **Compatibilité :** les fichiers créés par les versions 1.0.0 et 1.1.0 se rechargent sans conversion (scénario 13 de `docs/verification.md`).

Les titres peuvent contenir des points-virgules (AN-01). Au rechargement, la première colonne donne l’identifiant, les trois dernières donnent la priorité, l’échéance et le statut, et les champs intermédiaires forment le titre.

## Sauvegarde et rechargement
- La sauvegarde est explicite : choix `8`. Rien n'est écrit tant que vous ne la lancez pas.
- Si l'écriture échoue (fichier en lecture seule, par exemple), l'application affiche un message d'échec et n'annonce pas de réussite.
- Au démarrage, si le fichier de données existe, les tâches sont rechargées automatiquement avec leurs identifiants. Une nouvelle tâche reçoit un identifiant supérieur au plus grand identifiant chargé.
- Si le fichier n'existe pas, l'application démarre avec une liste vide. Le fichier n'est créé qu'à la première sauvegarde.
- Si le fichier est illisible ou mal formé, l'application affiche la cause (avec le numéro de ligne) et s'arrête sans modifier le fichier.

## Export Excel
- **Commande :** choix `10` du menu.
- **Fichier produit :** le nom est demandé (`taches.xlsx` avec Entrée ; `.xlsx` est ajouté s'il manque). Le classeur est écrit dans le dossier des exports, réglable par la variable `TASKFLOW_EXPORTS`. Un fichier existant du même nom est remplacé.
- **Liste vide :** le classeur contient seulement la ligne d'en-tête.
- **Échec :** un message s'affiche et l'erreur est journalisée.
- **Contenu :** une ligne d'en-tête (Identifiant, Titre, Priorité, Échéance, Statut), puis une ligne par tâche. Une tâche sans échéance a une cellule « Échéance » vide.
- **Bibliothèque :** Apache POI (`org.apache.poi:poi-ooxml`).

## Résumé pour le service de rapports
- **Commande :** choix `11` du menu.
- **Contenu :** le nombre de tâches par statut et le nombre de tâches en retard.
- **Envoi simulé :** TaskFlow affiche le résumé, l'adresse du service (`rapports.url`, propre à chaque environnement) et la clé d'accès masquée (les quatre premiers caractères suivis de `****`). Aucun appel réseau n'est fait.

## Journal
L'application écrit son journal dans `logs/taskflow.log`, dans le dossier d'où elle est lancée. Rien du journal ne s'affiche dans la console. Il contient les identifiants des tâches, pas leur contenu.

## Limites connues
- Les modifications non sauvegardées sont perdues à la fermeture, sans avertissement.
- L'export remplace sans avertissement un fichier existant du même nom.

## Documentation
- **Documentation complète du projet : [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx)**
- Construction Maven (mini-projet 2) : `docs/build.md`
- Organisation de l'équipe : `docs/organisation.md`
- Scénarios de vérification : `docs/verification.md`

Les données utilisées dans les exemples sont fictives.