# Seguridad

## Alcance

Arka System es un proyecto de portfolio y laboratorio local. No debe usarse en produccion sin endurecimiento adicional de secretos, autenticacion, observabilidad, despliegue y cumplimiento.

## Reporte De Vulnerabilidades

Si encuentras una vulnerabilidad, evita abrir un issue publico con detalles explotables. Reportala de forma privada al propietario del repositorio.

Incluye, si aplica:

- descripcion del problema;
- servicio afectado;
- pasos para reproducir;
- impacto esperado;
- propuesta de mitigacion.

## Secretos

El repositorio no debe contener secretos reales. Los valores de `.env.example` son placeholders para desarrollo local.

Antes de publicar o abrir un PR, revisa:

```powershell
git status --short
git diff --check
git ls-files -ci --exclude-standard
```

Tambien puedes ejecutar una busqueda manual:

```powershell
rg --no-ignore --hidden -n -i "password|secret|token|client-secret|client_secret|AKIA|BEGIN PRIVATE|PRIVATE KEY|aws_access_key|aws_secret|Authorization: Bearer|Bearer " `
  -S `
  -g "!**/.git/**" `
  -g "!**/build/**" `
  -g "!**/.gradle/**" `
  -g "!**/.gradle-user/**" `
  -g "!**/build-cache/**" `
  -g "!logs/**"
```

## Endurecimiento Pendiente

- Secret manager real por ambiente.
- Rotacion de credenciales.
- TLS extremo a extremo.
- Webhooks de pago firmados.
- DLQ y alertas operativas.
- Trazabilidad distribuida.
