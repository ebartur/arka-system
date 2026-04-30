# Contribucion

Gracias por revisar Arka System. Este repositorio esta pensado como portfolio tecnico, por eso las contribuciones deben mantener foco en arquitectura, calidad y claridad.

## Requisitos Locales

- Java 17.
- Docker Desktop.
- PowerShell en Windows o shell compatible en Linux/macOS.

Para preparar variables locales:

```powershell
Copy-Item .env.example .env
```

## Flujo De Trabajo

1. Crea una rama descriptiva.
2. Implementa cambios pequenos y verificables.
3. Ejecuta pruebas del microservicio afectado.
4. Actualiza documentacion si cambia arquitectura, comandos o contratos.
5. Abre un pull request usando la plantilla del repositorio.

## Comandos De Verificacion

Ejecutar pruebas de un microservicio:

```powershell
cd ms-orders
.\gradlew.bat test
```

Revisar formato basico antes de commit:

```powershell
git diff --check
git status --short
```

## Criterios De Calidad

- Mantener arquitectura limpia/hexagonal.
- Evitar dependencias de infraestructura en dominio/usecase.
- Preferir errores de dominio claros sobre excepciones genericas.
- Documentar cambios visibles en Swagger/OpenAPI.
- Agregar o actualizar pruebas cuando cambie comportamiento.
- No subir `.env`, logs, caches, builds ni material privado de estudio.
