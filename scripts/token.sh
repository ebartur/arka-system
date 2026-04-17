#!/usr/bin/env bash
set -euo pipefail
REALM="${REALM:-arka}"
CLIENT_ID="${CLIENT_ID:-arka-test-client}"
USERNAME="${USERNAME:-tester}"
PASSWORD="${PASSWORD:-Test12345*}"
TOKEN_URL="http://localhost:8086/realms/${REALM}/protocol/openid-connect/token"
curl -s -X POST "$TOKEN_URL" -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=${CLIENT_ID}" -d "grant_type=password" -d "username=${USERNAME}" -d "password=${PASSWORD}"
echo ""
