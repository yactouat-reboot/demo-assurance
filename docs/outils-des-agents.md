# Les outils d'un custom agent Copilot (champ `tools`)

> **Pour qui :** les participants et le formateur, en référence
> **Statut :** v1, établie le 08/12/2026 d'après la référence des fichiers d'agent de VS Code et la référence de configuration des custom agents de GitHub. À revérifier avant chaque session.
> **Sources :** <https://code.visualstudio.com/docs/agents/reference/custom-agent-file-reference> · <https://docs.github.com/en/copilot/reference/custom-agents-configuration>

---

## À quoi ça sert

Le champ `tools` de l'en-tête d'un `.github/agents/<nom>.agent.md` dit **ce que l'agent a le droit de faire** : lire, chercher, modifier, lancer des commandes… La liste **filtre** les outils disponibles : un outil absent de la liste n'est pas proposé à l'agent.

```yaml
---
name: planner
description: Produit un plan d'implémentation, sans écrire de code.
tools: ['read', 'search']
---
```

---

## Les alias reconnus par le harnais Copilot

Le harnais Copilot reconnaît sept alias. Ils sont insensibles à la casse.

| Alias | Aussi accepté | Ce que l'agent peut faire |
|---|---|---|
| `read` | `Read`, `NotebookRead` | Lire le contenu des fichiers |
| `search` | `Grep`, `Glob` | Chercher des fichiers, ou du texte dans les fichiers |
| `edit` | `Edit`, `MultiEdit`, `Write`, `NotebookEdit` | Modifier des fichiers |
| `execute` | `shell`, `Bash`, `powershell` | Lancer une commande dans le shell du système |
| `agent` | `custom-agent`, `Task` | Confier une tâche à un autre custom agent (sous-agent) |
| `web` | `WebSearch`, `WebFetch` | Lire une URL et faire une recherche sur le web |
| `todo` | `TodoWrite` | Tenir une liste de tâches structurée |
---

## Les autres valeurs possibles

| Valeur | Effet |
|---|---|
| Champ `tools` absent, ou `['*']` | Tous les outils disponibles, y compris ceux des serveurs MCP |
| `[]` | Aucun outil |
| `<serveur>/*` | Tous les outils d'un serveur MCP configuré, par exemple `github/*` |
| `<serveur>/<outil>` | Un seul outil d'un serveur MCP |
| `<extension>/<outil>` | Un outil fourni par une extension VS Code |
| `vscode/<outil>`, `browser/<outil>`, `notebook/<outil>` | Un outil fourni par VS Code, seulement s'il est proposé à la session Copilot |

---

## Les agents de ce dépôt

| Agent | `tools` | Pourquoi |
|---|---|---|
| `planner` | `['read', 'search']` | Il lit et cherche, mais ne modifie rien et ne lance aucune commande |
| `reviewer` | `['read', 'search', 'execute']` | Il lit le diff par `git diff` et lance les tests : il a besoin du terminal, pas de l'édition |

---

## Pièges

- **Un nom inconnu est ignoré sans message.** Une faute de frappe (`'serach'`) retire l'outil : l'agent a **moins** de droits que prévu, pas plus.
- **`execute` donne le terminal en entier.** Le champ `tools` ne sait pas dire « seulement `git diff` et les tests ». Pour filtrer les commandes, il faut un hook `preToolUse` : voir [hooks-copilot.md](hooks-copilot.md).
- **Les noms ne sont pas les mêmes partout.** L'onglet **Chat: Open Customizations › Tools** montre les outils sous un libellé lisible. Le nom reçu par un hook (`toolName`) est encore différent : `powershell`, `view`, `grep`, `task`… Il se lit dans **Developer: Open Agent Debug Logs**.
- **Les noms du harnais Local ne sont pas portables.** `#search/textSearch`, `agent/runSubagent`, etc. (voir [chat-tools.md](chat-tools.md)) sont les noms du harnais Local, déprécié. Dans le harnais Copilot, on utilise les alias ci-dessus. Pour déléguer, le harnais Copilot utilise son propre outil `task`.
- **Les tool sets utilisateur sont dépréciés** et ne fonctionnent pas dans le harnais Copilot. Les alias ci-dessus ne sont pas des tool sets : ils restent valables.
- **Certains champs de l'en-tête ne sont pas transmis.** VS Code reconnaît `strict-tools-list` et `deferred-tool-loading`, mais ne les transmet pas au harnais Copilot : ne pas compter dessus.
- **Toujours vérifier sur le poste.** Sélectionner l'agent, puis regarder l'onglet **Tools** : c'est la seule preuve des outils qu'il a vraiment.
