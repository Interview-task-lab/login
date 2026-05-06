#!/bin/bash
# ==============================
# Appium Unified Starter (Local Only, File-Less)
# ==============================
set -euo pipefail

IS_ANDROID=$1
REQUESTED_TAG=$2

if [ "$IS_ANDROID" = "true" ]; then
  APPIUM_PORT=4725
else
  APPIUM_PORT=4726
fi

case "$IS_ANDROID" in
  true)  echo "🤖 Starting Android session..." ;;
  false) echo "🍎 Starting iOS session..." ;;
  *) echo "❌ IS_ANDROID must be true or false"; exit 1 ;;
esac

BASE_DIR="$(cd "$(dirname "$0")" && pwd)"
EMULATOR_SCRIPT="$BASE_DIR/start-emulator.sh"

LOCAL_HOST="127.0.0.1"
LOCAL_PATH="/wd/hub"

DEVICE_DIR="$BASE_DIR/../src/test/resources/deviceConfig"
DEVICE_FILE=$([ "$IS_ANDROID" = "true" ] && echo "$DEVICE_DIR/android.json" || echo "$DEVICE_DIR/ios.json")

# ------------------------------
# Dynamic wait
# ------------------------------
wait_for_port() {
  local HOST=$1
  local PORT=$2
  local NAME=$3
  local TIMEOUT=${4:-30}
  local attempt=0
  local elapsed=0

  while [ $elapsed -lt $TIMEOUT ]; do
    if nc -z "$HOST" "$PORT" 2>/dev/null; then
      echo "   ✅ $NAME ready on $PORT after ${elapsed}s"
      return 0
    fi
    local wait=$((2**attempt))
    [ $wait -gt 5 ] && wait=5
    sleep $wait
    elapsed=$((elapsed+wait))
    attempt=$((attempt+1))
  done
  echo "   ❌ $NAME not ready on $PORT within ${TIMEOUT}s"
  return 1
}

# ------------------------------
# Android helpers
# ------------------------------
adb_devices_safe() {
  adb devices 2>/dev/null || {
    sleep 1
    adb devices 2>/dev/null
  }
}

normalize() { echo "$1" | tr '[:upper:]' '[:lower:]' | tr -d '_ '; }

resolve_android_udid_by_avd() {
  local AVD_NAME="$1"
    for d in $(adb_devices_safe | awk 'NR>1 && $1 ~ /emulator-/ {print $1}'); do
    local avd=$(adb -s "$d" emu avd name 2>/dev/null | tr -d '\r\n' | sed 's/OK$//' | xargs)
    if [ "$(normalize "$avd")" = "$(normalize "$AVD_NAME")" ]; then echo "$d"; return; fi
  done
  echo ""
}

ensure_android_emulator() {
  local TAG="$1"
  bash "$EMULATOR_SCRIPT" "$TAG" || return 1
  return 0
}

# ==============================
# Local Mode
# ==============================
start_local() {
  echo "💻 LOCAL mode enabled ($([ "$IS_ANDROID" = "true" ] && echo "Android" || echo "iOS")) → Port=$APPIUM_PORT"
  
  # 1) Selection by TAG
  if [ -n "$REQUESTED_TAG" ]; then
    BASE_DEVICE=$(jq -c ".[] | select(.tag==\"$REQUESTED_TAG\")" "$DEVICE_FILE")
  else
    BASE_DEVICE=$(jq -c ".[0]" "$DEVICE_FILE")
  fi

  [ -z "$BASE_DEVICE" ] || [ "$BASE_DEVICE" = "null" ] && { echo "❌ Cannot find device with tag=$REQUESTED_TAG in $DEVICE_FILE"; exit 1; }

  TAG=$(echo "$BASE_DEVICE" | jq -r '.tag')
  DEVICE_NAME=$(echo "$BASE_DEVICE" | jq -r '."appium:deviceName"')
  JSON_UDID=$(echo "$BASE_DEVICE" | jq -r '."appium:udid"')

  # 2) Mandatory Hardware Verification
  if [ "$IS_ANDROID" = "true" ]; then
    ensure_android_emulator "$TAG" || { echo "❌ Emulator failed for tag=$TAG"; exit 1; }
    UDID=$(resolve_android_udid_by_avd "$DEVICE_NAME")
    [ -z "$UDID" ] && { echo "❌ Cannot resolve UDID for $DEVICE_NAME"; exit 1; }
  else
    UDID="$JSON_UDID"; [ -z "$UDID" ] || [ "$UDID" = "null" ] && UDID="simulator_0"
    echo "🍎 Ensuring iOS Simulator is active: $DEVICE_NAME ($UDID) ..."
    xcrun simctl boot "$UDID" 2>/dev/null || true
    open -a Simulator 2>/dev/null || true
  fi

  # 3) Appium Server Idempotency
  if nc -z "$LOCAL_HOST" "$APPIUM_PORT" 2>/dev/null; then
    echo "⏭️ Appium already running on $APPIUM_PORT. Skipping server start."
  else
    WDA_PORT=8101
    echo "🚀 Starting Appium on $APPIUM_PORT for $DEVICE_NAME ($UDID) ..."

    if [ "$IS_ANDROID" = "true" ]; then
      appium --address "$LOCAL_HOST" --port "$APPIUM_PORT" --base-path "$LOCAL_PATH" \
        --relaxed-security --session-override \
        > /dev/null 2>&1 &
    else
      appium --address "$LOCAL_HOST" --port "$APPIUM_PORT" --base-path "$LOCAL_PATH" \
        --relaxed-security --session-override \
        --default-capabilities "{\"appium:wdaLocalPort\":$WDA_PORT}" \
        > /dev/null 2>&1 &
    fi
    wait_for_port "$LOCAL_HOST" "$APPIUM_PORT" "Appium" 20 || exit 1
  fi

  echo "✅ Ready: $DEVICE_NAME ($UDID) on $APPIUM_PORT"
}

# ==============================
# Dispatcher
# ==============================
start_local