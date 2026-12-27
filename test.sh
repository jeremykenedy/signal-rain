#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/build/tests"
mkdir -p "$OUT"
javac -source 8 -target 8 -d "$OUT" \
  "$ROOT/src/com/jeremykenedy/signalrain/SignalRainOptions.java" \
  "$ROOT/src/com/jeremykenedy/signalrain/SettingsValues.java" \
  "$ROOT/src/com/jeremykenedy/signalrain/RenderOptions.java" \
  "$ROOT/tests/SignalRainOptionsTest.java"
java -ea -cp "$OUT" com.jeremykenedy.signalrain.SignalRainOptionsTest
python3 -m unittest -v tests.test_installer

javac -source 8 -target 8 -d "$OUT" "$ROOT/src/com/jeremykenedy/signalrain/RenderOptions.java" "$ROOT/tests/RenderOptionsTest.java"
java -ea -cp "$OUT" com.jeremykenedy.signalrain.RenderOptionsTest
