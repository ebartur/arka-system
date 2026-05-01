# ADR 0001 - Arquitectura Limpia Y Limites Hexagonales

## Estado

Aceptado.

## Contexto

La plataforma tiene varios microservicios con preocupaciones de infraestructura distintas: APIs HTTP, consumidores Kafka, PostgreSQL, MongoDB, exportaciones compatibles con S3 y llamadas externas de pago. Si las reglas de negocio dependen directamente de esas tecnologias, el codigo se vuelve mas dificil de probar, cambiar y explicar.

## Decision Tecnica

Usar arquitectura limpia con limites hexagonales:

- `domain/model` contiene entidades de negocio, excepciones e interfaces gateway.
- `domain/usecase` contiene reglas de aplicacion.
- `infrastructure/entry-points` contiene adaptadores HTTP.
- `infrastructure/driven-adapters` contiene persistencia, bus de eventos y clientes externos.
- `applications/app-service` ensambla el servicio.

## Consecuencias

- Las reglas de negocio pueden probarse sin bases de datos ni brokers.
- La infraestructura puede cambiar sin reescribir los casos de uso.
- Hay mas estructura que en un CRUD simple.
- El proyecto es mas facil de auditar, mantener y evolucionar porque las responsabilidades estan separadas.
