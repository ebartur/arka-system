# ADR 0003 - Controles De Calidad En CI

## Estado

Aceptado.

## Contexto

Un backend de portfolio debe mostrar no solo funcionalidades, sino disciplina de ingenieria repetible. Los smoke tests manuales son valiosos para la demo, pero no protegen el proyecto contra regresiones.

## Decision Tecnica

Usar GitHub Actions con una matriz por microservicio:

- ejecutar Gradle `test`
- compilar `app-service`
- generar reportes JaCoCo
- generar reportes de pruebas de mutacion con PIT cuando el microservicio lo tenga configurado
- ejecutar pruebas de integracion con Testcontainers cuando Docker este disponible
- subir reportes y resultados de tests como artefactos del pipeline

## Consecuencias

- Los pull requests fallan rapido cuando un servicio se rompe.
- Los revisores pueden inspeccionar tests, cobertura y reportes de mutacion.
- El CI puede evolucionar luego para exigir umbrales minimos.
- El proyecto queda mas facil de presentar como trabajo de ingenieria orientado a produccion.
