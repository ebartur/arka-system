# Arka System

[![backend-ci](https://github.com/ebartur/arka-system/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/ebartur/arka-system/actions/workflows/backend-ci.yml)
[![Java 17](https://img.shields.io/badge/Java-17-orange.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-WebFlux-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kafka](https://img.shields.io/badge/Event%20Driven-Kafka-black.svg)](https://kafka.apache.org/)
[![Arquitectura](https://img.shields.io/badge/Arquitectura-Clean%20%2B%20Hexagonal-blue.svg)](#arquitectura)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Arka System es un proyecto backend tipo portfolio para una plataforma de comercio basada en microservicios y eventos. El proyecto demuestra arquitectura limpia, APIs reactivas, Kafka, saga coreografiada, transactional outbox, consumidores idempotentes, documentacion OpenAPI, observabilidad y quality gates automatizados.

El escenario principal es facil de explicar, pero tecnicamente completo: crear productos, reservar stock, cobrar pagos, confirmar o compensar ordenes, notificar usuarios y construir reportes de ventas sin compartir bases de datos entre microservicios.

## Versiones De README

- [`README_LINKEDIN.md`](README_LINKEDIN.md): version corta de portfolio para compartir en destacados de LinkedIn, con diagrama de alto nivel.

## Por Que Este Proyecto Destaca

- Resuelve un problema real de sistemas distribuidos: checkout sin sobreventa de stock.
- Evita transacciones distribuidas usando saga coreografiada y acciones compensatorias.
- Mantiene independencia por microservicio con base de datos propia y puertos hexagonales.
- Incluye contratos API, errores centralizados, pruebas, mutation testing y CI.
- Esta preparado para explicarse en entrevistas como un caso backend completo, no solo como CRUD.

## Estado Actual De Calidad

Ultima verificacion local: 2026-04-30.

| Servicio | Tests | Fallos | Line coverage en usecase | PIT mutation en usecase |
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

## Arquitectura

```mermaid
flowchart LR
  Cliente["Web / Mobile / Backoffice"] --> Gateway["ms-gateway"]
  Cliente --> Keycloak["Keycloak"]
  Gateway --> Keycloak

  Gateway --> Catalog["ms-catalog"]
  Gateway --> Inventory["ms-inventory"]
  Gateway --> Orders["ms-orders"]
  Gateway --> Payment["ms-payment"]
  Gateway --> Cart["ms-cart"]
  Gateway --> Reports["ms-reports"]

  Catalog --> MongoCatalog[("Mongo catalog")]
  Cart --> MongoCart[("Mongo cart")]
  Notifications["ms-notifications"] --> MongoNotifications[("Mongo notifications")]
  Reports --> MongoReports[("Mongo reports")]

  Inventory --> PostgresInventory[("PostgreSQL inventory")]
  Orders --> PostgresOrders[("PostgreSQL orders")]
  Payment --> PostgresPayment[("PostgreSQL payment")]

  Catalog --> Kafka[("Kafka")]
  Orders --> Kafka
  Inventory --> Kafka
  Cart --> Kafka
  Kafka --> Inventory
  Kafka --> Orders
  Kafka --> Notifications
  Kafka --> Reports
```

### Saga De Checkout

```mermaid
sequenceDiagram
  participant U as Cliente
  participant O as ms-orders
  participant P as ms-payment
  participant K as Kafka
  participant I as ms-inventory
  participant N as ms-notifications
  participant R as ms-reports

  U->>O: POST /api/v1/orders
  O->>P: cobrar pago
  P-->>O: APPROVED
  O->>O: guardar orden PENDING + outbox
  O->>K: orders.order-created.v1
  K->>I: consumir order-created
  alt stock disponible
    I->>I: reservar stock + outbox
    I->>K: inventory.stock-reserved.v1
    K->>O: confirmar orden
    O->>K: orders.status-changed.v1
  else stock insuficiente
    I->>K: inventory.stock-rejected.v1
    K->>O: cancelar orden
    O->>P: refund del pago
    O->>K: orders.status-changed.v1
  end
  K->>N: notificar estado
  K->>R: actualizar proyeccion de ventas
```

## Microservicios

| Servicio | Responsabilidad | Persistencia | Patrones principales |
| --- | --- | --- | --- |
| `ms-gateway` | Punto de entrada API, rutas y contexto JWT | no aplica | Spring Cloud Gateway, Keycloak |
| `ms-catalog` | Maestro de productos | MongoDB | Outbox, eventos de producto registrado |
| `ms-inventory` | Stock, reserva, rechazo y alertas de bajo stock | PostgreSQL/R2DBC | actualizacion atomica, consumidor idempotente, outbox |
| `ms-orders` | Checkout, historial y coordinacion de saga | PostgreSQL/R2DBC | saga coreografiada, cliente de pagos, outbox |
| `ms-payment` | Cobro, consulta y refund de pagos | PostgreSQL/R2DBC | idempotencia por referencia, proveedor simulado |
| `ms-cart` | Carrito activo y abandono de carrito | MongoDB | eventos de carrito, notificacion por abandono |
| `ms-notifications` | Historial de notificaciones por eventos | MongoDB | idempotencia por `sourceEventId` |
| `ms-reports` | Proyeccion de ventas y exportacion de reportes | MongoDB + LocalStack S3 | CQRS, proyeccion, export compatible con S3 |

## Stack Tecnico

- Java 17
- Spring Boot, Spring WebFlux y Spring Cloud Gateway
- Reactive Commons + Kafka
- PostgreSQL con R2DBC
- MongoDB reactivo
- Keycloak para autenticacion local
- LocalStack S3 para exportacion de reportes
- Prometheus, Grafana, Loki y Promtail para observabilidad
- JUnit 5, Mockito, WebTestClient, Testcontainers, JaCoCo y PIT
- GitHub Actions para CI backend

## Ejecucion Local

Crear archivo de variables locales:

```powershell
Copy-Item .env.example .env
```

Levantar infraestructura local:

```powershell
docker compose up -d
```

Levantar un microservicio localmente:

```powershell
cd ms-orders
.\gradlew.bat bootRun
```

Cada microservicio mantiene su propio `application.yaml` con valores por defecto para desarrollo. Para una demo completa, levanta primero la infraestructura con Docker y luego inicia los servicios necesarios desde sus carpetas.

Swagger UI:

| Servicio | URL |
| --- | --- |
| inventory | `http://localhost:8083/swagger-ui.html` |
| orders | `http://localhost:8084/swagger-ui.html` |
| payment | `http://localhost:8087/swagger-ui.html` |
| cart | `http://localhost:8093/swagger-ui.html` |
| reports | `http://localhost:8094/swagger-ui.html` |

## Quality Gates

Ejecutar la suite de un microservicio:

```powershell
cd ms-orders
.\gradlew.bat test
```

Ejecutar todos los microservicios localmente:

```powershell
$services = @(
  "ms-cart",
  "ms-catalog",
  "ms-gateway",
  "ms-inventory",
  "ms-notifications",
  "ms-orders",
  "ms-payment",
  "ms-reports"
)

foreach ($service in $services) {
  Push-Location $service
  .\gradlew.bat test
  Pop-Location
}
```

El CI ejecuta el quality gate por microservicio y publica reportes de tests, JaCoCo y PIT como artifacts.

### Pruebas De Integracion Con Testcontainers

`ms-reports` incluye una primera prueba de integracion real con MongoDB usando Testcontainers:

- archivo: `ms-reports/infrastructure/driven-adapters/mongo-repository/src/test/java/pe/com/arka/reports/mongo/ReportsMongoRepositoryAdapterContainerTest.java`
- valida persistencia real de la proyeccion de ventas
- valida consulta por rango de fechas y estado
- si Docker no esta disponible localmente, la prueba se omite para no romper el build
- en CI o en una maquina con Docker activo, el contenedor `mongo:7.0` se levanta automaticamente
- verificacion local con Docker activo: 2 tests ejecutados, 0 skipped, 0 fallos

Prerequisitos:

- Docker Desktop levantado.
- JDK 17 disponible.
- La imagen `mongo:7.0` se descarga la primera vez, por eso el primer run puede tardar mas.

Comprobar que Docker responde:

```powershell
docker ps
```

Ejecutar solo la prueba de integracion con Testcontainers:

```powershell
cd ms-reports

.\gradlew.bat `
  :mongo-repository:test `
  --tests pe.com.arka.reports.mongo.ReportsMongoRepositoryAdapterContainerTest `
  --console=plain `
  --no-configuration-cache
```

Resultado esperado:

```text
BUILD SUCCESSFUL
ReportsMongoRepositoryAdapterContainerTest: tests=2, skipped=0, failures=0, errors=0
```

Si quieres validar el XML generado:

```powershell
Select-String `
  -Path .\infrastructure\driven-adapters\mongo-repository\build\test-results\test\TEST-pe.com.arka.reports.mongo.ReportsMongoRepositoryAdapterContainerTest.xml `
  -Pattern '<testsuite|<testcase|<skipped|failure|error'
```

Si Docker no esta accesible, veras `skipped=2`; eso significa que el test se omitio por `@Testcontainers(disabledWithoutDocker = true)`.

## Contratos API

OpenAPI no se usa solo como interfaz Swagger. En este proyecto documenta:

- seguridad JWT Bearer
- servidores locales y por gateway
- ejemplos de requests y responses
- codigos HTTP esperados
- respuesta de error centralizada: `code`, `message`, `timestamp`, `path`

## Documentacion

- Arquitectura C4: [`docs/architecture-c4.md`](docs/architecture-c4.md)
- Seguridad: [`docs/security.md`](docs/security.md)
- Calidad y portfolio: [`docs/portfolio-calidad-ci.md`](docs/portfolio-calidad-ci.md)
- Guia para LinkedIn y entrevistas: [`docs/linkedin-entrevistas.md`](docs/linkedin-entrevistas.md)
- Capturas para portfolio: [`docs/capturas-portfolio.md`](docs/capturas-portfolio.md)
- Publicacion en GitHub y LinkedIn: [`docs/publicacion-github-linkedin.md`](docs/publicacion-github-linkedin.md)
- Decisiones de arquitectura: [`docs/adr`](docs/adr)

## Pitch Para Entrevista

> "Arka System es una plataforma de microservicios reactivos donde el checkout se coordina mediante saga coreografiada. Cada microservicio es dueno de sus datos, publica eventos mediante transactional outbox, consume eventos de forma idempotente y expone APIs documentadas con manejo centralizado de errores. El proyecto esta validado con pruebas automatizadas, JaCoCo, PIT mutation testing y GitHub Actions."

Para publicarlo o explicarlo en entrevistas, usa la guia de [`docs/linkedin-entrevistas.md`](docs/linkedin-entrevistas.md), que incluye pitch de 30 segundos, pitch de 90 segundos, demo recomendada y texto base para LinkedIn.

## Roadmap

- Formalizar thresholds minimos de JaCoCo y PIT como bloqueo del CI.
- Ampliar Testcontainers a PostgreSQL, Kafka y LocalStack.
- Agregar metricas custom de negocio: ordenes creadas, confirmadas, refunds y fallos de outbox.
- Implementar DLQ visible con retry policy, estado `FAILED` y playbooks operativos.
- Versionar dashboards de Grafana como JSON.
- Reemplazar el proveedor de pago simulado por integracion real con webhooks firmados.
