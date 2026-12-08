# Partager des skills entre dépôts

> **Pour qui :** les participants et le formateur, en référence. Répond à la question : « peut-on utiliser dans un projet des skills rangés hors de son dépôt, dans VS Code ou dans Copilot CLI ? »
> **Statut :** v1, établie le 08/12/2026 d'après la documentation officielle de VS Code et de Copilot CLI. Ce qui n'y est pas écrit est signalé « non documenté ». **À revérifier avant chaque session.**
> **Sources :**
> - VS Code : [Agent Skills](https://code.visualstudio.com/docs/agent-customization/agent-skills) · [Référence des skills](https://code.visualstudio.com/docs/agents/reference/agent-skills-reference)
> - Copilot CLI : [Créer des skills](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/create-skills) · [Dossier de configuration](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-config-dir-reference) · [Référence des commandes](https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference) · [À propos des skills](https://docs.github.com/en/copilot/concepts/agents/about-agent-skills)

---

## La réponse courte

**Oui, mais pas en écrivant un chemin dans le dépôt.** Un skill extérieur au dépôt doit être :

- rangé dans un **dossier personnel** (`~/.copilot/skills/`) ;
- ou, dans la CLI, **enregistré** comme dossier de skills supplémentaire ;
- ou **empaqueté** dans un plugin ou une extension, puis installé.

Un chemin écrit dans `AGENTS.md`, dans un skill ou dans une instruction ne charge pas un skill situé ailleurs.

---

## Ce que chaque outil permet

| Moyen | VS Code (harnais Copilot) | Copilot CLI |
|---|---|---|
| **Dossier personnel** | `~/.copilot/skills/` | `~/.copilot/skills/` ou `~/.agents/skills/` |
| **Ajouter un dossier quelconque** | Non. Le réglage `chat.agentSkillsLocations` est **déprécié** et ne vaut que pour le harnais Local (lui-même déprécié, retiré en février 2027) : « Independent harness clients do not inherit this setting » | `/skills add <dossier>` dans la session, ou `copilot skill add <FILE \| URL \| DIRECTORY>` dans le terminal. `/skills remove <dossier>` le désenregistre sans effacer les fichiers |
| **Les skills d'un autre dépôt** | Non documenté | `/add-dir <chemin>` donne accès au dossier et charge ses skills (`.github/`, `.agents/`, `.claude/`) ⚠️ lu dans une partie résumée de la référence : à tester |
| **Plugin** | Plugin d'agent ou installation depuis la Marketplace (dossier utilisateur ou espace de travail, au choix). Le nom du plugin préfixe la commande : `/mon-plugin:mon-skill` | Un plugin peut apporter des skills, gérés avec `copilot plugin` |
| **Extension VS Code** | Point de contribution `chatSkills` dans le `package.json` de l'extension | Sans objet |
| **Niveau organisation ou entreprise** | Non documenté | Non documenté (seuls les custom agents existent à ce niveau) |

Autres outils documentés côté CLI :

- `gh skill` pour chercher, installer, mettre à jour et publier des skills ;
- le réglage `ignoredSkillsLocations` **exclut** des dossiers de la recherche des skills (il n'en ajoute pas) ; `disabledSkills` désactive des skills.

---

## Conflits de noms

Dans la CLI, **le skill du projet l'emporte sur le skill personnel** quand ils portent le même nom (⚠️ lu dans une partie résumée de la référence du dossier de configuration). Conséquence : un dépôt peut remplacer un skill commun par sa propre version, sans rien désinstaller.

Pour éviter les surprises : nommer les skills communs avec un préfixe d'équipe (`equipe-ajouter-endpoint`), et ne réutiliser leur nom dans un dépôt que pour les remplacer volontairement.

---

## Ce qui n'est pas documenté

À tester sur un poste avant d'en dépendre :

- si `/skills add` accepte un chemin absolu ou commençant par `~`, et où la CLI garde cet enregistrement ;
- si un **lien symbolique** dans `~/.copilot/skills/` (vers un clone d'un autre dépôt) est pris en compte ;
- si `COPILOT_HOME`, qui déplace `~/.copilot`, déplace aussi `skills/` ;
- un équivalent de `/skills add` pour le harnais Copilot de VS Code.

---

## Recette proposée : un dépôt de skills commun

Sur le même modèle que [instructions-partagees.md](instructions-partagees.md) : ce qui est commun vit dans un dépôt partagé, ce qui est propre au projet reste dans le projet.

1. **Un dépôt partagé** (par exemple `skills-equipe`) contient un dossier par skill, chacun avec son `SKILL.md`. Il est relu par PR et versionné comme le reste du harnais.
2. **Chaque développeur le clone** une fois, hors des projets.
3. **Pour Copilot CLI :** `copilot skill add <clone>/<dossier-des-skills>`. C'est le moyen documenté.
4. **Pour VS Code :** copier les skills dans `~/.copilot/skills/`, ou les y relier par un lien symbolique (non documenté : à vérifier sur un poste d'abord). Le moyen documenté et durable est d'empaqueter le dépôt en **plugin d'agent**.
5. **Chaque projet** garde dans `.agents/skills/` les skills qui ne valent que pour lui.
6. **Les evals suivent :** les demandes de déclenchement d'un skill commun vont dans les `evals.md` des projets qui s'en servent, rejouées quand le dépôt commun change.

Limite à garder en tête : un skill personnel ou enregistré n'existe **que sur le poste** qui l'a installé. Pour qu'un skill soit garanti à toute l'équipe sur un projet, il doit être dans le dépôt (`.agents/skills/`). Pour les sessions dans le cloud, la documentation indique de placer les skills personnels dans `.copilot/skills` d'un dépôt dotfiles.
