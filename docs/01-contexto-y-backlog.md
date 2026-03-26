# 01 — Contexto y Backlog (HU1..HU8)

## Problema de negocio (core)
Arka necesita automatizar inventario, órdenes y reportes, y sobre todo resolver **sobreventa por concurrencia**.

## Backlog por módulos

### Módulo 1 — Inventario y abastecimiento (PRIORIDAD)
**HU1 — Registrar productos**
- Admin registra: nombre, descripción, precio, stock y categoría.
- Validaciones de datos requeridos.
- Confirmación de registro.

**HU2 — Actualizar stock**
- Modificar stock de un producto.
- No permitir valores negativos.
- Historial de cambios en el stock.

**HU3 — Reporte de productos por abastecer**
- Reporte semanal (umbral configurable).
- Exportación CSV/PDF.

### Módulo 2 — Órdenes
**HU4 — Registrar orden**
- Orden con múltiples productos.
- Validar disponibilidad de stock.
- Registrar fecha/detalle, confirmación con resumen.

**HU5 — Modificar orden**
- Solo estado pendiente.
- Ajustar stock si se eliminan productos.

**HU6 — Notificaciones de estado**
- Estados: pendiente, confirmado, en despacho, entregado.
- Correo o plataforma.

### Módulo 3 — Reportes y análisis
**HU7 — Reporte semanal de ventas**
- total ventas, top productos, top clientes.
- CSV/PDF.

**HU8 — Carritos abandonados**
- listado + opción de recordatorio por correo.

## Prioridad sugerida (para entregar rápido)
1) HU1 + HU2
2) HU4
3) HU6
4) HU3/HU7
5) HU8 (roadmap)
