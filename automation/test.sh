#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

failed=()
for module in applications/*/; do
    name="$(basename "$module")"
    echo "==> Testing $name"
    docker run --rm \
        -v "$PROJECT":/project \
        -v chess-software-maven-repository:/root/.m2 \
        -w "/project/applications/$name" \
        mirror.gcr.io/library/maven:3.9-eclipse-temurin-26 \
        mvn -B test || failed+=("$name")
done

[ ${#failed[@]} -eq 0 ] || { echo "==> Failed: ${failed[*]}"; exit 1; }
echo "==> All tests passed"