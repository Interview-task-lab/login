#!/bin/bash

# ==============================
# Appium Unified Cleanup
# ==============================
set -uo pipefail

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
APPIUM_PORT=4725

stop_port() {
  local PORT=$1
  local NAME=$2
  
  local PIDS=$(lsof -ti:"$PORT" 2>/dev/null)
  if [ -n "$PIDS" ]; then
    echo "🛑 Stopping $NAME on port $PORT (PIDs: $PIDS)"
    echo "$PIDS" | xargs kill -9 2>/dev/null || true
    echo "✅ $NAME processes terminated"
  else
    echo "ℹ️ No process found on port $PORT ($NAME)"
  fi
}

stop_local() {
  echo "🛑 Stopping all Appium services and devices..."

  # 1) Appium Server
  stop_port 4725 "Appium Server (Android)"
  stop_port 4726 "Appium Server (iOS)"

  # 2) iOS Simulators
  echo "🍎 Cleaning up iOS Simulators..."
  xcrun simctl shutdown booted 2>/dev/null || true
  pgrep -f "Simulator.app" 2>/dev/null | xargs kill -9 2>/dev/null || true
  pgrep -f "WebDriverAgentRunner|xctest" 2>/dev/null | xargs kill -9 2>/dev/null || true

  # 3) Android Emulators
  echo "🤖 Cleaning up Android Emulators..."
  pgrep -f "emulator" 2>/dev/null | xargs kill -9 2>/dev/null || true
  pgrep -f "qemu-system" 2>/dev/null | xargs kill -9 2>/dev/null || true
  adb kill-server >/dev/null 2>&1 || true

  echo "🎉 Local cleanup finished."
}

stop_local

echo "✅ Stop-All completed successfully."
exit 0