# Portfolio, Calidad y CI

## Objetivo

Esta pagina resume como presentar el proyecto como una pieza de portfolio tecnico. La idea es que el repositorio no solo tenga codigo, sino evidencia clara de arquitectura, calidad, pruebas y decisiones.

## Mensaje Principal

> "Arka System demuestra una plataforma backend con microservicios reactivos, arquitectura limpia, eventos Kafka, saga compensada, outbox transaccional, errores centralizados, OpenAPI y controles de calidad automatizados."

## Controles De Calidad Actuales

| Servicio | Tests | Fallos | Cobertura de lineas en usecase | Cobertura de mutacion en usecase |
| --- | ---: | ---: | ---: | ---: |
| `ms-cart` | 15 | 0 | 85.2% | 97.1% |
| `ms-catalog` | 27 | 0 | 100% | 68.0% |
| `ms-gateway` | 6 | 0 | n/a | n/a |
| `ms-inventory` | 36 | 0 | 77.6% | 85.0% |
| `ms-notifications` | 18 | 0 | 81.1% | 81.5% |
| `ms-orders` | 39 | 0 | 82.2% | 82.3% |
| `ms-payment` | 17 | 0 | 92.9% | 100% |
| `ms-reports` | 22 | 0 | 85.3% | 92.6% |

Total actual: 180 tests, 0 fallos, 0 errores.

## Como Decirlo En Entrevista

> "No me quede solo en que la demo funcione manualmente. Agregue una capa de calidad automatizada: pruebas unitarias y de WebFlux, reportes JaCoCo, pruebas de mutacion con PIT y un workflow de GitHub Actions que valida cada microservicio por separado."

## Prueba De Integracion Con Testcontainers

`ms-reports` incluye una primera prueba de integracion real con MongoDB usando Testcontainers:

- archivo: `ms-reports/infrastructure/driven-adapters/mongo-repository/src/test/java/pe/com/arka/reports/mongo/ReportsMongoRepositoryAdapterContainerTest.java`
- dependencia: `org.testcontainers:junit-jupiter` y `org.testcontainers:mongodb`
- contenedor: `mongo:7.0`
- objetivo: validar que `ReportsMongoRepositoryAdapter` persiste y consulta proyecciones reales en MongoDB
- comportamiento local: si Docker no esta disponible, la prueba se omite con `@Testcontainers(disabledWithoutDocker = true)`
- verificacion local con Docker activo: 2 tests ejecutados, 0 skipped, 0 fallos

### Como Probarlo Localmente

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
tests="2" skipped="0" failures="0" errors="0"
```

## Lectura Honesta

La cobertura mas importante esta en `domain/usecase`, porque ahi viven las reglas de negocio. La cobertura global puede verse menor en algunos servicios por clases de configuracion, codigo generado o adapters de infraestructura.

## Mejoras Siguientes

1. Agregar umbrales minimos de JaCoCo y PIT en CI.
2. Ampliar pruebas de integracion con Testcontainers para PostgreSQL, Kafka y LocalStack.
3. Versionar dashboards Grafana como JSON.
4. Documentar DLQ, retry policy y playbooks operativos.
5. Integrar proveedor de pago real con webhooks.
