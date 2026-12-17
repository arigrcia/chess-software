#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEPARATOR=";" ;;
    *) SEPARATOR=":" ;;
esac

echo "==> Building chess-client"
docker run --rm \
    -v "$PROJECT":/project \
    -v chess-software-maven-repository:/root/.m2 \
    -w /project/applications/chess-client \
    mirror.gcr.io/library/maven:3.9-eclipse-temurin-26 \
    mvn -B -q package -DskipTests dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency

echo "==> Starting chess-client"
cd applications/chess-client
java -cp "target/classes${SEPARATOR}target/dependency/*" software.ulpgc.chess.infrastructure.Main