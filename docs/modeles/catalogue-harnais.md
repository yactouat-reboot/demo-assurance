# Catalogue du harnais de ‹équipe›

> À ranger dans le dépôt, par exemple dans `docs/harnais/README.md`. Une ligne par brique.
> Une brique sans responsable nommé n'entre pas au catalogue.
> Statut : **Brouillon** (en cours, ne pas s'y fier), **Prête** (élaguée, testée, sans secret), **À revoir** (un test d'évaluation échoue ou le modèle a changé), **Retirée**.

| Brique | Type | Emplacement | À quoi elle sert | Comment l'utiliser | Responsable | Statut | Dernière évaluation |
|---|---|---|---|---|---|---|---|
| `AGENTS.md` | Instructions | `AGENTS.md` | Commandes, versions par module, pièges connus | Chargé automatiquement | ‹nom› | Prête | ‹date› |
| ‹nom› | Instructions par dossier | `.github/instructions/‹nom›.instructions.md` | ‹règles des fichiers `applyTo`› | Chargé quand on touche ces fichiers | ‹nom› | Brouillon | |
| `/write-tests` | Commande | `.agents/skills/write-tests/` | Écrire et lancer les tests d'une classe | `/write-tests ‹chemin›` | ‹nom› | Prête | |
| `ajouter-endpoint` | Skill | `.agents/skills/ajouter-endpoint/` | Ajouter un endpoint REST conforme | Se déclenche sur « ajoute une route » | ‹nom› | Prête | |
| `planner` | Agent | `.github/agents/planner.agent.md` | Plan en lecture seule | Sélecteur d'agents | ‹nom› | Prête | |
| `reviewer` | Agent | `.github/agents/reviewer.agent.md` | Relecture avec checklist, dont la sécurité | « Fais relire par l'agent reviewer » | ‹nom› | Prête | |
| `playwright` | MCP | `.mcp.json` | Piloter l'application web en local | Outils du serveur, approuvés un par un | ‹nom› | Brouillon | |
| garde-fou terminal | Hook | `.github/hooks/` | Refuser les commandes destructrices | Automatique (preview) | ‹nom› | Brouillon | |

## Règles de la maison

- Toute modification d'une brique passe par une PR relue ; seul le responsable de `AGENTS.md` le modifie directement, les autres lui proposent des règles.
- Après un changement de modèle ou d'`AGENTS.md`, le responsable rejoue `evals.md` et met à jour la dernière évaluation.
- Une règle qui n'a plus d'effet (le modèle n'en a plus besoin, ou un linter la vérifie) est supprimée.
