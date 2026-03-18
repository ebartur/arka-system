# Arka System (Monorepo) – Paso 1: Infra + Scaffold

Este repositorio sigue el enfoque del laboratorio del profesor:
- Monorepo con carpetas `ms-*` (microservicios)
- Infraestructura local GRATIS con Docker (Kafka, Postgres, Keycloak)
- Luego se añade IaC (CloudFormation/LocalStack) en una carpeta `iac/`

## Estructura recomendada

```text
arka-system/
  compose.yaml
  .env
  README.md

  postgresql-scripts/
    orders/
    inventory/
    payment/
    keycloak/

  ms-orders/
  ms-inventory/
  ms-payment/

  iac/  (más adelante)