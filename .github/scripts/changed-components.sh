#!/usr/bin/env bash
# Prints which components a change touches, one "name=true|false" per line.
# Usage: changed-components.sh <base-commit> <head-commit>
# If the base is missing (new branch, force push), every component is selected.
set -euo pipefail

base="${1:-}"
head="${2:?head commit is required}"

all=false
files=""
if [[ -z "$base" || "$base" =~ ^0+$ ]] || ! git cat-file -e "${base}^{commit}" 2>/dev/null; then
  all=true
else
  # --no-renames: moving a file out of a component also counts as changing it.
  files="$(git -c core.quotePath=false diff --name-only --no-renames "$base" "$head")"
fi

touches() {
  if [[ "$all" == true ]] || grep -qE "$1" <<<"$files"; then
    echo true
  else
    echo false
  fi
}

# A change to the CI itself is checked against every component.
if [[ "$(touches '^\.github/(workflows|scripts)/')" == true ]]; then
  all=true
fi

echo "firmware=$(touches '^STM-L476-FreeRTOS/')"
echo "esp32=$(touches '^ESP/')"
echo "backend=$(touches '^garden-backend/')"
echo "frontend=$(touches '^garden-frontend/')"
