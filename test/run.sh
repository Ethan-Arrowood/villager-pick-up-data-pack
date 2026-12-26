#!/bin/bash
# Runs the pack's tests using the Minecraft version installed by the official launcher (macOS paths by default).
set -euo pipefail
VERSION="${VERSION:-26.4.1}"
MC="${MC_DIR:-$HOME/Library/Application Support/minecraft}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAVA_BIN="${JAVA_BIN:-$MC/runtime/java-runtime-epsilon/mac-os-arm64/java-runtime-epsilon/jre.bundle/Contents/Home/bin}"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

CP="$MC/versions/$VERSION/$VERSION.jar:$(python3 - "$MC" "$VERSION" <<'PY'
import json, os, sys
mc, version = sys.argv[1:]
libs = json.load(open(f"{mc}/versions/{version}/{version}.json"))["libraries"]
paths = [f"{mc}/libraries/{l['downloads']['artifact']['path']}" for l in libs if "artifact" in l.get("downloads", {})]
print(":".join(p for p in paths if os.path.exists(p)))
PY
)"

mkdir -p "$WORK/packs" "$WORK/classes"
"$ROOT/build.sh"
cp "$ROOT/villager-pick-up.zip" "$WORK/packs/"
cp -R "$ROOT/test/pack" "$WORK/packs/tests"
"$JAVA_BIN/javac" -nowarn -cp "$CP" -d "$WORK/classes" "$ROOT/test/PickupTests.java"
cd "$WORK"
"$JAVA_BIN/java" -cp "$WORK/classes:$CP" PickupTests --packs "$WORK/packs" --universe "$WORK/world" --tests 'villager_pickup_test:*'
