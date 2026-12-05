# Refactoring de TaskFlow

## Base de référence et filet de sécurité

Les emplacements du diagnostic renvoient aux sources sous `src/` de [`v1.0.0`](https://github.com/papito-code/INF1763-Mini-projet-1/tree/v1.0.0), au commit `d497cb4`.

Les scénarios de `verification/scenarios/` couvrent notamment l’ajout, l’affichage, les échéances, la persistance et les cas d’erreur. Le script `verification/rejouer.sh` lance chaque scénario dans un dossier temporaire, avec ou sans fichier de données initial, et compare les sorties aux références.

Le rejeu a été vérifié avec Java 25 sur [`b23e9ae`](https://github.com/papito-code/INF1763-Mini-projet-1/commit/b23e9ae), après l’intégration des refactorings R1 à R10 et avant le passage à Maven. Les **12 scénarios** de ce commit correspondent aux références de la v1.0.0, sans différence. Les vérifications ajoutées pour le mini-projet 2 sont consignées dans [`docs/verification.md`](verification.md).

## Tableau des mauvaises odeurs

| ID | Type d’odeur | Emplacement | Conséquence pour TaskFlow | Refactoring retenu | PR |
| --- | --- | --- | --- | --- | --- |
| R1 | Modification en rafale (priorités) | `Main.java`, `main`, lignes 93–107 et 200 ; `GestionnaireDeTaches.java`, `modifierPriorite` et `normaliserPriorite`, lignes 68 et 78–90 ; `FichierTaches.java`, `ligneEnTache`, lignes 82–84 | La même liste de priorités est utilisée pour orienter la saisie, normaliser les valeurs et valider les données chargées. Une divergence peut rendre une valeur valide en console illisible dans le CSV. | Centraliser les valeurs dans des constantes ou une énumération. Préserver les saisies acceptées et les libellés exacts `Basse`, `Normale` et `Élevée` en console et dans le CSV. | [PR #67](https://github.com/papito-code/INF1763-Mini-projet-1/pull/67) |
| R2 | Modification en rafale (statuts) | `Tache.java`, constructeur, ligne 16 ; `GestionnaireDeTaches.java`, `terminerTache`, lignes 51–55 ; `FichierTaches.java`, `ligneEnTache`, lignes 96–99 | Les valeurs par défaut, les transitions et la lecture du CSV dépendent de chaînes définies à plusieurs endroits. | Centraliser `À faire` et `Terminée` dans des constantes ou une énumération dont les libellés préservent le format existant. | [PR #65](https://github.com/papito-code/INF1763-Mini-projet-1/pull/65) |
| R3 | Noms mystérieux ou incohérents | `Main.java`, `main` et `askId`, lignes 52–55 et 354 ; `FichierTaches.java`, `sauvegarder`, ligne 25 ; `Tache.java`, `printTache` et `removeEcheance`, lignes 52 et 61 | `texte` et `saves` ne décrivent pas les données manipulées. Les autres noms mélangent français et anglais. | Renommer, par exemple `saisieChoixMenu`, `lignesCsv`, `lireIdentifiantDeTacheExistante`, `afficherTache` et `retirerEcheance`. Faire le renommage de `askId` seul et laisser le correctif d’identifiant à son Issue. | [PR #62](https://github.com/papito-code/INF1763-Mini-projet-1/pull/62) |
| R4 | Code dupliqué (analyse des dates) | `Main.java`, `main`, lignes 114–137, 237–249 et 281–301 | Trois options répètent l’analyse ISO et le traitement d’une date invalide. Les règles de saisie et d’annulation diffèrent suivant l’option. | Extraire la partie commune. Conserver les règles de saisie vide, d’annulation et d’avertissement, ainsi que les messages propres à chaque option. | [PR #66](https://github.com/papito-code/INF1763-Mini-projet-1/pull/66) |
| R5 | Responsabilités mêlées et couplage à la console | `GestionnaireDeTaches.java`, `afficherTaches`, lignes 23–33 ; `Tache.java`, `printTache`, lignes 52–59 ; `FichierTaches.java`, `sauvegarder`, lignes 24–36 | Le domaine et la persistance écrivent dans la console. Cela complique leur réutilisation et oblige à modifier plusieurs classes pour changer l’affichage. | Déplacer l’affichage vers la couche console. Faire remonter les résultats et erreurs et reproduire les messages et sauts de ligne existants. | [PR #69](https://github.com/papito-code/INF1763-Mini-projet-1/pull/69) |
| R6 | Méthode trop longue | `Main.java`, `main`, lignes 13–352 | Le démarrage, le menu, les saisies et les actions sont réunis dans une méthode d’environ 340 lignes. Il faut parcourir la boucle entière pour comprendre le chemin d’une option. | Extraire les actions du menu en méthodes nommées et regrouper l’interaction dans une classe dédiée. Garder `Main` comme point d’entrée. Supprimer les commentaires rendus redondants par les nouveaux noms. | [PR #71](https://github.com/papito-code/INF1763-Mini-projet-1/pull/71) |
| R7 | Code dupliqué (recherche par identifiant) | `GestionnaireDeTaches.java`, `terminerTache`, `modifierPriorite`, `attribuerEcheance`, `modifierEcheance` et `retirerEcheance`, lignes 47–50, 62–65, 95–99, 113–117 et 126–130 | Cinq méthodes répètent la recherche et la construction de la même erreur si l’identifiant est inconnu. | Extraire une méthode privée qui renvoie la tâche ou lève la même exception avec le même message. Préserver le contrat public de `trouverParId`. | [PR #59](https://github.com/papito-code/INF1763-Mini-projet-1/pull/59) |
| R8 | Nombres magiques | `Main.java`, `main`, lignes 49–51, 64–341 et 231–232 ; `GestionnaireDeTaches.java`, `attribuerEcheance`, lignes 101–103 | Le texte du menu, les conditions et les renvois comme « option 6 » peuvent se désynchroniser. | Utiliser des constantes nommées pour les choix, sans renuméroter les commandes. Lors de R5, déplacer vers la console le renvoi à une option du menu qui se trouve dans le gestionnaire. | [PR #70](https://github.com/papito-code/INF1763-Mini-projet-1/pull/70) |
| R9 | Code dupliqué et commentaires redondants | `Main.java`, `main`, lignes 66, 164–176, 188–195, 214–221, 268–274, 315–322 et 336 ; `GestionnaireDeTaches.java`, `afficherTaches`, lignes 23–26 | Le contrôle de liste vide et son commentaire se répètent. Les différences de sauts de ligne entre les actions et l’affichage de la liste sont faciles à effacer par mégarde. | Extraire le contrôle répété dans les actions avec un nom explicite. Préserver les sauts de ligne propres aux cas existants. Retirer les commentaires que les nouvelles méthodes rendent superflus. | [PR #68](https://github.com/papito-code/INF1763-Mini-projet-1/pull/68) |
| R10 | Code superflu (import et branche vide) | `Main.java`, ligne 3 et `main`, lignes 203–209 | L’import inutilisé ajoute du bruit. La branche vide impose de lire le `else` pour trouver le seul message affiché. | Supprimer l’import `java.sql.Array`. Inverser la condition tout en appelant `modifierPriorite` une seule fois et en conservant le silence en cas de succès. | [PR #64](https://github.com/papito-code/INF1763-Mini-projet-1/pull/64) |

## Anomalies relevées pendant la lecture

| ID | Comportement observé | Scénario et traitement |
| --- | --- | --- |
| [AN-01](https://github.com/papito-code/INF1763-Mini-projet-1/issues/57) | Un titre contenant `;` est écrit tel quel, puis le rechargement rejette la ligne. | Enregistrer un titre contenant `;`, puis relancer TaskFlow. Définir le résultat attendu dans l’Issue et documenter tout changement de référence dans la PR de correction. |
| [AN-02](https://github.com/papito-code/INF1763-Mini-projet-1/issues/58) | `Main.askId`, lignes 376–385, assimile l’identifiant à la position dans la liste. | Reproduit lors du diagnostic avec un CSV contenant les identifiants 1 et 3. L’option 3 refuse l’identifiant 3 et redemande une saisie sans erreur explicite pour l’identifiant 2. Ajouter un scénario sur des identifiants non consécutifs et traiter le défaut dans une PR de correction. |

Les coquilles des messages console restent telles quelles pendant les refactorings. Une correction de texte modifie la sortie attendue et se traite dans sa propre Issue si l’équipe décide de la faire.

## Extraits avant/après

Les extraits ci-dessous présentent sept refactorings intégrés. Ils illustrent le changement au moment de chaque PR.

### R1 — Centraliser les libellés de priorité

**Avant** — `GestionnaireDeTaches.java` et `FichierTaches.java` répétaient le libellé de chaque priorité.

```java
// GestionnaireDeTaches.java, dans normaliserPriorite
case "basse":   return "Basse";

// FichierTaches.java, dans ligneEnTache
if (!priorite.equals("Basse") && !priorite.equals("Normale") && !priorite.equals("Élevée")) {
    throw new IllegalArgumentException("ligne " + numero + ", priorité invalide");
}
```

**Après** — `Priorite.java` définit les libellés et la validation utilisée à la lecture du CSV.

```java
// Priorite.java
static final String BASSE = "Basse";
static final String NORMALE = "Normale";
static final String ELEVEE = "Élevée";

static boolean estValide(String libelle) {
    return BASSE.equals(libelle) || NORMALE.equals(libelle) || ELEVEE.equals(libelle);
}

// GestionnaireDeTaches.java, dans normaliserPriorite
case "basse":   return Priorite.BASSE;

// FichierTaches.java, dans ligneEnTache
if (!Priorite.estValide(priorite)) {
    throw new IllegalArgumentException("ligne " + numero + ", priorité invalide");
}
```

La console, la normalisation et la lecture du CSV utilisent les mêmes libellés, ce qui évite qu'une valeur acceptée en console soit rejetée au rechargement à cause d'un libellé incohérent.

Les 12 scénarios rejoués avec `bash verification/rejouer.sh` donnent des sorties identiques aux références.

[PR #67](https://github.com/papito-code/INF1763-Mini-projet-1/pull/67)

### R2 — Centraliser les statuts

**Avant** — Le constructeur de `Tache` attribuait le statut initial sous forme de chaîne.

```java
this.statut = "À faire";
```

**Après** — Le constructeur utilise le type `Statut`.

```java
this.statut = Statut.A_FAIRE;
```

L’énumération définit les statuts utilisables dans le code et conserve leurs libellés pour la console et le CSV. [PR #65](https://github.com/papito-code/INF1763-Mini-projet-1/pull/65)

### R-03 : Noms mystérieux ou incohérents

Avant :
```java
int id = askId(taches, scanner);
```

Après :
```java
int id = lireIdentifiantDeTacheExistante(taches, scanner);
```

[PR #62](https://github.com/papito-code/INF1763-Mini-projet-1/pull/62)

Le nouveau nom indique que la méthode lit l’identifiant d’une tâche existante.

### R5 — Déplacer l’affichage vers la console

**Avant** — `FichierTaches.sauvegarder` écrivait le CSV et affichait le résultat.

```java
Files.write(CHEMIN, lignesCsv, StandardCharsets.UTF_8);
System.out.println("Sauvegarde réussie : " + lignesCsv.size() + " tâche(s) enregistrée(s).");
```

**Après** — La persistance renvoie le nombre de tâches écrites et transmet les erreurs d’écriture à `Main`.

```java
// FichierTaches.sauvegarder, qui déclare throws IOException
Files.write(CHEMIN, lignesCsv, StandardCharsets.UTF_8);
return lignesCsv.size();
```

```java
// Main.java, option de sauvegarde
try {
    int nombreTaches = fichier.sauvegarder(taches);
    System.out.println("Sauvegarde réussie : " + nombreTaches + " tâche(s) enregistrée(s).");
} catch (IOException e) {
    System.out.println("Échec de la sauvegarde : Impossible d'écrire dans taches.csv ("
            + e.getMessage() + "). Vos données n'ont pas été sauvegardées.");
}
```

Le code de sauvegarde peut être appelé indépendamment du menu. `Main` gère les messages de sauvegarde et l’affichage de la liste des tâches.

Les 12 scénarios rejoués donnent les mêmes sorties que les références. Une comparaison avant/après en cas d’échec d’écriture a également donné des sorties identiques.

[PR #69](https://github.com/papito-code/INF1763-Mini-projet-1/pull/69)

### R6 — Extraire l’interaction avec l’utilisateur dans `InterfaceConsole`

**Avant** — `Main.main` (428 lignes dans `Main.java`) enchaînait le démarrage, le menu et le traitement complet de chaque option dans une seule boucle.

```java
// Main.java, dans main
while (true) {
    ArrayList<Tache> taches = gestionnaire.getTaches();
    System.out.print(/* texte du menu */);
    // ... lecture du choix
    if (choix == AJOUTER_TACHE) {
        // ... une centaine de lignes de saisies et d'affichages
    } else if (choix == TERMINER_TACHE) {
        if (signalerListeVide(taches)) {
            continue;
        }
        int id = lireIdentifiantDeTacheExistante(taches, scanner);
        // ...
    } else if (choix == MODIFIER_PRIORITE) {
        // ... et ainsi de suite jusqu'à QUITTER
```

**Après** — `Main.main` (45 lignes dans `Main.java`) prépare le clavier, charge les données et démarre l’interface. `InterfaceConsole` contient le menu, une méthode par option et les aides à la saisie.

```java
// Main.java, fin de main
new InterfaceConsole(scanner, gestionnaire, fichier).demarrer();

scanner.close();
```

```java
// InterfaceConsole.java
public void demarrer() {
    while (true) {
        // ... affichage du menu et lecture du choix
        if (choix == AJOUTER_TACHE) {
            ajouterTache();
        } else if (choix == AFFICHER_TACHES) {
            afficherTaches(gestionnaire.getTaches());
        } else if (choix == TERMINER_TACHE) {
            terminerTache();
        // ...
        } else if (choix == QUITTER) {
            System.out.println();
            System.out.println("Au revoir !");
            break;
        }
```

L’interaction avec l’utilisateur se trouve dans `InterfaceConsole`, la gestion des tâches dans `GestionnaireDeTaches` et la lecture ou l’écriture du fichier dans `FichierTaches`.

Les 12 scénarios rejoués donnent les mêmes sorties que les références. Une comparaison avec v1.0.0 en cas d’échec d’écriture a également donné des sorties identiques.

[PR #71](https://github.com/papito-code/INF1763-Mini-projet-1/pull/71)

Ce que ça facilite : ajouter une nouvelle option au menu, par exemple l’export Excel, ne demandera qu’une méthode dans `InterfaceConsole`, une constante et une ligne dans l’aiguillage de `demarrer()`, sans relire le traitement des autres options.

### R9 — Extraire le contrôle de liste vide

**Avant** — Les options 3 à 7 de `Main.java` répétaient le même contrôle.

```java
if (taches.size() < 1) {
    System.out.println("\nAucune tâche crée pour l'instant");
    continue;
}
```

**Après** — Les cinq options appellent la même méthode.

```java
if (signalerListeVide(taches)) {
    continue;
}
```

La méthode affiche le message et renvoie `true` si la liste est vide. Chaque action revient alors au menu avant de demander un identifiant. Les options 2 à 7 ont été comparées sur une liste vide et produisent les mêmes sorties, sauts de ligne inclus.

[PR #68](https://github.com/papito-code/INF1763-Mini-projet-1/pull/68)

Le contrôle et son message peuvent être modifiés au même endroit pour les cinq options.

### R-10 : Code superflu (import et branche vide)

Avant :
```java
if (gestionnaire.modifierPriorite(id, priorite)) {

} else {
    System.out.println("La tâche " + id + " a déjà la priorité " + ...);
}
```

Après :
```java
if (!gestionnaire.modifierPriorite(id, priorite)) {
    System.out.println("La tâche " + id + " a déjà la priorité " + ...);
}
```

[PR #64](https://github.com/papito-code/INF1763-Mini-projet-1/pull/64)

La condition indique directement quand le message s’affiche.
