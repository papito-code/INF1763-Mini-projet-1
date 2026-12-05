# Construction de TaskFlow

## Structure du projet

| Élément | Rôle |
| --- | --- |
| `pom.xml` | Description du projet et de sa construction |
| `src/main/java/` | Code source |
| `src/main/resources/` | Fichiers de configuration (`logback.xml`) |
| `mvnw`, `mvnw.cmd`, `.mvn/` | Maven Wrapper : même version de Maven pour tous, sans installation |
| `target/` | Fichiers produits par la construction (non versionnés) |

## Construire

Avec le JDK 25, lancer la commande depuis la racine du projet. Le Wrapper utilise Maven 3.9.16.

```bash
./mvnw clean package
```

Sous Windows, la commande équivalente est `mvnw.cmd clean package`.

## Rôle de chaque partie du pom.xml

| Partie | Rôle |
| --- | --- |
| `modelVersion` | Version du format du POM (4.0.0) |
| `groupId` | Identifiant du groupe Maven : `ca.inf1763.equipe00` |
| `artifactId` | Nom du projet : `taskflow` |
| `version` | `1.1.0` : version livrée (`1.1.0-SNAPSHOT` pendant le développement) |
| `project.build.sourceEncoding` | Lecture des fichiers sources en UTF-8 |
| `maven.compiler.release` | Compilation pour Java 25 |
| `dependencies` | Bibliothèques utilisées par le projet |
| `build/plugins` | Plugins utilisés, chacun avec une version fixée |

## Plugins et phases du cycle de vie

| Plugin | Version | Phase | Rôle |
| --- | --- | --- | --- |
| `maven-clean-plugin` | 3.3.2 | `clean` | Supprime `target/` |
| `maven-resources-plugin` | 3.3.1 | `process-resources` | Copie les ressources |
| `maven-compiler-plugin` | 3.13.0 | `compile` | Compile le code |
| `maven-surefire-plugin` | 3.2.5 | `test` | Exécute les tests (aucun pour l'instant) |
| `maven-jar-plugin` | 3.4.1 | `package` | Assemble les classes et les ressources du projet |
| `maven-shade-plugin` | 3.6.0 | `package` | Assemble le JAR exécutable avec les dépendances |
| `maven-dependency-plugin` | 3.11.0 | à la demande | Affiche l'arbre des dépendances |

## Dépendances et versions

| Dépendance | Version | Rôle |
| --- | --- | --- |
| `ch.qos.logback:logback-classic` | 1.6.8 | Journalisation (déclarée directement) |

`logback-classic` amène avec elle `logback-core` et `slf4j-api` (dépendances transitives) : c'est pourquoi `slf4j-api` est disponible sans être déclarée. La configuration se trouve dans `src/main/resources/logback.xml`. La version 1.6.8 fixe le moteur de journalisation pour tous les builds et fournit une implémentation compatible avec l’API SLF4J 2.0.19 résolue par Maven.

### Apache POI (export Excel, US-15)

| Dépendance | Version | Rôle |
| --- | --- | --- |
| `org.apache.poi:poi-ooxml` | 6.0.0 | Écriture du classeur `taches.xlsx` (format OOXML) |

**Choix de la version.** Le POM fixe Apache POI à 6.0.0, version utilisée pour vérifier l’export avec le JDK 25. Les classes `XSSFWorkbook`, `Sheet`, `Row` et `Cell` servent à créer le classeur, les lignes et les cellules.

### Pont Log4j vers SLF4J (T-16)

| Dépendance | Version | Rôle |
| --- | --- | --- |
| `org.apache.logging.log4j:log4j-to-slf4j` | 2.26.1 | Transmet à SLF4J les journaux qu'Apache POI émet avec l'API Log4j |

Voir la section « Problème Log4j » ci-dessous.

### Arbre des dépendances

Extrait de `./mvnw dependency:tree` pour le POM intégrant US-15 et T-17, avant l'ajout du pont Log4j (T-16) et le passage à la version 1.1.0 :

```text
ca.inf1763.equipe00:taskflow:jar:1.1.0-SNAPSHOT
+- ch.qos.logback:logback-classic:jar:1.6.8:compile
|  +- ch.qos.logback:logback-core:jar:1.6.8:compile
|  \- org.slf4j:slf4j-api:jar:2.0.19:compile
\- org.apache.poi:poi-ooxml:jar:6.0.0:compile
   +- org.apache.poi:poi:jar:6.0.0:compile
   +- org.apache.poi:poi-ooxml-lite:jar:6.0.0:compile
   +- org.apache.xmlbeans:xmlbeans:jar:5.4.1:compile
   +- org.apache.commons:commons-compress:jar:1.28.0:compile
   \- org.apache.logging.log4j:log4j-api:jar:2.26.1:compile
```

`logback-classic` et `poi-ooxml` sont les deux dépendances directes. Les entrées indentées sous chacune sont transitives. SLF4J fournit l’API de journalisation de TaskFlow, et Logback écrit dans le journal. POI utilise notamment XMLBeans pour le XML et Commons Compress pour les archives du format XLSX. La portée `compile` rend ces bibliothèques disponibles à la compilation et à l’exécution. Shade les inclut dans le JAR livré. POI et ses dépendances représentent la plus grande part de sa taille.

## Artefact exécutable

À la phase `package`, `maven-jar-plugin` assemble d’abord les classes et les ressources. L’objectif `shade` de `maven-shade-plugin` ajoute les dépendances, fusionne leurs déclarations de services et inscrit `Main` comme classe de démarrage dans le manifeste. Le JAR exécutable remplace l’artefact principal dans `target/`.

Après la construction :

```bash
java -jar target/taskflow-1.1.0.jar
```

Pendant le développement (version `1.1.0-SNAPSHOT`), le fichier s’appelait `taskflow-1.1.0-SNAPSHOT.jar`. L’exécution du JAR requiert Java 25.

## Problème Log4j

Lors d’un export Excel avec le JAR exécutable, la sortie d’erreur affichait `Log4j API could not find a logging provider.` Le classeur était tout de même généré. Apache POI utilise l’API Log4j, tandis que TaskFlow utilise SLF4J avec Logback. Le POM apportait `log4j-api` via POI, et aucun fournisseur Log4j ne prenait en charge ses messages.

**Solution (T-16).** Ajout de `org.apache.logging.log4j:log4j-to-slf4j` 2.26.1, la même version que le `log4j-api` amené par POI. Ce pont implémente l'API Log4j et transmet ses messages à SLF4J : tous les journaux de l'application passent ainsi par Logback, dans `logs/taskflow.log`. On n'ajoute pas `log4j-core`, qui serait une deuxième implémentation de journalisation.

Vérification (scénario 9 de la section 8 de l'énoncé) : un export lancé depuis `taskflow-1.1.0.jar` n’affiche plus aucun message Log4j.