#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT/backend"

PORT="${SERVER_PORT:-8080}"
JAR="target/selab-0.1.0.jar"
PIDFILE="$ROOT/.run/selab.pid"

if [ -f "$PIDFILE" ]; then
  OLD_PID=$(cat "$PIDFILE" 2>/dev/null || true)
  if [ -n "${OLD_PID:-}" ] && kill -0 "$OLD_PID" 2>/dev/null; then
    echo "The application is already running (PID $OLD_PID)."
    exit 0
  fi
  rm -f "$PIDFILE"
fi

if [ ! -f "$JAR" ]; then
  echo "Building the application..."
  ./mvnw -DskipTests package
fi

mkdir -p "$ROOT/.run"
nohup java -jar "$JAR" > "$ROOT/.run/app.log" 2>&1 &
NEW_PID=$!
echo "$NEW_PID" > "$PIDFILE"

echo "Started the application (PID $NEW_PID)."
echo "Open http://localhost:$PORT"
