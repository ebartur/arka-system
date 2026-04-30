# Guia Para LinkedIn Y Entrevistas

## Objetivo

Esta guia resume como presentar Arka System como proyecto de portfolio tecnico. La meta es que el repositorio comunique tres cosas rapido:

- sabes disenar backend con microservicios, eventos y consistencia eventual;
- sabes validar calidad con pruebas, CI, cobertura y mutation testing;
- sabes explicar decisiones tecnicas con claridad de entrevista.

## Resumen Para Recruiters

Arka System es una plataforma backend de comercio construida con Java 17, Spring WebFlux, Kafka, PostgreSQL, MongoDB y arquitectura limpia/hexagonal. El flujo principal implementa checkout distribuido con saga coreografiada, transactional outbox, consumidores idempotentes, pagos simulados, reservas de stock, refunds compensatorios, reportes y observabilidad local.

Lo importante no es solo que funcione la demo, sino que el proyecto muestra criterios profesionales: separacion por capas, APIs OpenAPI, errores centralizados, pruebas automatizadas, Testcontainers, JaCoCo, PIT mutation testing y CI con GitHub Actions.

## Post Para LinkedIn

```text
Comparto Arka System, un proyecto backend de portfolio donde implemente una plataforma de comercio basada en microservicios y eventos.

El foco tecnico fue resolver un checkout distribuido sin transacciones distribuidas: cada microservicio mantiene su propia base de datos, publica eventos con transactional outbox y reacciona mediante una saga coreografiada.

Stack principal:
- Java 17 y Spring WebFlux
- Kafka / Reactive Commons
- PostgreSQL con R2DBC
- MongoDB reactivo
- Keycloak, LocalStack S3, Prometheus, Grafana y Loki
- JUnit 5, Testcontainers, JaCoCo, PIT y GitHub Actions

Tambien documente decisiones de arquitectura con ADRs, errores centralizados, contratos OpenAPI y una guia de demo para explicar el flujo de negocio completo.

Este proyecto me ayudo a practicar arquitectura limpia, integracion por eventos, calidad automatizada y comunicacion tecnica para entrevistas backend.
```

## Pitch De 30 Segundos

> "Arka System es una plataforma backend de microservicios para comercio. Implemente un checkout distribuido con saga coreografiada, outbox transaccional e idempotencia para evitar sobreventa de stock sin usar transacciones distribuidas. Ademas, lo documente con OpenAPI, agregue errores centralizados y valide calidad con tests, JaCoCo, PIT, Testcontainers y GitHub Actions."

## Pitch De 90 Segundos

> "El caso principal del proyecto es un flujo de compra. La orden se crea en `ms-orders`, el pago se procesa en `ms-payment`, luego se publica un evento `orders.order-created.v1` y `ms-inventory` intenta reservar stock. Si hay stock, inventory publica `inventory.stock-reserved.v1` y orders confirma la orden. Si no hay stock, inventory publica `inventory.stock-rejected.v1`, orders cancela la orden y ejecuta refund. Para no perder eventos, uso transactional outbox; para no duplicar efectos ante reintentos, uso consumidores idempotentes."

## Preguntas Que Te Pueden Hacer

### Por que no usar una sola base de datos?

Porque el proyecto busca independencia por microservicio. Cada servicio es dueno de sus datos y se integra por contratos/eventos. Eso reduce acoplamiento, aunque exige manejar consistencia eventual.

### Como evitas eventos perdidos?

Con transactional outbox. Primero guardo el cambio de negocio y el evento pendiente en la misma base de datos local. Luego un relay publica el evento a Kafka y marca el registro como enviado.

### Como evitas procesar dos veces el mismo evento?

Con idempotencia. Los consumidores registran eventos ya procesados o usan claves de negocio para que un reintento no vuelva a descontar stock, confirmar una orden o duplicar una notificacion.

### Que pasa si falla inventory despues de cobrar?

La saga compensa. Si inventory rechaza por stock insuficiente, orders cancela la orden y solicita refund en payment. No se intenta hacer rollback distribuido; se aplica una accion compensatoria.
