# 05 — Eventos, Saga, Idempotencia y Outbox

## Saga (choreography) — HU4
- OrderCreated
- StockReservationRequested
- StockReserved / StockRejected
- OrderConfirmed / OrderCancelled
- OrderStatusChanged (notificaciones)

## Outbox (preparado para Kafka)
Guardar en la misma transacción:
- cambios en DB
- outbox_message

Publicador lee outbox y publica eventos, luego marca SENT.

## Mermaid (mini-diagrama)
```mermaid
sequenceDiagram
  participant G as Gateway
  participant O as Orders
  participant I as Inventory
  participant K as Kafka/SQS
  participant N as Notifications

  G->>O: POST /orders + headers
  O->>K: OrderCreated
  K->>I: OrderCreated
  I->>K: StockReserved/Rejected
  K->>O: StockReserved/Rejected
  O->>K: OrderConfirmed/Cancelled
  K->>N: OrderStatusChanged
```
