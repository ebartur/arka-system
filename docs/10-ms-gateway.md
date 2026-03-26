# 10 — ms-gateway: API Gateway + Auth (documentación completa)

## 1) Responsabilidad
`ms-gateway` es el **único punto de entrada** al backend.

Hace 4 cosas:
1. **Autentica**: valida el JWT contra Keycloak (firma, exp, issuer).
2. **Autoriza**: decide si la ruta se permite según roles `ARKA_*`.
3. **B2B**: aplica allowlist por dominio corporativo (ej. `cliente1.com`).
4. **Propaga identidad**: inyecta headers seguros `X-User-*` hacia microservicios.

> Principio: los microservicios **no validan JWT**. Confían en el gateway porque el tráfico interno es privado.

---

## 2) Flujo (Mermaid) — Login federado + request

```mermaid
sequenceDiagram
    participant Cliente as App/Frontend
    participant IdP as IdP Corporativo (corp-tenant)
    participant KC as Keycloak Broker (arka)
    participant GW as API Gateway (ms-gateway)
    participant MS as Microservicios (ms-orders, ms-inventory)

    Note over Cliente, IdP: 1) Login Federado (SSO)
    Cliente->>KC: Login (realm arka) + botón corp SSO
    KC->>IdP: Redirect a IdP (auth)
    IdP-->>Cliente: Login OK (code)
    Cliente-->>KC: Callback /broker/corp/endpoint
    KC->>KC: Crea/actualiza usuario federado en arka
    KC-->>Cliente: JWT (Access Token)

    Note over Cliente, GW: 2) Llamada API
    Cliente->>GW: GET /api/v1/orders/me\nAuthorization: Bearer {JWT}

    Note over GW: 3) Seguridad capa 7 (L7)
    GW->>GW: Validar firma (JWKS), exp, issuer
    GW->>GW: Extraer claims email, sub, roles

    alt Token inválido/expirado
        GW-->>Cliente: 401 Unauthorized
    else Rol no permitido
        GW-->>Cliente: 403 Forbidden
    else OK
        Note over GW: 4) Header Propagation
        GW->>MS: Forward request\nX-User-Email\nX-User-Id\nX-User-Roles
        MS-->>GW: 200 OK
        GW-->>Cliente: 200 OK
    end
```

---

## 3) Rutas y permisos (ejemplo)
- `/api/v1/inventory/**` → `ARKA_ADMIN` o `ARKA_WAREHOUSE_MANAGER`
- `/api/v1/orders/**` → `ARKA_ADMIN` o `ARKA_CUSTOMER`

---

## 4) Implementación (archivos clave)
- `application.yml`: issuer-uri + routes + allowlist
- `SecurityConfig.java`: jwt converter (claim `roles` → authorities)
- `GatewayUserContextFilter.java`: allowlist + header injection

---

## 5) Tests rápidos (Postman)
1) Obtener token (password grant) en Keycloak `arka`
2) Llamar gateway:
   - sin token → 401
   - rol incorrecto → 403
   - rol correcto → pasa (si backend no existe: 502/404)

---

## 6) Troubleshooting
- `Wrong issuer`: alinear Frontend URL e issuer esperado.
- Redirecciones a `arka-keycloak:8080`: browser usa `localhost:8086`.
- Token sin `roles`: mapper + client scope.
