# Arquitectura C4

## Objetivo

Este documento resume Arka System usando una vista C4 simplificada: contexto, contenedores y flujo principal de saga/outbox. La intencion es explicar la arquitectura sin depender de ejecutar el proyecto.

## Nivel 1 - Contexto

```mermaid
flowchart LR
  Customer["Cliente / Backoffice"] --> Arka["Arka System"]
  Admin["Administrador"] --> Arka
  Arka --> Keycloak["Keycloak\nAutenticacion y roles"]
  Arka --> LocalStack["LocalStack S3\nExportacion de reportes"]
  Arka --> Observability["Prometheus / Grafana / Loki\nObservabilidad local"]
```

Arka System permite crear productos, gestionar stock, procesar ordenes, simular pagos, compensar fallos de stock y generar reportes. Keycloak concentra autenticacion local y el gateway valida JWT antes de enrutar a los microservicios.

## Nivel 2 - Contenedores

```mermaid
flowchart LR
  User["Cliente / Backoffice"] --> Gateway["ms-gateway\nSpring Cloud Gateway"]
  Gateway --> Catalog["ms-catalog\nProductos"]
  Gateway --> Inventory["ms-inventory\nStock"]
  Gateway --> Orders["ms-orders\nCheckout"]
  Gateway --> Payment["ms-payment\nPagos/refunds"]
  Gateway --> Cart["ms-cart\nCarrito"]
  Gateway --> Reports["ms-reports\nReportes"]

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
```

Cada microservicio conserva su propia base de datos. La integracion entre servicios se hace por HTTP cuando es sincronica y por Kafka cuando el flujo necesita desacoplamiento, consistencia eventual o proyecciones.

## Nivel 3 - Flujo Saga / Outbox

```mermaid
sequenceDiagram
  participant C as Cliente
  participant O as ms-orders
  participant P as ms-payment
  participant OK as Orders Outbox
  participant K as Kafka
  participant I as ms-inventory
  participant IK as Inventory Outbox
  participant R as ms-reports

  C->>O: Crear orden
  O->>P: Cobrar pago
  P-->>O: APPROVED
  O->>O: Guardar orden PENDING
  O->>OK: Guardar event orders.order-created.v1
  OK->>K: Publicar evento
  K->>I: Consumir order-created

  alt Stock disponible
    I->>I: Reservar stock
    I->>IK: Guardar inventory.stock-reserved.v1
    IK->>K: Publicar evento
    K->>O: Confirmar orden
  else Stock insuficiente
    I->>IK: Guardar inventory.stock-rejected.v1
    IK->>K: Publicar evento
    K->>O: Cancelar orden
    O->>P: Refund
  end

  O->>OK: Guardar orders.status-changed.v1
  OK->>K: Publicar estado
  K->>R: Actualizar proyeccion de ventas
```

El patron outbox reduce el riesgo de perder eventos: primero se persiste el cambio de negocio y el evento pendiente en la base local; despues un relay publica a Kafka y marca el evento como enviado.

## Decisiones Clave

- No hay base de datos compartida entre microservicios.
- No se usa transaccion distribuida entre orders, inventory y payment.
- La consistencia se logra por eventos, reintentos e idempotencia.
- La compensacion se modela como accion de negocio: cancelacion de orden y refund.
- Reports usa una proyeccion CQRS construida desde eventos.
