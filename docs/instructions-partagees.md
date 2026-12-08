# Partager des instructions entre dépôts

> **Pour qui :** les participants et le formateur, en référence. Répond à la question : « comment ne pas dupliquer des `AGENTS.md` presque identiques dans une entreprise qui a des centaines de dépôts semblables ? »
> **Statut :** v1, établie le 08/12/2026. Chaque fait ci-dessous a été vérifié mot pour mot sur la documentation officielle de GitHub et de VS Code (pages VS Code datées du 02/12/2026). Ce qui n'y est pas écrit explicitement a été retiré. **À revérifier avant chaque session.**
> **Sources :**
> - GitHub : [Matrice de prise en charge](https://docs.github.com/en/copilot/reference/custom-instructions-support) · [Instructions d'organisation](https://docs.github.com/en/copilot/how-tos/configure-custom-instructions/add-organization-instructions) · [Instructions personnelles](https://docs.github.com/en/copilot/how-tos/configure-custom-instructions/add-personal-instructions) · [Response customization](https://docs.github.com/en/copilot/concepts/prompting/response-customization) · [Instructions de Copilot CLI](https://docs.github.com/en/copilot/how-tos/copilot-cli/customize-copilot/add-custom-instructions) · [Custom agents](https://docs.github.com/en/copilot/concepts/customizations/custom-agents) · [Customization cheat sheet](https://docs.github.com/en/copilot/reference/customization-cheat-sheet) · [Prepare for custom agents](https://docs.github.com/en/copilot/how-tos/administer-copilot/manage-for-organization/prepare-for-custom-agents) · [Create custom agents](https://docs.github.com/en/copilot/how-tos/copilot-on-github/customize-copilot/customize-cloud-agent/create-custom-agents) · [Fichiers de santé communautaire par défaut](https://docs.github.com/en/communities/setting-up-your-project-for-healthy-contributions/creating-a-default-community-health-file) · [Profil d'organisation](https://docs.github.com/en/organizations/collaborating-with-groups-in-organizations/customizing-your-organizations-profile)
> - VS Code : [Référence des instructions](https://code.visualstudio.com/docs/agents/reference/custom-instructions-reference) · [Réglages](https://code.visualstudio.com/docs/copilot/reference/copilot-settings)

---

## La réponse courte

Copilot n'a **pas de « `AGENTS.md` global »**. Aucun niveau commun (organisation ou utilisateur) n'est lu par toutes les surfaces : VS Code, Copilot CLI, Copilot Chat sur github.com, revue de code. On combine donc **un niveau organisation** pour ce qui tourne sur github.com, **un niveau utilisateur** pour les sessions locales, et **un fichier court dans chaque dépôt**.

---

## Les niveaux au-dessus du dépôt

| Niveau | Où on le règle | Qui le lit |
|---|---|---|
| **Organisation** | github.com › Settings de l'organisation › **Copilot** › **Custom instructions** (un champ de texte) | Copilot Chat sur github.com, la revue de code. La doc précise : *« They are not supported in local client sessions. »* Réservé aux abonnements **Copilot Business** ou **Copilot Enterprise** |
| **Utilisateur, fichiers** | `$HOME/.copilot/copilot-instructions.md` (*« User-level instructions that apply across repositories »*) et `$HOME/.copilot/instructions/**/*.instructions.md`. Si `COPILOT_HOME` est défini, ce dossier remplace `$HOME/.copilot` | Copilot CLI |
| **Dossiers supplémentaires** | Variable `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` : des `AGENTS.md` et `*.instructions.md` supplémentaires, dossiers séparés par des virgules | Copilot CLI |
| **Réglage VS Code** | `chat.instructionsFilesLocations`, *« Additional instruction locations discovered by the editor and forwarded to Agent Host harnesses »*. Valeur par défaut : `{ ".github/instructions": true, ".claude/rules": true, "~/.copilot/instructions": true, "~/.claude/rules": true }` | VS Code. La doc le déconseille pour Copilot : *« other clients do not inherit this setting »* (Copilot CLI n'hérite pas des réglages de l'éditeur) |
| **Utilisateur, github.com** | Instructions personnelles du compte | *« Personal custom instructions are only supported for GitHub Copilot Chat in GitHub. »* Les autres clients, comme Copilot CLI, utilisent des fichiers locaux |
| **Agents d'organisation** | Dossier `agents/` à la racine du **dépôt** `.github` ou `.github-private` de l'organisation (voir ci-dessous) ; au niveau entreprise, dans un dépôt `.github-private` désigné. **En preview publique** | L'application Copilot, Copilot CLI et les IDE (VS Code, Visual Studio, JetBrains, Eclipse, Xcode) |

Cas particulier : l'ancien harnais **Local** de VS Code (déprécié) lit les instructions d'organisation, via le réglage `github.copilot.chat.organizationInstructions.enabled`, actif par défaut.

### Le dépôt `.github` (ou `.github-private`) de l'organisation

Ce n'est pas un dossier : c'est **un dépôt** de l'organisation, à côté des autres, nommé `.github` ou `.github-private` (par exemple `mon-org/.github-private`). GitHub donne un rôle particulier à ces deux noms :

- **`.github`, public :**
  - Il contient les **fichiers de santé communautaire par défaut** : `CONTRIBUTING.md`, `SECURITY.md`, `CODE_OF_CONDUCT.md`, `SUPPORT.md`, modèles d'issues et de PR, etc. GitHub les utilise pour tout dépôt de l'organisation qui n'a pas son propre fichier du même type. Le dépôt doit être public pour cela.
  - Son fichier `profile/README.md` s'affiche sur le **profil public** de l'organisation.
- **`.github-private`, privé :** son fichier `profile/README.md` s'affiche sur le profil visible des **seuls membres**.

Copilot reprend cette convention pour les agents. Un agent placé dans le dossier `agents/` **à la racine** de l'un de ces dépôts est disponible dans tous les dépôts de l'organisation. Il est disponible pour tous ses membres, même ceux qui n'ont pas accès au dépôt qui le contient.

```
mon-org/.github-private        ← un dépôt de l'organisation
└── agents/
    ├── reviewer.agent.md      ← disponible dans tous les dépôts de l'organisation
    └── migration-sql.agent.md
```

- **Ne pas confondre** avec le dossier `.github/` d'un projet (`mon-org/mon-projet/.github/agents/`) : les agents qui s'y trouvent ne servent qu'à ce dépôt. Pour passer un agent au niveau de l'organisation, on retire le `.github/` de son chemin.
- **Visibilité du dépôt :** la procédure de GitHub crée par défaut un dépôt `.github-private` **privé**. Être privé évite aussi un conflit avec le profil réservé aux membres, qui exige ce dépôt en privé. La procédure propose deux autres choix :
  - un dépôt `.github` en visibilité *Internal*, si les membres doivent pouvoir lire et modifier les agents ;
  - un dépôt en visibilité *Public*, pour une organisation open source qui veut partager ses agents.
- **Niveau entreprise :** les agents vont dans le dépôt `.github-private` d'une organisation, désigné dans les réglages de l'entreprise. Ils sont alors disponibles dans toutes les organisations de l'entreprise. Les propriétaires de l'entreprise peuvent aussi restreindre les agents par un *ruleset*.

### Ce que la documentation ne prévoit pas

- **Pas d'`AGENTS.md` au niveau utilisateur.** Copilot CLI cherche les `AGENTS.md` à la racine du dépôt, dans le dossier courant, dans les dossiers intermédiaires et sur le chemin des fichiers qu'il modifie. Hors du dépôt, il ne les lit que dans un dossier listé par `COPILOT_CUSTOM_INSTRUCTIONS_DIRS`.
- **Pas de fichier d'instructions d'organisation.** Les instructions d'organisation sont un texte saisi dans les réglages de github.com.

### Qui l'emporte quand plusieurs niveaux s'appliquent

- **Copilot Chat sur github.com :** tout est envoyé. Par ordre de priorité décroissant : personnel, puis dépôt (instructions ciblées `.github/instructions/`, puis `.github/copilot-instructions.md`, puis `AGENTS.md`), puis organisation.
- **Copilot CLI, VS Code, Visual Studio :** ils combinent les fichiers *« without defining a general precedence order »*. Deux consignes contradictoires à deux niveaux donnent un résultat imprévisible : il faut l'éviter.
- **Revue de code :** les instructions du dépôt sont lues sur la branche de la PR, pas sur la branche cible.

---

## Le fichier du dépôt : lequel est lu partout ?

D'après la matrice de prise en charge de GitHub :

- **`.github/copilot-instructions.md`** est lu par **toutes les surfaces** de la matrice, sauf la revue de code dans Eclipse, qui ne prend aucune instruction.
- **`AGENTS.md`** est lu par VS Code (chat), Copilot CLI et la revue de code sur github.com. Il **n'est pas lu** par Copilot Chat sur github.com, ni par le chat de Visual Studio, JetBrains, Eclipse et Xcode.

---

## Ce qu'on recommande pour des centaines de dépôts semblables

1. **Ce qui est commun à Copilot sur github.com** (Copilot Chat, revue de code) va dans les **instructions d'organisation**. Une seule source, mais sans effet sur VS Code ni Copilot CLI.
2. **Ce qui est commun aux sessions locales** va dans un **dépôt de règles partagé**, cloné sur chaque poste et branché dans `~/.copilot/instructions/` (lu par Copilot CLI, et découvert par VS Code via la valeur par défaut de `chat.instructionsFilesLocations`), ou dans `COPILOT_CUSTOM_INSTRUCTIONS_DIRS` pour le CLI. On le distribue par le script d'arrivée, les dotfiles ou l'outil de gestion des postes. Limite : rien ne garantit que chaque poste l'a bien.
3. **Un fichier court dans chaque dépôt**, limité à ce qui est propre au dépôt : stack, commandes, pièges. C'est le seul niveau lu par toutes les surfaces. Si une partie commune doit y figurer, elle est **générée** depuis un modèle, jamais recopiée à la main : un bot ou une GitHub Action ouvre une PR dans chaque dépôt quand le modèle change.
4. **Les règles qui ne doivent jamais céder** vont dans des **hooks** et dans la **CI**, pas dans des instructions. Une instruction recopiée dans 300 dépôts reste une suggestion ; un hook ou un check obligatoire s'applique. Voir [`hooks-copilot.md`](hooks-copilot.md).

> **À retenir :** la duplication vient surtout de deux choses mal placées. La prose commune va au niveau organisation et utilisateur. Les interdits vont dans les hooks et la CI. Ce qui reste dans chaque dépôt est court et propre au dépôt.

---

## Vérifier ce que Copilot CLI a chargé

- **`/instructions`** affiche les fichiers d'instructions trouvés pour la session, et permet d'activer ou désactiver chacun.
- Une modification d'un fichier d'instructions n'est pas prise en compte dans une session déjà ouverte : il faut en démarrer une nouvelle (par exemple `/new`).
- Dans `.github/copilot-instructions.md`, `AGENTS.md` ou `CLAUDE.md`, une référence `@` vers un chemin absolu ou commençant par `~/` n'est **pas** chargée : le fichier cité doit rester dans le dépôt, ou dans le dossier d'instructions pour les instructions locales.
