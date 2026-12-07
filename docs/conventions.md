# Conventions de l'équipe (Mutuelle Exemplia, projet de démo)

Ce fichier existe déjà dans le projet avant tout harnais : `AGENTS.md` y renvoie au lieu de le recopier.

## Java

- Les montants sont des `BigDecimal`, jamais des `double` ni des `float`. Arrondi explicite (`RoundingMode`).
- Packages **par fonctionnalité** (`contrat`, `devis`, `sinistre`), pas par couche technique. Les contrôleurs et mappers d'une fonctionnalité sont dans son sous-package `api`.
- Un contrôleur ne contient pas de logique métier : il valide, délègue au service, convertit en DTO avec un mapper MapStruct (`Mappers.getMapper(...)`).
- Constructeurs par injection, écrits par Lombok (`@RequiredArgsConstructor`) ; pas d'injection sur champ.
- Les paramètres de configuration sont des classes `*Properties` (`@ConfigurationProperties`), pas des `@Value` dispersés.
- Les entrées d'une API sont des DTO validés par Bean Validation (`@Valid`), jamais validés à la main.
- Les erreurs métier sont des exceptions du domaine, traduites en réponse HTTP dans `GestionnaireErreurs`.

## Tests

- JUnit 5, Mockito et AssertJ ; pas de JUnit 4, pas de Hamcrest.
- Nom d'une méthode de test : une phrase qui décrit le comportement (`refuseUnConducteurMineur`).
- Un test de contrôleur utilise `@WebMvcTest` et mocke le service.

## Schéma SQL (module `assurance-ddl`, Liquibase)

- Un changelog par version (`changelogs/assurance-N.0/changelog.xml`), chaîné au précédent par `include`.
- Un dossier par évolution, `changesets/AAAAMMJJ-<CODE>-nnn/`, avec son `changelog.xml` et ses fichiers SQL.
- Chaque changeset a un rollback. Un changeset livré ne se modifie jamais : on en ajoute un nouveau.
- Une colonne ajoutée à une table non vide est `NULL`, ou `NOT NULL` avec une valeur par défaut.

## Front

- Vue 3, Composition API, `<script setup lang="ts">`.
- Les appels HTTP passent par `src/api/`, jamais directement depuis un composant ; l'état partagé vit dans un store Pinia (`src/stores/`).
- Gestionnaire de paquets : pnpm.
