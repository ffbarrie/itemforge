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
INSTANCE="26.4(1)"   # Prism instance FOLDER name (see error output if wrong)
# ------------------------------

INSTANCES="$HOME/Library/Application Support/PrismLauncher/instances"
PRISM="$INSTANCES/$INSTANCE"
if [[ ! -f "$PRISM/instance.cfg" ]]; then
  echo "No Prism instance folder named '$INSTANCE'. Instance folders found:" >&2
  for d in "$INSTANCES"/*/; do [[ -f "$d/instance.cfg" ]] && echo "  $(basename "$d")" >&2; done
  echo "Set INSTANCE= at the top of this script to one of those." >&2
  exit 1
fi
if [[ -d "$PRISM/minecraft" ]]; then MODS="$PRISM/minecraft/mods"; else MODS="$PRISM/.minecraft/mods"; fi
mkdir -p "$MODS"
if ! grep -q "net.fabricmc.fabric-loader" "$PRISM/mmc-pack.json" 2>/dev/null; then
  echo "Warning: instance '$INSTANCE' has no Fabric Loader. In Prism: Edit > Version > Install Loader > Fabric." >&2
fi
if ! ls "$MODS"/fabric-api-*.jar >/dev/null 2>&1; then
  echo "Warning: Fabric API not found in $MODS. In Prism: Edit > Mods > Download mods > Fabric API." >&2
fi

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
