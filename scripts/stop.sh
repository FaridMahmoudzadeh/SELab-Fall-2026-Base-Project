#!/usr/bin/env sh
set -eu

ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
PORT="${SERVER_PORT:-8080}"
PIDFILE="$ROOT/.run/selab.pid"

stop_pid() {
  PID="$1"
  if [ -z "$PID" ]; then
    return 1
  fi
  kill "$PID" 2>/dev/null || return 1
  i=0
  while kill -0 "$PID" 2>/dev/null && [ "$i" -lt 20 ]; do
    sleep 1
    i=$((i + 1))
  done
  if kill -0 "$PID" 2>/dev/null; then
    kill -9 "$PID" 2>/dev/null || true
  fi
  echo "Stopped PID $PID."
  return 0
}

if [ -f "$PIDFILE" ]; then
  PID=$(cat "$PIDFILE" 2>/dev/null || true)
  rm -f "$PIDFILE"
  if stop_pid "$PID"; then
    exit 0
  fi
fi

if command -v lsof >/dev/null 2>&1; then
  PIDS=$(lsof -ti tcp:"$PORT" 2>/dev/null || true)
  if [ -n "$PIDS" ]; then
    for PID in $PIDS; do
      stop_pid "$PID"
    done
    exit 0
  fi
fi

echo "No application process was found (port $PORT)."
