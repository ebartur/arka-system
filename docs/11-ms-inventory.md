# 11 — ms-inventory (HU1/HU2): guía de implementación

## Responsabilidad
- Productos + stock + historial
- Resolver concurrencia (no sobreventa)
- Eventos/outbox (preparado para Kafka)

## Endpoints mínimos
- POST `/api/v1/inventory/products` (HU1)
- PATCH `/api/v1/inventory/products/{id}/stock` (HU2, atómico)
- GET `/api/v1/inventory/ping` (demo headers)

## Concurrencia (clave)
Update atómico:

```sql
UPDATE products
SET stock = stock + :delta
WHERE id = :id
  AND stock + :delta >= 0;
```

Si `rowsAffected=0` → 409/422 (stock insuficiente)

## Tablas sugeridas
- products
- stock_movements
- outbox_message (opcional)
