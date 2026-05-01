# Seguridad

## Objetivo

Este documento resume como esta planteada la seguridad en Arka System para una version local/portfolio. El foco esta en autenticacion JWT, autorizacion por roles, gateway como punto de entrada y contratos OpenAPI documentados.

## Componentes

| Componente | Responsabilidad |
| --- | --- |
| `ms-gateway` | Punto de entrada, validacion JWT, rutas y propagacion de contexto |
| Keycloak | Emision de tokens, usuarios, roles y realm local |
| Microservicios | Exponen APIs documentadas; confian en el contexto recibido por gateway |
| Swagger/OpenAPI | Documenta seguridad Bearer JWT y errores esperados |

## Flujo De Autenticacion

```mermaid
sequenceDiagram
  participant U as Usuario
  participant K as Keycloak
  participant G as ms-gateway
  participant S as Microservicio

  U->>K: Solicita token
  K-->>U: JWT con roles
  U->>G: Request con Authorization: Bearer
  G->>G: Valida firma, issuer y claims
  G->>G: Traduce roles a authorities
  G->>S: Enruta request con contexto de usuario
  S-->>G: Respuesta
  G-->>U: Respuesta HTTP
```

## Endpoints Publicos Y Protegidos

| Tipo | Ejemplos | Criterio |
| --- | --- | --- |
| Publicos tecnicos | health, actuator, documentacion local | Permiten diagnostico local sin token |
| Protegidos | operaciones de negocio por gateway | Requieren JWT valido |
| Administrativos | gestion sensible o futura operacion | Deben requerir roles mas estrictos |

## Respuestas Esperadas

| Caso | HTTP | Significado |
| --- | ---: | --- |
| Sin token | 401 | No hay autenticacion valida |
| Token valido sin rol suficiente | 403 | Usuario autenticado pero sin permiso |
| Token valido con rol esperado | 2xx | Request aceptado |
| Error de dominio | 4xx/5xx | Respuesta centralizada con `code`, `message`, `timestamp`, `path` |

## Swagger / OpenAPI

Los servicios documentan seguridad como `bearerAuth`. Esto permite mostrar en entrevista que Swagger no se usa solo para "probar endpoints", sino como contrato tecnico:

- esquema de seguridad JWT;
- ejemplos de request/response;
- codigos HTTP esperados;
- modelo de error centralizado;
- servidores locales o por gateway.

## Limitaciones De La Version Portfolio

- Keycloak se ejecuta en modo local.
- Las credenciales de `.env.example` son placeholders de desarrollo.
- No hay rotacion real de secretos.
- No hay TLS extremo a extremo local.
- Las politicas finas de scopes/permissions pueden endurecerse en una version productiva.

## Mejoras Productivas Recomendadas

- Separar roles por dominio: catalog admin, inventory operator, order viewer, report viewer.
- Usar secrets manager real por ambiente.
- Firmar webhooks externos de pago.
- Agregar auditoria de operaciones sensibles.
- Aplicar rate limiting en gateway.
- Versionar politicas de seguridad y pruebas de autorizacion.
