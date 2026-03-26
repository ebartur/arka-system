# 03 — Keycloak: Federated Identities (B2B) + Roles

## Realms
- `arka`: broker (tu plataforma)
- `corp-tenant`: IdP corporativo simulado

## Claves que evitan errores
- Authorization URL (browser): `http://localhost:8086/.../auth`
- Token/UserInfo (server-side): `http://localhost:8080/...`
- Frontend URL en `corp-tenant`: `http://localhost:8086`
- Alinear issuer esperado con el `iss` real del token.

## Roles y grupos
- Roles: `ARKA_ADMIN`, `ARKA_WAREHOUSE_MANAGER`, `ARKA_CUSTOMER`
- Groups: `admins`, `warehouse`, `customers` (mapeados a roles)
- Default group opcional: `customers`

## Claim plano `roles`
Mapper recomendado:
- User Realm Role → claim `roles` (multivalued) → access token.
