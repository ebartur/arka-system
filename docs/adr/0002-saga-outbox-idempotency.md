# ADR 0002 - Saga Coreografiada, Outbox Transaccional E Idempotencia

## Estado

Aceptado.

## Contexto

El checkout toca ordenes, pagos e inventario. Una transaccion distribuida acoplaria los servicios y reduciria resiliencia. La plataforma necesita consistencia eventual, capacidad de reintento y una forma de evitar efectos duplicados al procesar eventos repetidos.

## Decision Tecnica

Usar saga coreografiada con eventos Kafka y outbox transaccional:

- `ms-orders` crea una orden y guarda el evento outbox en la misma transaccion de base de datos.
- Los relays de outbox publican eventos hacia Kafka.
- `ms-inventory` reserva o rechaza stock y emite el resultado.
- `ms-orders` consume el resultado de stock y confirma o cancela la orden.
- El refund de pago actua como compensacion cuando inventario rechaza por stock insuficiente.
- Los consumidores guardan ids de eventos procesados cuando se requiere evitar efectos duplicados.

## Consecuencias

- El flujo queda eventualmente consistente en lugar de inmediatamente consistente.
- Cada servicio es dueno de sus datos y de su estrategia de recuperacion.
- El sistema puede reintentar publicaciones sin perder cambios de negocio ya confirmados.
- La observabilidad operativa es importante porque los fallos pueden ser asincronos.
