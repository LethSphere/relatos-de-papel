#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

mkdir -p evidencias/bdd evidencias/capturas evidencias/videos

set +e
npx dotenv -e .env.test -- cucumber-js tests/bdd/features \
  --require tests/bdd/steps/**/*.js \
  --require tests/bdd/support/world.js \
  --require tests/bdd/support/hooks.js \
  --format progress \
  --format json:evidencias/bdd/cucumber-report.json
status=$?
set -e

node tests/bdd/support/generate-report.js || true

exit "$status"
