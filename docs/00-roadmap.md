# 00 — Roadmap de implementación (lo que estamos haciendo)

## Objetivo (core)
Resolver el problema principal: **sobreventa por concurrencia** (stock negativo por órdenes simultáneas) y dar una base escalable para automatización.

## Fase 0 — Infra local (gratis)
- Docker Compose: Kafka + Kafka UI + Postgres por servicio + Keycloak.
- (Opcional) LocalStack para simular AWS (S3/SQS/Secrets).

## Fase 1 — Seguridad (Keycloak) + Federated Identities (B2B)
- Realm `arka` (broker) + realm `corp-tenant` (IdP simulado).
- Roles por grupos: `ARKA_ADMIN`, `ARKA_WAREHOUSE_MANAGER`, `ARKA_CUSTOMER`.
- Claim plano `roles` en JWT.

## Fase 2 — API Gateway (Spring Cloud Gateway) como escudo
- Valida JWT (issuer Keycloak).
- Autoriza por rutas (roles).
- PRO: allowlist de dominios (B2B).
- PRO: header injection a microservicios.

## Fase 3 — ms-inventory (HU1/HU2) — core 1
- Registrar productos (HU1)
- Cambio de stock atómico (HU2)
- Historial de movimientos
- Eventos/outbox preparado para Kafka

## Fase 4 — ms-orders (HU4) — core 2
- Crear orden (PENDING)
- Saga por eventos
- Idempotencia

## Fase 5 — Notificaciones + reportes (si hay tiempo)
