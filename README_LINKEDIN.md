# Arka System - Backend Portfolio

[![backend-ci](https://github.com/ebartur/arka-system/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/ebartur/arka-system/actions/workflows/backend-ci.yml)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring WebFlux](https://img.shields.io/badge/Spring-WebFlux-brightgreen.svg)](https://spring.io/projects/spring-framework)
[![Kafka](https://img.shields.io/badge/Event%20Driven-Kafka-black.svg)](https://kafka.apache.org/)
[![Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20Hexagonal-blue.svg)](#arquitectura-de-alto-nivel)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Arka System es una plataforma backend de comercio construida como proyecto de portfolio para demostrar arquitectura limpia, microservicios, eventos, consistencia eventual y calidad automatizada.

El flujo principal resuelve un problema real: coordinar un checkout distribuido sin transacciones distribuidas. La solucion usa saga coreografiada, transactional outbox, consumidores idempotentes, pagos, reservas de stock, refunds compensatorios, reportes y observabilidad local.

## Arquitectura De Alto Nivel

![Diagrama de arquitectura de alto nivel](docs/assets/arka-high-level-architecture.svg)

El diagrama anterior es la version visual para portfolio. El siguiente bloque Mermaid queda como version editable dentro del repositorio.

```mermaid
flowchart LR
  User["Cliente / Backoffice"] --> Gateway["ms-gateway"]
  User --> Auth["Keycloak"]
  Gateway --> Auth

  Gateway --> Catalog["ms-catalog"]
  Gateway --> Inventory["ms-inventory"]
  Gateway --> Orders["ms-orders"]
  Gateway --> Payment["ms-payment"]
  Gateway --> Cart["ms-cart"]
  Gateway --> Reports["ms-reports"]

  Catalog --> CatalogDb[("MongoDB")]
  Cart --> CartDb[("MongoDB")]
  Reports --> ReportsDb[("MongoDB")]
  Inventory --> InventoryDb[("PostgreSQL")]
  Orders --> OrdersDb[("PostgreSQL")]
  Payment --> PaymentDb[("PostgreSQL")]

  Catalog --> Kafka[("Kafka")]
  Orders --> Kafka
  Inventory --> Kafka
  Cart --> Kafka
  Kafka --> Inventory
  Kafka --> Orders
  Kafka --> Reports
  Kafka --> Notifications["ms-notifications"]
  Notifications --> NotificationsDb[("MongoDB")]

  Reports --> S3["LocalStack S3"]
  Metrics["Prometheus / Grafana / Loki"] -. observa .-> Gateway
  Metrics -. observa .-> Orders
  Metrics -. observa .-> Inventory
  Metrics -. observa .-> Reports
```

## Que Demuestra El Proyecto

- Microservicios con base de datos propia y bajo acoplamiento.
- Arquitectura limpia/hexagonal con dominio separado de infraestructura.
- Checkout distribuido con saga coreografiada.
- Transactional outbox para reducir riesgo de eventos perdidos.
- Idempotencia para soportar reintentos sin duplicar efectos.
- APIs reactivas con Spring WebFlux.
- OpenAPI/Swagger con ejemplos, seguridad y errores centralizados.
- Pruebas automatizadas, JaCoCo, PIT mutation testing y Testcontainers.
- CI con GitHub Actions por microservicio.
- Observabilidad local con Prometheus, Grafana, Loki y Promtail.

## Stack Tecnico

| Area | Tecnologias |
| --- | --- |
| Backend | Java 17, Spring Boot, Spring WebFlux |
| Eventos | Kafka, Reactive Commons |
| Persistencia | PostgreSQL/R2DBC, MongoDB reactivo |
| Seguridad | Keycloak, JWT |
| Cloud local | LocalStack S3 |
| Observabilidad | Prometheus, Grafana, Loki, Promtail |
| Calidad | JUnit 5, Mockito, WebTestClient, Testcontainers, JaCoCo, PIT |
| CI/CD | GitHub Actions |

## Flujo Principal

```mermaid
sequenceDiagram
  participant C as Cliente
  participant O as ms-orders
  participant P as ms-payment
  participant K as Kafka
  participant I as ms-inventory
  participant R as ms-reports

  C->>O: Crear orden
  O->>P: Procesar pago
  P-->>O: Pago aprobado
  O->>K: orders.order-created.v1
  K->>I: Reservar stock
  alt Stock disponible
    I->>K: inventory.stock-reserved.v1
    K->>O: Confirmar orden
  else Stock insuficiente
    I->>K: inventory.stock-rejected.v1
    K->>O: Cancelar orden
    O->>P: Refund
  end
  O->>K: orders.status-changed.v1
  K->>R: Actualizar proyeccion de ventas
```

## Calidad Actual

| Servicio | Tests | Fallos | Cobertura usecase | PIT usecase |
| --- | ---: | ---: | ---: | ---: |
| `ms-cart` | 15 | 0 | 85.2% | 97.1% |
| `ms-catalog` | 27 | 0 | 100% | 68.0% |
| `ms-gateway` | 6 | 0 | n/a | n/a |
| `ms-inventory` | 36 | 0 | 77.6% | 85.0% |
| `ms-notifications` | 18 | 0 | 81.1% | 81.5% |
| `ms-orders` | 39 | 0 | 82.2% | 82.3% |
| `ms-payment` | 17 | 0 | 92.9% | 100% |
| `ms-reports` | 22 | 0 | 85.3% | 92.6% |

Total: 180 tests, 0 fallos, 0 errores.

## Evidencia Visual Recomendada

Para publicaciones o destacados de LinkedIn, la secuencia sugerida de capturas es:

- arquitectura de alto nivel;
- Swagger de `ms-orders` o `ms-payment`;
- smoke exitoso con orden `CONFIRMED`;
- smoke compensado con orden `CANCELLED` y pago `REFUNDED`;
- GitHub Actions o reporte de tests;
- report viewer de `ms-reports`.

La guia completa esta en [`docs/capturas-portfolio.md`](docs/capturas-portfolio.md).

## Decisiones De Arquitectura

- No se usa una base de datos compartida: cada microservicio es dueno de sus datos.
- No se usa una transaccion distribuida: la consistencia se logra por eventos y compensaciones.
- No se publica el evento directamente desde el caso de uso: primero se persiste en outbox.
- No se confia en que un evento llegue una sola vez: los consumidores son idempotentes.
- No se deja Swagger como pantalla decorativa: documenta contratos, errores y seguridad.

## Pitch Para Entrevista

> "Arka System es una plataforma backend de microservicios donde implemente un checkout distribuido con saga coreografiada, outbox transaccional e idempotencia. Cada servicio tiene su propia base de datos, se integra por eventos Kafka o APIs bien definidas y esta validado con pruebas, JaCoCo, PIT, Testcontainers y CI. El objetivo fue demostrar criterio backend profesional, no solo construir CRUDs."

## Documentacion Recomendada

- `docs/architecture-c4.md`: vista C4 de contexto, contenedores y saga/outbox.
- `docs/security.md`: resumen de JWT, gateway, roles y OpenAPI.
- `docs/portfolio-calidad-ci.md`: evidencia de calidad, CI y Testcontainers.
- `docs/linkedin-entrevistas.md`: pitch, post de LinkedIn y preguntas de entrevista.
- `docs/capturas-portfolio.md`: checklist de capturas para GitHub y LinkedIn.
- `docs/publicacion-github-linkedin.md`: pasos para publicar el repo y hacerlo publico.
- `docs/adr`: decisiones de arquitectura documentadas.

## Roadmap Profesional

- Formalizar thresholds minimos de JaCoCo y PIT como bloqueo del CI.
- Ampliar Testcontainers a PostgreSQL, Kafka y LocalStack.
- Agregar metricas custom de negocio y dashboards versionados.
- Implementar DLQ visible con retry policy, estado `FAILED` y alertas operativas.
- Integrar proveedor de pago real con webhooks firmados e idempotencia end-to-end.
- Gestionar secretos con un mecanismo real para ambientes productivos.
