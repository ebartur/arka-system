#!/usr/bin/env bash
set -euo pipefail
GW="${GW:-http://localhost:8081}"
TOKEN_JSON=$(./scripts/token.sh)
ACCESS_TOKEN=$(echo "$TOKEN_JSON" | python -c "import sys,json; print(json.load(sys.stdin)['access_token'])")
echo "Sin token (debe 401):"
curl -s -o /dev/null -w "%{http_code}\n" "$GW/api/v1/inventory/test"
echo "Con token (inventory):"
curl -s -o /dev/null -w "%{http_code}\n" -H "Authorization: Bearer $ACCESS_TOKEN" "$GW/api/v1/inventory/test"
