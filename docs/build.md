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

À compléter : sortie commentée de `./mvnw dependency:tree` (portée, effet sur la taille du JAR), justification des versions, dépendance d'export (US-15).

## Artefact exécutable

À compléter après T-17.

## Problème Log4j

À compléter après US-15 (T-16).
