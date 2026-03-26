# 02 — Arquitectura de alto nivel (recomendada)

## Microservicios (por dominio)
- ms-gateway (API Gateway + Auth)
- Keycloak (Auth/SSO B2B)
- ms-inventory
- ms-orders
- ms-payment (opcional)
- ms-notifications
- ms-reports
- ms-catalog (CQRS read)
- ms-cart (abandono)

## EDA + Saga
- Saga por eventos para registrar orden sin sobreventa.
- Outbox para consistencia DB+evento.

## Bases de datos
- Demo realista: **Postgres por servicio** (aislamiento total).
- Alternativa rápida: Postgres único con schemas por servicio.

## Diagrama
![Arka arquitectura](assets/arka-architecture-diagram.png)
