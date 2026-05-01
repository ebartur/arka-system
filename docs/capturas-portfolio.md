# Capturas Para Portfolio

## Objetivo

Esta guia indica que capturas conviene preparar para GitHub y una revision tecnica del proyecto. La idea es que una persona pueda entender el valor del proyecto sin levantarlo localmente.

Guarda las capturas en `docs/assets/screenshots/` y usa nombres descriptivos.

## Capturas Minimas Recomendadas

| Captura | Donde verla | Que debe mostrar | Como explicarla |
| --- | --- | --- | --- |
| `01-architecture.png` | `README_LINKEDIN.md` | Diagrama de alto nivel | "Este es el mapa del sistema: gateway, microservicios, bases propias, Kafka, seguridad y observabilidad." |
| `02-swagger-orders.png` | `http://localhost:8084/swagger-ui.html` | Endpoints de ordenes | "OpenAPI documenta contratos, ejemplos, seguridad y errores, no solo sirve para probar endpoints." |
| `03-swagger-payment.png` | `http://localhost:8087/swagger-ui.html` | Cobro y refund | "Payment permite explicar idempotencia por referencia y compensacion con refund." |
| `04-smoke-confirmed.png` | Postman o Swagger | Orden `CONFIRMED`, pago `APPROVED`, stock reducido | "Este es el camino feliz de la saga." |
| `05-smoke-compensated.png` | Postman o Swagger | Orden `CANCELLED`, pago `REFUNDED` | "Este es el camino compensado cuando inventory rechaza por stock insuficiente." |
| `06-report-viewer.png` | `http://localhost:8094/report-viewer.html` | Reporte HTML de ventas | "Reports consume eventos y construye una proyeccion CQRS consultable." |
| `07-github-actions.png` | GitHub Actions | Workflow backend CI | "El repositorio valida cada microservicio con quality gates automatizados." |
| `08-testcontainers-report.png` | XML o reporte Gradle | Testcontainers ejecutado con Mongo real | "Este adapter no se valida solo con mocks; se prueba contra un contenedor real." |
| `09-observability-logs.png` | Grafana/Loki o consola | Logs por servicio/evento | "La demo permite seguir el flujo distribuido por logs y eventos." |

## Secuencia Visual Para LinkedIn

1. Imagen 1: diagrama de alto nivel.
2. Imagen 2: Swagger de orders o payment.
3. Imagen 3: smoke confirmado.
4. Imagen 4: smoke compensado.
5. Imagen 5: GitHub Actions o reporte de tests.

## Checklist Antes De Tomar Capturas

- Limpia datos o usa referencias faciles de leer, por ejemplo `INTEGRAL-OK-*` y `INTEGRAL-RF-*`.
- Asegurate de que Swagger abra en los servicios principales.
- Ejecuta un smoke exitoso y uno compensado.
- Verifica que el reporte HTML cargue correctamente.
- Confirma que los logs no esten saturados por errores antiguos.
- Oculta tokens, secretos o datos sensibles antes de publicar.
