#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

if [[ -f ".env.test" ]]; then
  set -a
  source ".env.test"
  set +a
fi

API_URL="${API_URL:-http://localhost:8080/api}"
OPENAPI_URL="${OPENAPI_URL:-}"
OUT_DIR="$ROOT_DIR/evidencias/security"
mkdir -p "$OUT_DIR"

scan_status=0
scan_scope="API dinamica ${API_URL}"

if [[ -n "$OPENAPI_URL" ]] && curl -fsS "$OPENAPI_URL" >/dev/null 2>&1; then
  scan_scope="API OpenAPI ${OPENAPI_URL}"
  set +e
  docker run --rm -t \
    -v "$OUT_DIR:/zap/wrk:rw" \
    ghcr.io/zaproxy/zaproxy:stable \
    zap-api-scan.py \
    -t "$OPENAPI_URL" \
    -f openapi \
    -J zap-api-report.json \
    -r zap-api-report.html \
    -w zap-api-report.md \
    -I
  scan_status=$?
  set -e
else
  cat <<EOF > "$OUT_DIR/zap-api-note.md"
# Nota de escaneo API

No se detecto un documento OpenAPI accesible en ${OPENAPI_URL:-"(sin configurar)"}.
Se ejecuto un escaneo dinamico baseline contra ${API_URL}.
EOF

  set +e
  docker run --rm -t \
    -v "$OUT_DIR:/zap/wrk:rw" \
    ghcr.io/zaproxy/zaproxy:stable \
    zap-baseline.py \
    -t "$API_URL" \
    -J zap-api-report.json \
    -r zap-api-report.html \
    -w zap-api-report.md \
    -I
  scan_status=$?
  set -e
fi

node tests/security/summarize-zap-report.js \
  "$OUT_DIR/zap-api-report.json" \
  "$OUT_DIR/zap-api-summary.md" \
  "$scan_scope" || true

exit "$scan_status"
