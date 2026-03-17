# Pruebas de rendimiento con k6

## 1. Que es k6 y para que se usa en este proyecto

k6 es una herramienta de pruebas de carga y rendimiento que permite simular muchos usuarios virtuales accediendo al sistema al mismo tiempo. En este proyecto se usa para medir como responde la aplicacion **Canasta Familiar** cuando varios usuarios:

- crean o seleccionan canastas
- agregan productos
- consultan items, resumen e historial
- descargan el PDF
- usan sugerencias de productos

La idea no es solo verificar que la aplicacion funcione, sino comprobar si mantiene buenos tiempos de respuesta y pocos errores cuando aumenta la concurrencia.

## 2. Endpoints principales identificados

Despues de revisar los controladores del proyecto, estos son los endpoints mas importantes para probar:

### API REST principal

- `GET /api/canasta/canastas`
  Sirve para listar canastas existentes.

- `POST /api/canasta/canastas`
  Crea o selecciona una canasta. Es importante porque inicia el flujo de trabajo.

- `GET /api/canasta/items?canastaId=...`
  Consulta los productos de una canasta.

- `DELETE /api/canasta/items/{id}?canastaId=...`
  Elimina un producto.

- `GET /api/canasta/historial?canastaId=...`
  Consulta el historial de acciones.

- `GET /api/canasta/resumen?canastaId=...`
  Devuelve total, promedio, cantidad de items y productos mas costosos.

### Endpoints del flujo web

- `POST /agregar`
  Agrega un producto a la canasta usando formulario. Aunque no sea REST, es un endpoint clave porque representa la accion principal del usuario.

- `POST /descargar-pdf`
  Genera y descarga el resumen en PDF.

### Endpoints auxiliares

- `GET /api/sugerencias?q=...`
  Devuelve sugerencias de productos y puede consultar una API externa o usar sugerencias locales.

- `GET /api/productos/buscar?q=...`
  Tambien consulta productos externos. Se puede agregar despues si quieres ampliar la suite.

## 3. Script completo de k6

El script ya fue creado en:

- [performance/k6/canasta-familiar.js](/e:/0.%20ROOT/DEV/PROY_MAIN/Programacion_III/CanastaFamiliar%20-%20API/performance/k6/canasta-familiar.js)

Ese archivo soporta tres tipos de prueba con la variable `TEST_TYPE`:

- `load`: carga normal esperada
- `stress`: carga creciente hasta acercarse al limite
- `spike`: pico repentino de usuarios

## 4. Configuracion incluida en el script

El script incluye:

- usuarios virtuales o `VUs`
- duracion por etapas
- thresholds o criterios de aceptacion
- validacion de respuestas HTTP
- metricas personalizadas
- simulacion de un flujo real de usuario

### Usuarios virtuales y duracion

#### Load test

- sube hasta `10 VUs`
- mantiene carga estable durante `3 minutos`

#### Stress test

- sube progresivamente hasta `50 VUs`
- busca detectar degradacion o errores bajo alta carga

#### Spike test

- sube rapidamente hasta `60 VUs`
- sirve para ver como responde la aplicacion ante un pico repentino

## 5. Explicacion de cada bloque del script de k6

### Imports

```javascript
import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Counter, Rate, Trend } from 'k6/metrics';
```

Estos imports permiten:

- hacer peticiones HTTP
- agrupar pasos del flujo
- pausar entre acciones para simular usuarios reales
- medir tiempos, errores y volumen de operaciones

### Configuracion

La configuracion esta en `buildOptions()` y en `export const options`.

Alli se definen:

- el escenario activo segun `TEST_TYPE`
- las etapas de subida y bajada de usuarios
- los thresholds

Thresholds usados:

- `http_req_failed < 5%`
- `http_req_duration p95 < 1500 ms`
- `http_req_duration p99 < 3000 ms`
- `business_flow_duration p95 < 5000 ms`

Esto significa que la mayor parte de respuestas debe ser rapida y con pocos errores.

### Funcion principal

La funcion `default` representa el comportamiento de un usuario virtual.

Ese flujo hace lo siguiente:

1. crea una canasta
2. agrega un producto
3. consulta items
4. consulta resumen
5. consulta historial
6. elimina un item
7. consulta sugerencias
8. descarga el PDF

No es una prueba artificial de un solo endpoint. Es un recorrido similar al uso real de la aplicacion.

### Requests HTTP

El script usa:

- `http.post()` para crear canasta, agregar producto y descargar PDF
- `http.get()` para consultar items, resumen, historial y sugerencias
- `http.del()` para eliminar productos

Se usan parametros reales del sistema como `canastaId` e `id` de item.

### Checks y metricas

Se validan estados HTTP como:

- `200` en consultas exitosas
- `204` al eliminar un item
- `302` en el formulario `/agregar`

Tambien se validan contenidos, por ejemplo:

- que la canasta creada tenga `id`
- que `items` sea un arreglo
- que `resumen` tenga `total`
- que el PDF regrese `Content-Type: application/pdf`

Metricas personalizadas incluidas:

- `app_response_time`
- `business_flow_duration`
- `app_error_rate`
- `created_baskets`
- `added_products`
- `deleted_products`

## 6. Como ejecutar las pruebas desde la terminal

## Paso 1. Levantar la aplicacion

Desde la raiz del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows CMD tambien puedes usar:

```cmd
mvnw.cmd spring-boot:run
```

La aplicacion, segun `application.properties`, levanta en:

```text
http://localhost:3070
```

## Paso 2. Instalar k6

### En Windows con winget

```cmd
winget install --id GrafanaLabs.k6 -e
```

### Verificar la instalacion

```cmd
k6 version
```

Si Windows todavia no reconoce `k6` en el `PATH`, puedes ejecutarlo con la ruta completa:

```cmd
"C:\Program Files\k6\k6.exe" version
```

## Paso 3. Ejecutar las pruebas

### Load test

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=load performance/k6/canasta-familiar.js
```

Si `k6` no es reconocido como comando, usa esta variante:

```cmd
"C:\Program Files\k6\k6.exe" run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=load performance/k6/canasta-familiar.js
```

### Stress test

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=stress performance/k6/canasta-familiar.js
```

Con ruta completa:

```cmd
"C:\Program Files\k6\k6.exe" run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=stress performance/k6/canasta-familiar.js
```

### Spike test

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=spike performance/k6/canasta-familiar.js
```

Con ruta completa:

```cmd
"C:\Program Files\k6\k6.exe" run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=spike performance/k6/canasta-familiar.js
```

## Paso 4. Guardar resultados en archivo

Si quieres guardar resultados para un informe:

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=load --summary-export=performance/k6/load-summary.json performance/k6/canasta-familiar.js
```

## 7. Como interpretar los resultados que muestra k6

Cuando k6 termina, muestra metricas como estas:

- `http_reqs`
  Cantidad total de peticiones realizadas.

- `http_req_duration`
  Tiempo total de respuesta.

- `avg`
  Promedio de tiempo de respuesta.

- `p(95)`
  El 95% de las peticiones respondio en ese tiempo o menos.

- `http_req_failed`
  Porcentaje de peticiones fallidas.

- `vus`
  Usuarios virtuales activos.

- `iterations`
  Veces que se completo el flujo de usuario.

### Como leerlas academicamente

- Si `http_req_failed` es bajo, el sistema es estable.
- Si `p(95)` sube mucho cuando aumentan los usuarios, el sistema empieza a degradarse.
- Si el `spike test` muestra errores altos, la aplicacion sufre ante picos repentinos.
- Si `business_flow_duration` es bajo, el recorrido completo del usuario se mantiene fluido.

### Ejemplo de interpretacion

Si el load test muestra:

- `http_req_failed = 0.00%`
- `http_req_duration p(95) = 420 ms`

Entonces se puede afirmar que bajo carga normal la aplicacion responde bien.

Si el stress test muestra:

- `http_req_failed = 8%`
- `http_req_duration p(95) = 3800 ms`

Entonces se puede concluir que el sistema empieza a fallar o a degradarse bajo carga alta.

## 8. Como explicar las pruebas de k6 en un video academico

### Que decir en el video

Puedes explicarlo asi:

"En este proyecto usamos k6 para evaluar el rendimiento de la aplicacion Canasta Familiar. La idea fue simular usuarios reales que crean canastas, agregan productos, consultan el resumen, revisan el historial, usan sugerencias y descargan el PDF. Con esto no solo verificamos funcionalidad, sino tambien estabilidad y tiempos de respuesta bajo concurrencia."

Luego puedes continuar:

"Disenamos tres tipos de prueba: carga, estres y pico. La prueba de carga representa el uso normal; la de estres aumenta usuarios progresivamente hasta encontrar limites; y la de pico simula una subida brusca de trafico."

### Que comandos mostrar

Primero muestra la aplicacion encendida:

```cmd
mvnw.cmd spring-boot:run
```

Luego muestra un load test:

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=load performance/k6/canasta-familiar.js
```

Despues puedes mostrar un stress test o spike test:

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=stress performance/k6/canasta-familiar.js
```

o

```cmd
k6 run -e BASE_URL=http://localhost:3070 -e TEST_TYPE=spike performance/k6/canasta-familiar.js
```

### Como explicar los resultados al profesor

Puedes decir algo como:

"En los resultados observamos la cantidad de solicitudes, el tiempo promedio, el percentil 95 y la tasa de error. El percentil 95 es importante porque muestra el comportamiento real de la mayoria de usuarios. Si este valor se mantiene bajo y la tasa de error es minima, la aplicacion soporta bien la carga probada."

Tambien puedes agregar:

"En nuestro caso, el flujo evaluado incluyo operaciones CRUD de la canasta y funciones complementarias como sugerencias y descarga de PDF, por lo que la prueba representa un caso de uso cercano al comportamiento de un usuario real."

### Recomendacion para la exposicion

En el video intenta seguir este orden:

1. explicar brevemente que es k6
2. mostrar los endpoints evaluados
3. mostrar el script
4. ejecutar una prueba
5. leer las metricas mas importantes
6. cerrar con una conclusion sobre estabilidad y rendimiento

## 9. Recomendaciones finales para este proyecto

- Ejecuta primero `load`, luego `stress` y por ultimo `spike`.
- Como el proyecto usa H2 en archivo local, el rendimiento puede variar segun el equipo.
- El endpoint `/api/sugerencias` depende en parte de una API externa, por eso el script acepta `200` o `503` controlado.
- Si quieres una medicion mas pura del backend local, puedes comentar temporalmente la parte de sugerencias.

## 10. Resumen corto para entregar

Se implemento una suite de pruebas de rendimiento con k6 para la aplicacion Canasta Familiar. La suite simula usuarios que crean canastas, agregan productos, consultan resumen e historial, eliminan items y descargan PDF. Se incluyeron pruebas de carga, estres y pico, junto con validaciones HTTP, metricas personalizadas y una guia para ejecutar e interpretar los resultados.
