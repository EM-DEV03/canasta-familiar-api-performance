# Canasta Familiar API

Aplicacion web desarrollada con Spring Boot para gestionar una canasta familiar, registrar productos, calcular costos, consultar historial de cambios y exponer esa informacion tanto en una interfaz web como en endpoints REST.

El proyecto usa Hibernate/JPA con base de datos H2 en archivo local, por lo que los datos quedan persistidos entre ejecuciones sin necesidad de instalar un motor externo.

## Descripcion general

La aplicacion permite administrar una o varias canastas familiares. Cada canasta puede contener productos con nombre, precio y cantidad. A partir de esa informacion el sistema calcula:

- Total acumulado de la canasta
- Promedio de precios
- Productos mas costosos
- Historial de acciones realizadas

Adicionalmente, incluye:

- Interfaz web con Thymeleaf
- API REST para consultar canastas, items, historial y resumen
- Busqueda y sugerencias de productos usando Open Food Facts
- Generacion de resumen en PDF
- Consola H2 para inspeccionar la base de datos

## Funcionalidades principales

- Crear o seleccionar canastas por nombre
- Agregar productos a una canasta
- Eliminar productos
- Limpiar todos los productos de una canasta
- Consultar historial de cambios
- Visualizar un resumen con total, promedio y productos mas costosos
- Descargar resumen en PDF
- Buscar productos externos y sugerencias por API
- Consultar los datos por interfaz web o por endpoints REST

## Tecnologias utilizadas

- Java 17
- Spring Boot 4.0.2
- Spring Web
- Spring Data JPA
- Hibernate
- H2 Database
- Thymeleaf
- Maven
- iTextPDF
- Jackson

## Arquitectura del proyecto

El proyecto sigue una estructura por capas:

- `controller`: controladores MVC y REST
- `service`: logica de negocio
- `repository`: acceso a datos con JPA
- `model`: entidades del dominio
- `dto`: objetos de transferencia de datos
- `resources/templates`: vistas Thymeleaf
- `resources/static`: archivos estaticos

## Estructura principal

```text
src/
  main/
    java/com/uniremington/canasta_familiar/
      controller/
      service/
      repository/
      model/
      dto/
      CanastaFamiliarApplication.java
    resources/
      application.properties
      templates/
      static/
  test/
    java/
    resources/
pom.xml
README.md
```

## Requisitos previos

Antes de ejecutar el proyecto, asegúrate de tener instalado:

- Java 17
- Maven 3.9 o superior

Si lo ejecutas desde VS Code, IntelliJ IDEA o Spring Tools, basta con tener configurado un JDK 17.

## Configuracion del proyecto

La configuracion principal se encuentra en `src/main/resources/application.properties`.

Valores importantes:

- Puerto de la aplicacion: `3070`
- Base de datos H2 en archivo local: `jdbc:h2:file:./data/canasta-db`
- Usuario H2: `sa`
- Password H2: vacio

## Como ejecutar el proyecto

### Opcion 1: desde el IDE

1. Abre el proyecto en tu IDE.
2. Verifica que el JDK configurado sea Java 17.
3. Ejecuta la clase principal:

```java
com.uniremington.canasta_familiar.CanastaFamiliarApplication
```

4. Abre en el navegador:

```text
http://localhost:3070/
```

### Opcion 2: con Maven

Desde la raiz del proyecto ejecuta:

```bash
mvn spring-boot:run
```

O en Windows con wrapper:

```bash
mvnw.cmd spring-boot:run
```

### Opcion 3: generar y ejecutar el JAR

Compilar:

```bash
mvn clean package
```

Ejecutar:

```bash
java -jar target/canasta-familiar-0.0.1-SNAPSHOT.jar
```

## Interfaz web

Una vez iniciada la aplicacion, la interfaz principal queda disponible en:

```text
http://localhost:3070/
```

Desde alli se puede:

- Seleccionar o crear una canasta
- Agregar productos
- Ver el total acumulado
- Consultar el resumen
- Consultar el historial
- Descargar el resumen en PDF

## API REST

La aplicacion tambien expone endpoints REST para consulta y gestion.

### Canastas e items

Base:

```text
/api/canasta
```

Endpoints principales:

- `GET /api/canasta/canastas`
  Lista todas las canastas.

- `POST /api/canasta/canastas?nombreCanasta=Mercado%20Marzo`
  Crea o selecciona una canasta por nombre.

- `GET /api/canasta/items?canastaId=1`
  Obtiene los items de una canasta.

- `DELETE /api/canasta/items/{id}?canastaId=1`
  Elimina un item de la canasta seleccionada.

- `GET /api/canasta/historial?canastaId=1`
  Obtiene el historial de acciones de la canasta.

- `GET /api/canasta/resumen?canastaId=1`
  Obtiene un resumen con items, total, promedio y productos mas costosos.

### Busqueda y sugerencias

- `GET /api/productos/buscar?q=arroz`
  Busca productos externos.

- `GET /api/sugerencias?q=arroz`
  Devuelve sugerencias para autocompletado.

## Base de datos H2

El proyecto usa H2 en modo archivo local, por lo que la informacion se guarda dentro de la carpeta:

```text
data/
```

Archivos comunes:

- `canasta-db.mv.db`
- `canasta-db.trace.db`

## Acceso a H2 Console

La consola H2 queda disponible en:

```text
http://localhost:3070/h2-console/
```

Parametros de conexion:

- JDBC URL: `jdbc:h2:file:./data/canasta-db`
- User Name: `sa`
- Password: vacio

Si la app ya esta ejecutandose correctamente, la consola debe abrir sin error 404.

## Persistencia con Hibernate

El proyecto usa Hibernate con estrategia:

```properties
spring.jpa.hibernate.ddl-auto=update
```

Eso significa que Hibernate actualiza automaticamente la estructura de la base de datos segun las entidades del proyecto sin borrar la informacion existente.

## Pruebas

El proyecto incluye pruebas en:

- `src/test/java`
- `src/test/resources/application-test.properties`

Para ejecutar las pruebas:

```bash
mvn test
```

## Modulos principales del sistema

### CanastaService

Contiene la logica principal del negocio:

- validacion de items
- gestion de canastas
- calculo de total y promedio
- historial de acciones
- inicializacion de canasta por defecto

### OpenFoodFactsService

Se encarga de:

- consultar productos externos
- generar sugerencias
- manejar cache temporal
- usar resultados locales cuando la API externa no esta disponible

### PdfService

Genera el resumen de la canasta en formato PDF.

## Flujo basico de uso

1. Iniciar la aplicacion
2. Abrir la interfaz web en `http://localhost:3070/`
3. Crear o seleccionar una canasta
4. Agregar productos con precio y cantidad
5. Consultar resumen e historial
6. Descargar el PDF si se requiere
7. Revisar la base de datos desde H2 Console si se necesita soporte o depuracion

## Posibles problemas y soluciones

### La aplicacion no inicia por H2

Verifica que:

- no exista otra instancia usando la misma base
- la URL sea `jdbc:h2:file:./data/canasta-db`
- el puerto `3070` no este ocupado

### H2 Console no abre

Verifica que:

- la aplicacion este iniciada correctamente
- ingreses a `http://localhost:3070/h2-console/`
- uses la URL JDBC correcta

### Error por version de Java

Este proyecto debe compilarse y ejecutarse con Java 17.

## Autor y proposito academico

Proyecto desarrollado para la gestion y analisis del costo de la canasta familiar, con fines academicos y de aprendizaje en:

- Spring Boot
- MVC
- REST
- JPA/Hibernate
- integracion con APIs externas
- persistencia con H2"# Canasta-Familiar" 
"# canasta-familiar-api-performance" 
