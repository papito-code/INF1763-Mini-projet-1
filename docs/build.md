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

    ./mvnw clean package

## Rôle de chaque partie du pom.xml

| Partie | Rôle |
| --- | --- |
| `modelVersion` | Version du format du POM (4.0.0) |
| `groupId` | Organisation propriétaire du projet |
| `artifactId` | Nom du projet : `taskflow` |
| `version` | `1.1.0-SNAPSHOT` : version 1.1.0 en développement |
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
| `maven-jar-plugin` | 3.4.1 | `package` | Produit le JAR |
| `maven-dependency-plugin` | 3.11.0 | à la demande | Affiche l'arbre des dépendances |

## Dépendances et versions

| Dépendance | Version | Rôle |
| --- | --- | --- |
| `ch.qos.logback:logback-classic` | 1.6.8 | Journalisation (déclarée directement) |

`logback-classic` amène avec elle `logback-core` et `slf4j-api` (dépendances transitives) : c'est pourquoi `slf4j-api` est disponible sans être déclarée. La configuration se trouve dans `src/main/resources/logback.xml`.

### Apache POI (export Excel, US-15)

| Dépendance | Version | Rôle |
| --- | --- | --- |
| `org.apache.poi:poi-ooxml` | 6.0.0 | Écriture du classeur `taches.xlsx` (format OOXML) |

**Choix de la version.** 6.0.0 est la dernière version stable publiée (22 octobre 2026) au début du mini-projet ; ce n'est ni une alpha, ni une bêta, ni une RC. Selon la gestion sémantique de version (MAJEURE.MINEURE.CORRECTIF), le passage de 5.x à 6.0.0 est un changement majeur : POI 6 exige désormais Java 17 ou plus, ce que respecte notre projet (Java 25). Nous n'utilisons que l'API de base (`XSSFWorkbook`, `Sheet`, `Row`, `Cell`), stable entre les deux versions.

**Dépendances transitives.** `poi-ooxml` n'est déclarée qu'une fois dans le `pom.xml`, mais elle amène d'autres bibliothèques : le cœur `poi`, les classes générées `poi-ooxml-lite`, `xmlbeans` pour lire et écrire le XML, ainsi que des bibliothèques Apache Commons (compression, entrées-sorties). Elle amène aussi `log4j-api` : POI journalise avec l'API Log4j et non avec SLF4J, d'où le message Log4j traité dans T-16. La liste exacte figure dans la sortie de `./mvnw dependency:tree`.

**Effet sur le JAR livré.** Ces bibliothèques sont de portée `compile` : elles sont incluses dans le JAR exécutable. POI et ses dépendances représentent la plus grande partie de sa taille, nettement plus que Logback et SLF4J.

À compléter : sortie commentée de `./mvnw dependency:tree` (portée, effet sur la taille du JAR), justification des versions.

## Artefact exécutable

À compléter après T-17.

## Problème Log4j

À compléter après US-15 (T-16).
