# Les hooks de Copilot

> **Pour qui :** les participants et le formateur, en référence
> **Statut :** v1, établie le 08/12/2026 d'après la page *Agent hooks* de VS Code et la référence des hooks de GitHub. Les hooks sont **en preview** : à revérifier avant chaque session.
> **Sources :** <https://code.visualstudio.com/docs/agent-customization/hooks> · <https://docs.github.com/en/copilot/reference/hooks-configuration>

---

## À quoi ça sert

Un hook est une **commande lancée par le harnais** à un moment précis de la session : avant un appel d'outil, à la fin d'un tour, etc. Contrairement à une consigne écrite dans un prompt, l'agent ne peut pas l'ignorer. C'est donc là qu'on met les règles qui doivent **toujours** tenir, par exemple « ne jamais lire `.env` ».

VS Code, Copilot CLI et l'agent cloud utilisent le même format.

---

## Où les déclarer

| Emplacement | Portée |
|---|---|
| `.github/hooks/*.json` | Le dépôt, donc toute l'équipe (le dossier doit être approuvé dans VS Code) |
| Clé `hooks` de `.github/copilot/settings.json` | Le dépôt |
| `~/.copilot/hooks/` | Le poste de l'utilisateur |
| Champ `hooks` de l'en-tête d'un `.agent.md` | Seulement pendant que cet agent travaille ⚠️ non déclenché lors de notre test du 01/12/2026 |
| `.claude/settings.json` | Aussi lu par VS Code |

Le réglage `chat.useHooks` désactive les hooks du dépôt et des agents.

---

## Format

```json
{
  "version": 1,
  "hooks": {
    "preToolUse": [
      {
        "type": "command",
        "bash": "./.github/hooks/scripts/garde-fou.sh",
        "powershell": "& \"$env:ProgramFiles\\Git\\bin\\bash.exe\" ./.github/hooks/scripts/garde-fou.sh",
        "timeoutSec": 10
      }
    ]
  }
}
```

- `bash` sert sous Linux et macOS, `powershell` sous Windows, `command` en repli.
- Sous Windows, `bash` seul peut désigner WSL : la ligne `powershell` appelle donc Git Bash par son chemin complet.
- Le script reçoit l'appel en JSON sur son **entrée standard** (`toolName`, `toolArgs`, `cwd`, `sessionId`, et `agentType` pour un sous-agent). Il répond en JSON sur sa **sortie standard**.

---

## Les événements

### Dans VS Code (documentés et utilisés dans la formation)

| Événement | Quand | Ce que le hook peut faire |
|---|---|---|
| `sessionStart` | Début ou reprise d'une session | Ajouter du contexte (`additionalContext`) |
| `userPromptSubmitted` | L'utilisateur envoie un message | Observer le prompt |
| `preToolUse` | Avant chaque appel d'outil | **Refuser** l'appel (`permissionDecision: "deny"`) |
| `postToolUse` | Après un appel d'outil réussi | Ajouter du contexte. L'action est déjà faite et ne peut pas être annulée |
| `preCompact` | Avant le résumé de la conversation | Sauvegarder des informations |
| `subagentStart` | Lancement d'un sous-agent | Ajouter du contexte à son prompt |
| `subagentStop` | Fin d'un sous-agent | Le forcer à continuer |
| `agentStop` | L'agent veut terminer son tour | Le forcer à continuer |
| `sessionEnd` | Fin de la session | Nettoyer |

### En plus dans Copilot CLI et l'agent cloud

⚠️ La page VS Code ne cite pas ces événements : leur déclenchement dans VS Code n'est pas vérifié.

| Événement | Quand | Ce que le hook peut faire |
|---|---|---|
| `permissionRequest` | Avant la demande d'approbation | Autoriser ou refuser sans demander (`behavior`). CLI seulement |
| `postToolUseFailure` | Après un appel d'outil en échec | Ajouter du contexte |
| `userPromptTransformed` | Après la mise en forme du prompt pour le modèle | Le réécrire, sans pouvoir le bloquer |
| `notification` | Fin d'une commande, inactivité, demande d'approbation | Ajouter du contexte. Non déclenché dans le cloud |
| `errorOccurred` | À chaque erreur | Rien, observation seule |

---

## Le garde-fou type : refuser un appel avec `preToolUse`

Le script lit l'appel et répond `deny` s'il vise un fichier interdit :

```bash
#!/usr/bin/env bash
entree=$(cat)
if printf '%s' "$entree" | grep -qE '\.env|application-prod\.properties'; then
  echo '{"permissionDecision": "deny", "permissionDecisionReason": "Fichier de secrets"}'
  exit 0
fi
echo '{}'
```

- `{}` signifie « pas de décision » : les approbations habituelles s'appliquent, rien n'est autorisé d'office.
- Un `deny` du hook passe **avant** la demande d'approbation.
- Le hook est appelé pour **tous** les outils, y compris ceux des sous-agents. Noms relevés : `powershell` (terminal sous Windows, commande dans `toolArgs.command`), `view` (lecture, `toolArgs.path`), `grep`, `task` (sous-agent).
- Ce filtre par texte est une illustration : un chemin écrit autrement ou une commande détournée peut y échapper. Il réduit le risque, il ne remplace pas une sandbox.

---

## Pièges

- **En preview :** les noms et les formats bougent. Tester chaque hook sur le poste réel, avec un fichier factice.
- **Un hook ne remplace pas une sandbox :** il filtre ce que l'agent demande, pas ce que fait un programme lancé par le terminal.
- **Agent cloud :** il ne lit que `.github/hooks/*.json` et ignore le champ `powershell`. Dans le cloud, une réponse `ask` vaut `deny`.
- **Noms en PascalCase** (`PreToolUse`, `Stop`…) : ils sont acceptés comme alias, mais l'entrée arrive alors au format de Claude Code, en snake_case. Garder le camelCase.
