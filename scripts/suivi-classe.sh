#!/usr/bin/env bash
# =====================================================================
#  Tableau de suivi de la classe (outil FORMATEUR).
#  Récupère le dépôt de chaque participant et lance sa vérification des TPs.
#
#  1. Remplir un fichier classe.txt, une ligne par participant :
#        Nom Prénom ; https://github.com/<identifiant>/shopflow
#  2. ./scripts/suivi-classe.sh classe.txt
#  Relancer la commande à tout moment : elle récupère les derniers push.
# =====================================================================
set -u
FICHIER="${1:-classe.txt}"
[ -f "$FICHIER" ] || { echo "Fichier $FICHIER introuvable (voir l'en-tête du script)."; exit 1; }
cd "$(dirname "$0")/.."
DIR=.suivi; mkdir -p "$DIR"
grep -qx ".suivi/" .gitignore 2>/dev/null || echo ".suivi/" >> .gitignore

printf "%-22s" "Participant"; for n in $(seq 1 12); do printf "%-4s" "T$n"; done; printf "%-7s %-17s %s\n" "Score" "Dernier commit" "Rattrapages"
printf -- "-%.0s" $(seq 1 110); echo

while IFS=';' read -r NOM URL || [ -n "$NOM" ]; do
  NOM=$(echo "$NOM" | xargs); URL=$(echo "${URL:-}" | xargs)
  [ -z "$NOM" ] && continue
  case "$NOM" in \#*) continue ;; esac
  [ -z "$URL" ] && { printf "%-22s %s\n" "${NOM:0:21}" "URL manquante"; continue; }
  SLUG=$(echo "$URL" | sed -E 's#https?://github.com/##; s#\.git$##; s#[^A-Za-z0-9]+#_#g')
  D="$DIR/$SLUG"
  if [ -d "$D/.git" ]; then
    git -C "$D" fetch -q --depth 200 origin 2>/dev/null && git -C "$D" reset -q --hard FETCH_HEAD 2>/dev/null || { printf "%-22s %s\n" "${NOM:0:21}" "récupération impossible"; continue; }
  else
    GIT_TERMINAL_PROMPT=0 git clone -q --depth 200 "$URL" "$D" 2>/dev/null || { printf "%-22s %s\n" "${NOM:0:21}" "dépôt inaccessible (privé ? URL ?)"; continue; }
  fi
  printf "%-22s" "${NOM:0:21}"
  if [ -x "$D/scripts/verifier-tp.sh" ] || [ -f "$D/scripts/verifier-tp.sh" ]; then
    RES=$(bash "$D/scripts/verifier-tp.sh" all 2>/dev/null)
  else
    RES=""
  fi
  SCORE=0
  for n in $(seq 1 12); do
    if echo "$RES" | grep -q "| TP$n | ✅ |"; then printf "%-4s" "✅"; SCORE=$((SCORE+1)); else printf "%-4s" "·"; fi
  done
  LAST=$(git -C "$D" log -1 --format='%cd' --date=format:'%d/%m %H:%M' 2>/dev/null)
  RATT=$(git -C "$D" log --format=%s 2>/dev/null | sed -nE 's/^Rattrapage : solution du TP([0-9]+).*/\1/p' | sort -n | tr '\n' ' ')
  printf "%-7s %-17s %s\n" "$SCORE/12" "$LAST" "${RATT:-—}"
done < "$FICHIER"
echo
echo "✅ = TP validé · Rattrapages = TP récupérés avec ./scripts/rattraper.sh"
