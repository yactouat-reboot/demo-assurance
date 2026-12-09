#!/usr/bin/env bash
# Hook preToolUse : refuse quelques commandes destructrices lancées dans le terminal par l'agent.
# Branché pour tous les agents, sous-agents compris, par .github/hooks/bloquer-commandes-dangereuses.json.
# Entrée : le JSON de l'appel d'outil, sur l'entrée standard (format relevé au test d'installation du 01/12/2026) :
#   {"toolName":"powershell","toolArgs":{"command":"git push --force"}, …}
# Refus : on écrit {"permissionDecision":"deny",...} sur la sortie standard.
# Accord : on n'écrit rien et on sort avec le code 0.
# ⚠️ Un garde-fou, pas une barrière étanche : un motif se contourne (rm -r -f, git push origin +main…).
# Il réduit le risque, il ne remplace ni l'approbation Manual ni la relecture.

entree="$(cat)"

# Seuls les appels au terminal nous intéressent (toolName "powershell" sous Windows).
if ! printf '%s' "$entree" | grep -Eq '"toolName"[[:space:]]*:[[:space:]]*"(powershell|bash)"'; then
  exit 0
fi

texte="$(printf '%s' "$entree" | tr '[:upper:]' '[:lower:]')"

refuser() {
  printf '{"permissionDecision":"deny","permissionDecisionReason":"%s"}\n' "$1"
  exit 0
}

case "$texte" in
  *"rm -rf"*|*"rm -fr"*)                  refuser "Suppression récursive interdite. Demander à un humain." ;;
  *"remove-item"*"-recurse"*)             refuser "Suppression récursive interdite. Demander à un humain." ;;
  *"git push"*"--force"*|*"git push -f"*) refuser "Force-push interdit. Demander à un humain." ;;
  *"git reset --hard"*)                   refuser "git reset --hard interdit. Demander à un humain." ;;
esac

exit 0
