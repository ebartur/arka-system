# 04 — API Gateway + Auth (PRO)

## Qué hace el gateway
- Valida JWT (issuer-uri Keycloak)
- Autoriza por rutas (roles ARKA_*)
- Aplica allowlist B2B (dominios)
- Inyecta headers a microservicios:
  - X-User-Email
  - X-User-Id
  - X-User-Roles

## Tests
- Sin token → 401
- Rol incorrecto → 403
- Rol correcto → pasa (si backend no existe: 502/404)
- Dominio no permitido → 403
