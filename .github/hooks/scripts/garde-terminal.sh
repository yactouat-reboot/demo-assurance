#!/usr/bin/env bash
# Garde-fou du terminal pour un hook preToolUse (hooks en preview : voir reference-harnais-copilot.md).
# Le hook reçoit sur l'entrée standard un JSON décrivant l'appel d'outil ; on en extrait la commande.
#
# Branché pour tous les agents par .github/hooks/bloquer-commandes-dangereuses.json, sans argument :
# le mode est choisi d'après l'agent qui fait l'appel (champ "agentType" du JSON).
#   lecture-seule pour l'agent reviewer : n'autorise que git diff/status/log/show et les commandes de test
#   dangereux     pour tous les autres : refuse les commandes destructrices (suppression récursive,
#                 force-push, reset --hard...)
# Un argument (lecture-seule ou dangereux) force le mode : c'est ce qu'on fait pour le tester à la main.
# Pourquoi pas un hook dans l'en-tête du reviewer (champ hooks:) : au test d'installation du 01/12/2026,
# il ne s'est pas déclenché, alors que le hook de .github/hooks/ voit aussi les appels des sous-agents.
#
# Pour encadrer un autre agent en lecture seule, ajouter son nom dans agents_lecture_seule ci-dessous.
#
# Pour refuser, le script écrit sur la sortie standard :
#   {"permissionDecision":"deny","permissionDecisionReason":"..."}
# Pour autoriser, il n'écrit rien et sort avec le code 0.
# Format relevé au test d'installation du 01/12/2026 (VS Code, harnais Copilot, Windows) :
#   {"sessionId":"…","cwd":"…","toolName":"powershell","toolArgs":{"command":"git --no-pager diff; git log -5", …},
#    "agentType":"reviewer", …}
# Sous Windows, l'outil de terminal est PowerShell (toolName "powershell") ; l'agent enchaîne souvent
# plusieurs commandes avec ; et ajoute --no-pager. Le script cherche le champ "command" dans tout le JSON.
# ⚠️ Ce n'est pas une barrière étanche : une commande qui contient des guillemets échappés (\")
# n'est lue que jusqu'au premier guillemet, et un motif se contourne. Il réduit le risque, il ne
# remplace ni l'approbation Manual ni la relecture.
set -u

agents_lecture_seule='reviewer'

entree="$(cat)"

mode="${1:-}"
if [ -z "$mode" ]; then
  agent="$(printf '%s' "$entree" | sed -n 's/.*"agentType"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' | head -n 1)"
  mode=dangereux
  for a in $agents_lecture_seule; do
    if [ "$agent" = "$a" ]; then mode=lecture-seule; fi
  done
fi

# Extraction de la valeur du champ "command" (JSON brut ou JSON échappé dans toolArgs).
commande="$(printf '%s' "$entree" \
  | sed -n 's/.*\\\{0,1\}"command\\\{0,1\}"[[:space:]]*:[[:space:]]*\\\{0,1\}"\([^"\\]*\).*/\1/p' \
  | head -n 1)"

# Pas de commande dans l'appel : ce n'est pas un outil de terminal, on laisse passer.
if [ -z "$commande" ]; then
  exit 0
fi

refuser() {
  printf '{"permissionDecision":"deny","permissionDecisionReason":"%s"}\n' "$1"
  exit 0
}

if [ "$mode" = "lecture-seule" ]; then
  # L'agent enchaîne souvent plusieurs commandes (« git status; git diff ») : on découpe sur ; && ||
  # et chaque morceau doit être autorisé. Le reste (tube, redirection, sous-commande) est refusé.
  morceaux="$(printf '%s' "$commande" | sed 's/&&/\n/g; s/||/\n/g; s/;/\n/g')"
  case "$morceaux" in
    *"|"*|*">"*|*"<"*|*"&"*|*'$('*|*'`'*) refuser "Tube, redirection ou sous-commande interdits pour le reviewer." ;;
  esac
  while IFS= read -r morceau; do
    # Espaces de début et de fin retirés, option --no-pager ignorée (git --no-pager diff = git diff).
    morceau="$(printf '%s' "$morceau" | sed 's/^[[:space:]]*//; s/[[:space:]]*$//; s/^git --no-pager /git /')"
    case "$morceau" in
      "") ;;
      "git diff"*|"git status"*|"git log"*|"git show"*) ;;
      "mvn "*test*|"mvn "*liquibase:updateSQL*|"pnpm --dir front test"*|"pnpm --dir front type-check"*|"pnpm --dir front lint"*) ;;
      *) refuser "Reviewer en lecture seule : seules les commandes git diff, status, log, show et les tests sont autorisées." ;;
    esac
  done <<EOF
$morceaux
EOF
  exit 0
fi

# mode dangereux
minuscules="$(printf '%s' "$commande" | tr '[:upper:]' '[:lower:]')"
if printf '%s' "$minuscules" | grep -Eq 'rm[[:space:]]+(-[a-z]*r[a-z]*f|-[a-z]*f[a-z]*r|--recursive|.*-[a-z]*r.*[[:space:]]-[a-z]*f|.*-[a-z]*f.*[[:space:]]-[a-z]*r)'; then
  refuser "Suppression récursive forcée interdite (rm -rf). Demander à un humain."
fi
# Sous Windows, le terminal de l'agent est PowerShell : Remove-Item -Recurse (ou ses alias rm, del, rd, rmdir, ri).
if printf '%s' "$minuscules" | grep -Eq '(remove-item|(^|[[:space:];&|])(rm|del|rd|rmdir|ri))[[:space:]].*-r(ecurse)?([[:space:]]|$)'; then
  refuser "Suppression récursive interdite (Remove-Item -Recurse). Demander à un humain."
fi
if printf '%s' "$minuscules" | grep -Eq 'git[[:space:]]+push.*(--force|[[:space:]]-f([[:space:]]|$)|[[:space:]]\+[^[:space:]]+)'; then
  refuser "Force-push interdit. Demander à un humain."
fi
if printf '%s' "$minuscules" | grep -Eq 'git[[:space:]]+(reset[[:space:]]+--hard|clean[[:space:]]+-[a-z]*f)'; then
  refuser "Commande git destructrice interdite (reset --hard, clean -f). Demander à un humain."
fi
if printf '%s' "$minuscules" | grep -Eq 'drop[[:space:]]+(table|database|schema)|truncate[[:space:]]+table'; then
  refuser "Instruction SQL destructrice interdite."
fi
if printf '%s' "$minuscules" | grep -Eq '(curl|wget)[^|]*\|[[:space:]]*(sudo[[:space:]]+)?(ba|z)?sh'; then
  refuser "Exécuter un script téléchargé sans le relire est interdit (curl | sh)."
fi
exit 0
