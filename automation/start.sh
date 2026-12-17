#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
PROJECT="$(pwd -W 2>/dev/null || pwd)"
export MSYS_NO_PATHCONV=1

SERVICES=(user-service room-service game-service)
PIDS=data/services.pid

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*) SEPARATOR=";" ;;
    *) SEPARATOR=":" ;;
esac

[ ! -f "$PIDS" ] || { echo "Services already running, run automation/stop.sh first"; exit 1; }
mkdir -p data/logs

for name in "${SERVICES[@]}"; do
    echo "==> Building $name"
    docker run --rm \
        -v "$PROJECT":/project \
        -v chess-software-maven-repository:/root/.m2 \
        -w "/project/applications/$name" \
        mirror.gcr.io/library/maven:3.9-eclipse-temurin-26 \
        mvn -B -q package -DskipTests dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency
done

for name in "${SERVICES[@]}"; do
    echo "==> Starting $name (log in data/logs/$name.log)"
    nohup java -cp "applications/$name/target/classes${SEPARATOR}applications/$name/target/dependency/*" \
        software.ulpgc.chess.infrastructure.Main > "data/logs/$name.log" 2>&1 &
    echo "$!" >> "$PIDS"
done

echo "==> Services started: users 8081, rooms 8082, games 8083"