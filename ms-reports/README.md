# Proyecto Base Implementando Clean Architecture

## Antes de Iniciar

Empezaremos por explicar los diferentes componentes del proyectos y partiremos de los componentes externos, continuando con los componentes core de negocio (dominio) y por Ãºltimo el inicio y configuraciÃ³n de la aplicaciÃ³n.

Lee el artÃ­culo [Clean Architecture â€” Aislando los detalles](https://medium.com/bancolombia-tech/clean-architecture-aislando-los-detalles-4f9530f35d7a)

# Arquitectura

![Clean Architecture](https://miro.medium.com/max/1400/1*ZdlHz8B0-qu9Y-QO3AXR_w.png)

## Domain

Es el mÃ³dulo mÃ¡s interno de la arquitectura, pertenece a la capa del dominio y encapsula la lÃ³gica y reglas del negocio mediante modelos y entidades del dominio.

## Usecases

Este mÃ³dulo gradle perteneciente a la capa del dominio, implementa los casos de uso del sistema, define lÃ³gica de aplicaciÃ³n y reacciona a las invocaciones desde el mÃ³dulo de entry points, orquestando los flujos hacia el mÃ³dulo de entities.

## Infrastructure

### Helpers

En el apartado de helpers tendremos utilidades generales para los Driven Adapters y Entry Points.

Estas utilidades no estÃ¡n arraigadas a objetos concretos, se realiza el uso de generics para modelar comportamientos
genÃ©ricos de los diferentes objetos de persistencia que puedan existir, este tipo de implementaciones se realizan
basadas en el patrÃ³n de diseÃ±o [Unit of Work y Repository](https://medium.com/@krzychukosobudzki/repository-design-pattern-bc490b256006)

Estas clases no puede existir solas y debe heredarse su compartimiento en los **Driven Adapters**

### Driven Adapters

Los driven adapter representan implementaciones externas a nuestro sistema, como lo son conexiones a servicios rest,
soap, bases de datos, lectura de archivos planos, y en concreto cualquier origen y fuente de datos con la que debamos
interactuar.

### Entry Points

Los entry points representan los puntos de entrada de la aplicaciÃ³n o el inicio de los flujos de negocio.

## Application

Este mÃ³dulo es el mÃ¡s externo de la arquitectura, es el encargado de ensamblar los distintos mÃ³dulos, resolver las dependencias y crear los beans de los casos de use (UseCases) de forma automÃ¡tica, inyectando en Ã©stos instancias concretas de las dependencias declaradas. AdemÃ¡s inicia la aplicaciÃ³n (es el Ãºnico mÃ³dulo del proyecto donde encontraremos la funciÃ³n â€œpublic static void main(String[] args)â€.

**Los beans de los casos de uso se disponibilizan automaticamente gracias a un '@ComponentScan' ubicado en esta capa.**
