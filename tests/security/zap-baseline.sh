#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

if [[ -f ".env.test" ]]; then
  set -a
  source ".env.test"
  set +a
fi

WEB_URL="${WEB_URL:-http://localhost:5173}"
OUT_DIR="$ROOT_DIR/evidencias/security"
mkdir -p "$OUT_DIR"

set +e
docker run --rm -t \
  -v "$OUT_DIR:/zap/wrk:rw" \
  ghcr.io/zaproxy/zaproxy:stable \
  zap-baseline.py \
  -t "$WEB_URL" \
  -J zap-web-report.json \
  -r zap-web-report.html \
  -w zap-web-report.md \
  -I
status=$?
set -e

node tests/security/summarize-zap-report.js \
  "$OUT_DIR/zap-web-report.json" \
  "$OUT_DIR/zap-web-summary.md" \
  "Frontend ${WEB_URL}" || true

exit "$status"
