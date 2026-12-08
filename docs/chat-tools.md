# Référence des `#` dans le chat Copilot de VS Code

> **Pour qui :** les participants et le formateur, en référence
> **Statut :** v1, établi le 07/12/2026 d'après la page officielle *Tools and context reference* de VS Code
> **Source :** <https://code.visualstudio.com/docs/agents/reference/tools-reference.md> (et <https://code.visualstudio.com/docs/chat/copilot-chat-context.md>). À revérifier avant chaque session.

---

## Comment ça marche

Taper `#` dans la zone de chat ouvre un sélecteur. Il propose deux sortes de références :

- **Les outils** font agir l'agent : lire un fichier, lancer une commande. Exemple : `#search/textSearch` cherche du texte dans les fichiers.
- **Les éléments de contexte** ajoutent une information au message, sans action. Exemple : `#selection` joint le code sélectionné dans l'éditeur.

Le bouton **Add Context** (`+`) ouvre le même sélecteur.

La liste réelle dépend du harnais, des extensions et des serveurs MCP installés : **taper `#` dans le chat pour voir ce qui est disponible**. Citer un outil ne contourne pas ses approbations.

> **Attention, harnais Local et harnais Copilot.** Les noms d'outils ci-dessous sont ceux du **harnais Local**, déprécié et appelé à disparaître. La documentation prévient qu'ils ne correspondent pas forcément aux outils du **harnais Copilot** (celui par défaut). Dans le harnais Copilot :
> - on décrit en langage naturel ce qu'on veut (« cherche X dans le code », « lis cette URL ») et l'agent choisit ses outils ;
> - l'onglet **Tools** montre les outils disponibles.
>
> Seuls les éléments de contexte (fin de page) fonctionnent dans les deux harnais, sauf `#<symbole>`.

---

## Outils

### Lire et chercher dans l'espace de travail

| Référence | Rôle |
|---|---|
| `#read/readFile` | Lire un fichier |
| `#read/problems` | Récupérer les erreurs du panneau **Problems** |
| `#search/changes` | Lister les modifications du gestionnaire de versions |
| `#search/codebase` | Trouver le code pertinent par recherche dans le dépôt |
| `#search/fileSearch` | Trouver des fichiers par motif (glob) |
| `#search/listDirectory` | Lister le contenu d'un dossier |
| `#search/textSearch` | Chercher du texte dans les fichiers |
| `#search/usages` | Trouver les références, implémentations et définitions d'un symbole |

### Modifier les fichiers et les notebooks

| Référence | Rôle |
|---|---|
| `#edit/createDirectory` | Créer un dossier |
| `#edit/createFile` | Créer un fichier |
| `#edit/editFiles` | Modifier des fichiers |
| `#edit/editNotebook` | Modifier un notebook |
| `#read/getNotebookSummary` | Lister les cellules d'un notebook |
| `#read/readNotebookCellOutput` | Lire la sortie d'une cellule |
| `#execute/runNotebookCell` | Exécuter une cellule |

### Lancer des commandes et diagnostiquer les tests

| Référence | Rôle |
|---|---|
| `#execute/createAndRunTask` | Créer et lancer une tâche VS Code (*workspace task*) |
| `#execute/getTerminalOutput` | Récupérer la sortie d'une commande en cours dans le terminal |
| `#execute/runInTerminal` | Lancer une commande dans le terminal intégré |
| `#execute/testFailure` | Récupérer les informations sur les tests en échec |
| `#read/terminalLastCommand` | Récupérer la dernière commande du terminal et sa sortie |
| `#read/terminalSelection` | Récupérer la sélection du terminal |

### Web et GitHub

| Référence | Rôle |
|---|---|
| `#web/fetch` (anciennement `#fetch`) | Lire une page web |
| `#githubRepo` | Recherche sémantique dans un dépôt GitHub (`propriétaire/dépôt`) |
| `#githubTextSearch` | Chercher du texte ou du code dans un dépôt ou une organisation GitHub |

### Déléguer et suivre le travail

| Référence | Rôle |
|---|---|
| `#agent/runSubagent` | Confier une tâche à un sous-agent, dans un contexte isolé |
| `#todos` | Suivre l'avancement avec une liste de tâches |
| `#vscode/askQuestions` | Poser des questions de clarification avec des choix cliquables |

### Configurer le projet et l'éditeur

| Référence | Rôle |
|---|---|
| `#newWorkspace` | Créer un espace de travail |
| `#vscode/extensions` | Chercher des extensions et leurs informations |
| `#vscode/getProjectSetupInfo` | Obtenir les instructions et la configuration pour initialiser un projet |
| `#vscode/installExtension` | Installer une extension |
| `#vscode/runCommand` | Lancer une commande VS Code |
| `#vscode/VSCodeAPI` | Se renseigner sur les fonctionnalités de VS Code et l'API des extensions |

---

## Éléments de contexte

Taper `#` suivi du nom, puis choisir l'élément dans le sélecteur.

| Référence | Contexte joint |
|---|---|
| `#<fichier>` | Un fichier |
| `#<dossier>` | Un dossier |
| `#<symbole>` | Un symbole du code (ouvrir d'abord son fichier). Harnais Local uniquement |
| `#selection` | La sélection en cours dans l'éditeur |

**Pas dans cette liste :**

- **Les extensions et les serveurs MCP** peuvent ajouter leurs propres outils `#`.
- **Les images, les erreurs, les issues et les pull requests GitHub** se joignent avec **Add Context** (`+`), pas avec `#`. Coller l'URL d'une issue ou d'une pull request dans le message la joint aussi.
- **Les pages web** : coller l'URL dans le message suffit, l'agent la lit.
