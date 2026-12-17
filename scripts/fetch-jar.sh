#!/usr/bin/env bash
# Downloads the newest ItemForge jar from GitHub and installs it into a Prism Launcher instance.
#
# Usage:
#   scripts/fetch-jar.sh            # jar from the latest successful build on main (every push)
#   scripts/fetch-jar.sh release    # jar from the latest GitHub Release (tagged versions)
#
# Needs the GitHub CLI, signed in once:  brew install gh && gh auth login
set -euo pipefail

# ---- edit these two lines ----
REPO="ffbarrie/itemforge"
INSTANCE="26.4"   # Prism instance name, as shown in Prism
# ------------------------------

PRISM="$HOME/Library/Application Support/PrismLauncher/instances/$INSTANCE"
if [[ -d "$PRISM/minecraft" ]]; then MODS="$PRISM/minecraft/mods"; else MODS="$PRISM/.minecraft/mods"; fi
mkdir -p "$MODS"

TMP=$(mktemp -d)
trap 'rm -rf "$TMP"' EXIT

if [[ "${1:-}" == "release" ]]; then
  gh release download --repo "$REPO" --pattern '*.jar' --dir "$TMP"
else
  RUN_ID=$(gh run list --repo "$REPO" --workflow build --branch main --status success \
             --limit 1 --json databaseId --jq '.[0].databaseId')
  [[ -n "$RUN_ID" ]] || { echo "No successful build on main yet." >&2; exit 1; }
  gh run download "$RUN_ID" --repo "$REPO" --name Artifacts --dir "$TMP"
fi

JAR=$(find "$TMP" -name 'itemforge-*.jar' ! -name '*-sources.jar' | head -1)
[[ -n "$JAR" ]] || { echo "No jar found in download." >&2; exit 1; }

rm -f "$MODS"/itemforge-*.jar          # remove the old version so two don't load
cp "$JAR" "$MODS/"
echo "Installed $(basename "$JAR") -> $MODS"
