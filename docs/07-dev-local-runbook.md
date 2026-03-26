# 07 — Runbook local

## URLs
- Keycloak: http://localhost:8086
- Gateway: http://localhost:8081
- LocalStack: http://localhost:4566

## Build
```bash
./gradlew -p ms-gateway clean build --no-configuration-cache
```

## Token (postman)
POST /realms/arka/protocol/openid-connect/token (password grant)
