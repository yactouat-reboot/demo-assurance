#!/usr/bin/env bash
# Vérifie les conventions d'un contrôleur REST de assurance-api.
# Usage : bash .agents/skills/ajouter-endpoint/verifier-endpoint.sh NomDuControleur
# Code de sortie : 0 si tout est conforme, 1 sinon.
set -u

nom="${1:-}"
if [ -z "$nom" ]; then
  echo "Usage : $0 NomDuControleur (ex. ContratController)" >&2
  exit 2
fi

racine="$(cd "$(dirname "$0")/../../.." && pwd)"
dossier_api="$racine/assurance-api/src"
controleur="$(find "$dossier_api/main" -name "$nom.java" | head -n 1)"
test_controleur="$(find "$dossier_api/test" -name "${nom}Test.java" | head -n 1)"
erreurs=0

echec() {
  echo "ECHEC : $1"
  erreurs=$((erreurs + 1))
}

[ -n "$controleur" ] || { echo "ECHEC : $nom.java introuvable dans assurance-api/src/main"; exit 1; }

grep -q "@RestController" "$controleur" || echec "$nom n'est pas annoté @RestController"

# 1. chaque @RequestBody est précédé de @Valid
if grep -n "@RequestBody" "$controleur" | grep -v "@Valid" > /dev/null; then
  echec "un @RequestBody n'est pas validé (@Valid manquant)"
fi

# 2. pas de logique métier dans le contrôleur : pas de boucle, pas de calcul sur montants
if grep -nE "\b(for|while)\s*\(|BigDecimal\.|\.multiply\(|\.divide\(|\.add\(" "$controleur" > /dev/null; then
  echec "logique ou calcul détecté dans le contrôleur : la déplacer dans le service"
fi

# 3. pas de double / float pour un montant
if grep -nE "\b(double|float|Double|Float)\b" "$controleur" > /dev/null; then
  echec "double ou float dans le contrôleur : utiliser BigDecimal"
fi

# 4. pas d'objet du domaine renvoyé tel quel : les retours passent par un DTO
if grep -nE "public\s+(List<)?(Contrat|Devis|Sinistre)>?\s+\w+\(" "$controleur" > /dev/null; then
  echec "le contrôleur renvoie un objet du domaine : renvoyer un DTO"
fi

# 5. la conversion passe par un mapper, pas par un new XxxDto(...) écrit à la main
if grep -nE "new [A-Za-z]+Dto\(" "$controleur" > /dev/null; then
  echec "DTO construit à la main dans le contrôleur : utiliser un mapper MapStruct"
fi

# 6. un test @WebMvcTest existe
if [ -z "$test_controleur" ]; then
  echec "aucun test ${nom}Test.java dans assurance-api/src/test"
elif ! grep -q "@WebMvcTest" "$test_controleur"; then
  echec "${nom}Test n'utilise pas @WebMvcTest"
fi

if [ "$erreurs" -eq 0 ]; then
  echo "OK : $nom respecte les conventions (validation, pas de logique, DTO via mapper, test @WebMvcTest)."
  exit 0
fi
echo "$erreurs problème(s) à corriger."
exit 1
