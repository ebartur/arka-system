#!/usr/bin/env bash
set -euo pipefail
docker compose up -d
echo "Keycloak: http://localhost:8086"
echo "Gateway:  http://localhost:8081"
echo "LocalStack: http://localhost:4566"
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
