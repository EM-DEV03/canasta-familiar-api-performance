# Canasta Familiar

Proyecto académico desarrollado con Spring Boot para gestionar productos de la canasta familiar, calcular totales y exponer la información tanto en vistas Thymeleaf como en una API REST.

Este repositorio está organizado como un proyecto evolutivo en 3 versiones:

- `v1.0`: aplicación base con datos en memoria (`ArrayList`)
- `v2.0`: migración a persistencia con base de datos usando JPA/Hibernate
- `v3.0`: versión final con pruebas de rendimiento usando k6

Repositorio remoto:
- `https://github.com/EM-DEV03/canasta-familiar-api-performance.git`

## Estado actual

La base actual del proyecto corresponde a `v1.0`.

Incluye:
- Arquitectura MVC
- API REST
- Vistas Thymeleaf
- Lógica de negocio en capa `service`
- Almacenamiento en memoria con `ArrayList`
- Pruebas unitarias con JUnit

## Stack tecnológico

- Java 17
- Spring Boot 4.0.2
- Spring Web MVC
- Thymeleaf
- Maven
- JUnit 5
- iTextPDF

## Estructura actual

```text
canasta-familiar/
├── src/
│   ├── main/
│   │   ├── java/com/uniremington/canasta_familiar/
│   │   │   ├── controller/
│   │   │   ├── model/
│   │   │   ├── service/
│   │   │   └── CanastaFamiliarApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
│       └── java/com/uniremington/canasta_familiar/
├── docs/
│   └── versions/
├── performance-tests/
│   └── k6/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Versionado del proyecto

La estrategia recomendada es trabajar con:

- `main`: rama estable del proyecto
- `feature/v2-persistencia-jpa`: rama de trabajo para la versión 2.0
- `feature/v3-performance-k6`: rama de trabajo para la versión 3.0

Tags de liberación:

- `v1.0`
- `v2.0`
- `v3.0`

## Roadmap de versiones

### v1.0

Versión base del sistema.

Características:
- almacenamiento en memoria con `ArrayList`
- vistas Thymeleaf
- endpoints REST
- lógica de cálculo de totales y promedios

Documento:
- [v1.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v1.0.md)

### v2.0

Versión orientada a persistencia real.

Objetivos:
- reemplazar `ArrayList` por base de datos
- agregar `spring-boot-starter-data-jpa`
- crear entidades
- crear repositorios
- configurar datasource
- adaptar pruebas

Documento:
- [v2.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v2.0.md)

### v3.0

Versión final del proyecto.

Objetivos:
- agregar pruebas de carga con k6
- medir endpoints REST
- documentar resultados de rendimiento

Documento:
- [v3.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v3.0.md)

## Comandos Git recomendados

### 1. Inicializar el repositorio y conectar GitHub

Si `git` todavía no responde en consola, usa temporalmente:

```bat
"C:\Program Files\Git\cmd\git.exe"
```

Comandos:

```bat
"C:\Program Files\Git\cmd\git.exe" init
"C:\Program Files\Git\cmd\git.exe" branch -M main
"C:\Program Files\Git\cmd\git.exe" remote add origin https://github.com/EM-DEV03/canasta-familiar-api-performance.git
```

### 2. Crear la versión 1.0

```bat
"C:\Program Files\Git\cmd\git.exe" add .
"C:\Program Files\Git\cmd\git.exe" commit -m "feat: release v1.0 with in-memory storage, MVC, REST and Thymeleaf"
"C:\Program Files\Git\cmd\git.exe" tag -a v1.0 -m "Version 1.0 - base application with ArrayList persistence"
"C:\Program Files\Git\cmd\git.exe" push -u origin main
"C:\Program Files\Git\cmd\git.exe" push origin v1.0
```

### 3. Crear la rama de trabajo para v2.0

```bat
"C:\Program Files\Git\cmd\git.exe" checkout -b feature/v2-persistencia-jpa
```

Cuando termines:

```bat
"C:\Program Files\Git\cmd\git.exe" add .
"C:\Program Files\Git\cmd\git.exe" commit -m "feat: migrate application to JPA/Hibernate persistence"
"C:\Program Files\Git\cmd\git.exe" checkout main
"C:\Program Files\Git\cmd\git.exe" merge --no-ff feature/v2-persistencia-jpa -m "merge: integrate persistence changes for v2.0"
"C:\Program Files\Git\cmd\git.exe" tag -a v2.0 -m "Version 2.0 - persistence with JPA/Hibernate"
"C:\Program Files\Git\cmd\git.exe" push origin main
"C:\Program Files\Git\cmd\git.exe" push origin v2.0
```

### 4. Crear la rama de trabajo para v3.0

```bat
"C:\Program Files\Git\cmd\git.exe" checkout -b feature/v3-performance-k6
```

Cuando termines:

```bat
"C:\Program Files\Git\cmd\git.exe" add .
"C:\Program Files\Git\cmd\git.exe" commit -m "feat: add k6 performance test suite"
"C:\Program Files\Git\cmd\git.exe" checkout main
"C:\Program Files\Git\cmd\git.exe" merge --no-ff feature/v3-performance-k6 -m "merge: integrate k6 performance tests for v3.0"
"C:\Program Files\Git\cmd\git.exe" tag -a v3.0 -m "Version 3.0 - final release with k6 performance tests"
"C:\Program Files\Git\cmd\git.exe" push origin main
"C:\Program Files\Git\cmd\git.exe" push origin v3.0
```

## Cambios previstos para pasar de v1.0 a v2.0

Archivos y capas a introducir:

- `entity/ItemCanasta.java` con anotaciones JPA
- `repository/ItemCanastaRepository.java`
- `config/` si defines configuraciones adicionales
- `application.properties` con datasource y JPA

Cambios principales:

1. Agregar dependencias JPA y base de datos en `pom.xml`
2. Convertir `ItemCanasta` en entidad
3. Sustituir la lista en memoria por un repositorio `JpaRepository`
4. Adaptar `CanastaService` para usar persistencia
5. Mantener controladores MVC y REST apoyados en el servicio
6. Ajustar pruebas para repositorio o integración

## Integración prevista para k6 en v3.0

Estructura sugerida:

```text
performance-tests/
└── k6/
    ├── scripts/
    │   ├── smoke.js
    │   ├── load.js
    │   └── stress.js
    ├── data/
    ├── results/
    └── README.md
```

Endpoints recomendados para medir:

- `GET /api/canasta/items`
- `GET /api/canasta/resumen`
- `POST /agregar`

## Ejecución local

Compilar:

```bash
./mvnw clean test
```

Ejecutar:

```bash
./mvnw spring-boot:run
```

En Windows:

```bat
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

La aplicación usa actualmente el puerto `3070`, según [`application.properties`](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/src/main/resources/application.properties).

## Documentación adicional

- [Plan de la versión 1.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v1.0.md)
- [Plan de la versión 2.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v2.0.md)
- [Plan de la versión 3.0](/c:/Users/Maria_Iriarte/Desktop/Canasta_Familiar/docs/versions/v3.0.md)

## Buenas prácticas recomendadas

- usar commits pequeños y descriptivos
- crear tags solo sobre estados estables y probados
- no desarrollar nuevas versiones directamente sobre `main`
- documentar en cada versión qué cambió, qué se agregó y cómo se ejecuta
- acompañar `v2.0` y `v3.0` con evidencia mínima de pruebas
