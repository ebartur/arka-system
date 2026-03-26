# 12 — ms-orders (HU4): guía de implementación

## Endpoints mínimos
- POST `/api/v1/orders` (crear orden)
- GET `/api/v1/orders/ping` (demo headers)

## Saga por eventos
- OrderCreated
- StockReserved / StockRejected
- OrderConfirmed / OrderCancelled
- OrderStatusChanged

## Idempotencia
- eventId único
- inbox/processed_event_ids
