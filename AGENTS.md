# Projet Assurance (Mutuelle Exemplia, projet de démo)

## Commandes
- Builder : `mvn -q -DskipTests package`
- Tester **une seule classe** (à préférer au build complet) :
  `mvn test -pl assurance-core -am -Dtest=DevisServiceTest -Dsurefire.failIfNoSpecifiedTests=false`
  (remplacer le module et la classe ; `-am` compile aussi les modules dont il dépend)
- Tester tout le backend : `mvn -q test` (à lancer sur demande seulement)
- Front : `pnpm --dir front test`, `pnpm --dir front type-check`, `pnpm --dir front lint` et `pnpm --dir front build`
- Schéma SQL, sans base : `mvn -pl assurance-ddl clean liquibase:updateSQL` (le SQL généré est dans `assurance-ddl/target/liquibase/migrate.sql`) et `mvn -q -pl assurance-ddl test`

## Architecture
- `assurance-api/` : contrôleurs REST, DTO et mappers MapStruct, sans logique métier
- `assurance-core/` : services et domaine, sans accès direct à la base
- `assurance-ddl/` : schéma SQL Server géré par Liquibase (aucun code Java applicatif)
- `front/` : Vue 3 en TypeScript, Composition API (`<script setup lang="ts">`), Pinia
- Packages **par fonctionnalité** (`contrat`, `devis`, `sinistre`), pas par couche technique

## Versions
- Backend : Java 21, Spring Boot 4, Maven (`mvn`, pas de wrapper), JUnit 5, Mockito, MockMvc.
- MapStruct pour les conversions (`Mappers.getMapper(...)`), Lombok pour les constructeurs (`@RequiredArgsConstructor`).
- Front : Vue 3.5, TypeScript, Vite, Vitest, pnpm.

## Conventions
- Les montants sont des `BigDecimal`, jamais des `double`. Dans les tests, les comparer avec `isEqualByComparingTo`, pas `isEqualTo` (l'échelle diffère).
- Tests Java : JUnit 5, Mockito et AssertJ. Style et revue : suivre [docs/conventions.md](docs/conventions.md).
- Les paramètres de configuration vont dans une classe `*Properties`, pas dans un `@Value` éparpillé.

## Schéma SQL (Liquibase)
- **Règle d'or : ne jamais modifier un changeset déjà livré.** Toute évolution du schéma est un **nouveau** dossier `assurance-ddl/src/main/resources/changesets/AAAAMMJJ-<CODE>-nnn/` (`<CODE>` : `CONT`, `SIN`, `DEV`…) avec son `changelog.xml`, ses fichiers SQL et un **rollback** pour chaque changeset.
- Le nouveau dossier est inclus dans le changelog de la version en cours (`changelogs/assurance-4.0/changelog.xml`) par un `include`. Les versions précédentes (1.0 à 3.0) sont livrées : on n'y touche pas.
- Une colonne ajoutée à une table qui contient déjà des lignes est `NULL`, ou `NOT NULL` avec une valeur par défaut.

## Pièges connus
- Ne jamais modifier ou supprimer un test pour le faire passer.
- Aucun secret en clair (mot de passe, clé d'API) dans le dépôt : une propriété `*Properties`, valeur fournie par l'environnement.
