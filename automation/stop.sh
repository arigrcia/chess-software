#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

PIDS=data/services.pid

[ -f "$PIDS" ] || { echo "No services running"; exit 0; }

while read -r pid; do
    kill "$pid" 2>/dev/null || true
done < "$PIDS"
rm "$PIDS"

echo "==> Services stopped"