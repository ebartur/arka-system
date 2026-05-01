# Publicacion En GitHub Y LinkedIn

## Objetivo

Esta guia sirve para publicar Arka System como repositorio publico y usarlo como destacado de LinkedIn sin exponer archivos locales, secretos o artefactos generados.

## Antes De Subir

```powershell
cd arka-system
git status --short
git diff --check
git ls-files -ci --exclude-standard
```

Resultado esperado:

- `git diff --check` no debe mostrar errores.
- `git ls-files -ci --exclude-standard` debe salir vacio.
- `.env` no debe aparecer en `git status`.
- `build/`, `.gradle/`, `.gradle-user/`, `build-cache/`, `logs/`, `PANEL_*` y `site-quarto/` no deben subirse.

## Revision De Secretos

```powershell
rg --no-ignore --hidden -n -i "password|secret|token|client-secret|client_secret|AKIA|BEGIN PRIVATE|PRIVATE KEY|aws_access_key|aws_secret|Authorization: Bearer|Bearer " `
  -S `
  -g "!**/.git/**" `
  -g "!**/build/**" `
  -g "!**/.gradle/**" `
  -g "!**/.gradle-user/**" `
  -g "!**/build-cache/**" `
  -g "!logs/**" `
  -g "!PANEL_*" `
  -g "!site-quarto/**" `
  -g "!docs/*.qmd"
```

Si aparece algo, revisa si es un secreto real o una credencial local de ejemplo. Para publicar, deja secretos reales fuera del repositorio y usa `.env.example` con valores dummy.

## Commit Recomendado

```powershell
git add .
git status --short
git commit -m "Prepare Arka System portfolio release"
git push origin main
```

Si tu rama no es `main`, valida con:

```powershell
git branch --show-current
```

## Hacer Publico El Repositorio

Desde GitHub web:

1. Abre el repositorio.
2. Entra a `Settings`.
3. Baja hasta `Danger Zone`.
4. Selecciona `Change repository visibility`.
5. Elige `Change to public`.
6. Confirma escribiendo el nombre del repositorio si GitHub lo solicita.

## Que Enlace Usar En LinkedIn

Usa el enlace del repositorio completo, no un archivo suelto. En el texto de LinkedIn puedes decir:

```text
Repositorio completo:
https://github.com/<tu-usuario>/arka-system

Resumen ejecutivo:
README_LINKEDIN.md
```
