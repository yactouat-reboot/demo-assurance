---
name: write-tests
description: Commande lancée à la main par /write-tests, suivie du chemin d'une classe ou d'un module. Écrit les tests manquants selon les conventions de l'équipe, les lance et les corrige.
argument-hint: chemin de la classe ou du module à tester (ex. assurance-core/src/main/java/.../DevisService.java)
disable-model-invocation: true
---
# Écrire les tests d'une classe ou d'un module

La cible est donnée en texte libre après `/write-tests`. Si elle manque, la demander.

1. Lire la cible et les tests voisins : repérer les cas nominaux, les cas limites et les erreurs.
2. Suivre les règles de [tests.instructions.md](../../../.github/instructions/tests.instructions.md) (Java) ou de [composants-vue.instructions.md](../../../.github/instructions/composants-vue.instructions.md) (Vue).
3. Cible sans test existant et au comportement complexe (par exemple `TarifCalculateur`) : écrire des **tests de caractérisation**. Ils figent le comportement actuel, sans le juger. Ne **jamais** modifier le code testé.
4. Cible dans `assurance-ddl` : pas de test unitaire de SQL. Vérifier le changelog avec `ChangelogTest` et `mvn -pl assurance-ddl clean liquibase:updateSQL`, et ne rien écrire de plus sans demander.
5. Lancer **la classe de test seule** (commande dans [AGENTS.md](../../../AGENTS.md)), pas le build complet.
6. Si un test échoue : corriger le test s'il a mal compris le code d'origine ; ne jamais changer le code pour lui donner raison sans le dire.

## Checklist de fin
- [ ] Les nouveaux tests passent, lancés par la commande d'une seule classe.
- [ ] Aucun test existant n'a été modifié ou supprimé.
- [ ] Les montants sont comparés avec `isEqualByComparingTo`.
- [ ] Rendre compte : cas couverts, cas volontairement laissés de côté.
