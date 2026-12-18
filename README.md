# Inventario Móvil TI

Aplicación móvil Android para controlar el inventario de productos tecnológicos de una bodega. Permite registrar productos, anotar entradas y salidas de stock, recibir avisos cuando un producto llega al stock mínimo y administrar usuarios con distintos permisos.

Proyecto desarrollado para la asignatura Desarrollo de Aplicaciones Móviles (DSY1105), Evaluación Final Transversal.

## Integrante

- Sebastian Gonzalez (proyecto desarrollado de forma individual)

## Contexto del proyecto

Pensé la aplicación para una bodega de productos tecnológicos. La app no vende ni cobra: se encarga de saber cuánto hay de cada producto, quién ingresa o retira mercadería y cuándo hay que reponer. Por eso los productos guardan nombre, stock, stock mínimo y foto, y no tienen precio.

## Funcionalidades

- Inicio de sesión, registro de cuenta, recuperación de clave y modificación de perfil.
- Cuatro roles con permisos distintos (ver tabla más abajo).
- CRUD de productos: registrar, ver, editar y eliminar, con foto tomada con la cámara.
- CRUD de movimientos: registrar entradas y salidas, ver el historial, editar y eliminar. El stock se reajusta solo al editar o eliminar un movimiento.
- Gestión de usuarios (solo administrador): registrar, editar, cambiar rol y eliminar.
- Alerta visual, notificación y vibración del teléfono cuando el stock de un producto llega al mínimo.
- Recursos nativos: cámara (foto del producto) y vibrador (aviso de stock bajo), además de las notificaciones.
- Consulta de productos de una API externa (DummyJSON), separada del inventario propio.
- Formularios con validación por campo, con ícono y mensaje de error.
- Mensajes cuando falla la conexión: los datos guardados en el teléfono se siguen mostrando y la foto no se pierde al sincronizar.
- Animaciones: transiciones entre pantallas, alertas y tarjetas que cambian de tamaño.

### Roles

| Rol | Usuarios | Productos | Entradas | Salidas | Editar/eliminar movimientos |
|---|---|---|---|---|---|
| Administrador | Sí | Sí | Sí | Sí | Sí |
| Bodeguero | No | Sí | Sí | Sí | Sí |
| Vendedor | No | Solo ver | No | Sí | No |
| Supervisor | No | Solo ver | No | No | No |

Todos pueden ver el inventario, el historial, su perfil y la API externa.
Quien se registra desde la app queda como Vendedor; el administrador puede cambiarle el rol.

## Tecnologías

Kotlin, Jetpack Compose (Material 3), Navigation Compose, Retrofit + Gson, corrutinas, MVVM, SharedPreferences (almacenamiento local), Spring Boot, Java, Maven, H2, JUnit y JaCoCo.

## Arquitectura de la app

- `model`: Producto, Movimiento (clase abstracta con Entrada y Salida), Rol y excepciones propias que heredan de una excepción base.
- `data`: `RepositorioInventario` (une el almacenamiento local con los microservicios) y `AlmacenPreferencias` (SharedPreferences).
- `api`: interfaces de Retrofit de los tres microservicios y de la API externa.
- `viewmodel`: `InventarioViewModel`, con el estado y la lógica de la app.
- `ui`: pantallas en Compose.
- Las validaciones están en `ValidadorProducto`, `ValidadorUsuario` y `ValidadorMovimiento`, separadas de las pantallas.

## Almacenamiento

- **Local (teléfono):** copia de productos y movimientos en SharedPreferences, para ver los datos sin conexión, y las fotos de los productos, que solo existen en el teléfono.
- **Externo (microservicios):** datos oficiales guardados en las bases H2 de cada microservicio.

## Endpoints

### Propios (microservicios Spring Boot)

| Servicio | Puerto | Endpoints |
|---|---|---|
| Productos (`inventario-api`) | 8080 | `GET/POST /api/productos`, `PUT/DELETE /api/productos/{id}` |
| Movimientos (`inventario-movimientos`) | 8081 | `GET/POST /api/movimientos`, `PUT/DELETE /api/movimientos/{id}` |
| Usuarios (`inventario-usuarios`) | 8082 | `GET/POST /api/usuarios`, `PUT/DELETE /api/usuarios/{id}`, `POST /api/usuarios/login`, `POST /api/usuarios/recuperar` |

La clave nunca se devuelve en las respuestas. Los roles válidos son ADMIN, BODEGUERO, VENDEDOR y SUPERVISOR.
Los servicios responden 404 si el registro no existe y 400 si los datos no son válidos (por ejemplo, stock negativo o rol inexistente).

### Externo

- DummyJSON: `GET https://dummyjson.com/products/category/laptops`

## Cómo ejecutar el proyecto

1. Abrir cada microservicio (`inventario-api`, `inventario-movimientos`, `inventario-usuarios`) y ejecutarlo con `./mvnw spring-boot:run` (o desde IntelliJ). Quedan en los puertos 8080, 8081 y 8082.
2. Abrir la app (carpeta `InventarioMovilTI`) en Android Studio y ejecutarla en un emulador.
3. Conectar el emulador con los microservicios (la dirección está en `api/ConfigRed.kt`):
   ```
   adb reverse tcp:8080 tcp:8080
   adb reverse tcp:8081 tcp:8081
   adb reverse tcp:8082 tcp:8082
   ```
   Si no se usa `adb reverse`, se cambia `DIRECCION` a `10.0.2.2`.
4. Iniciar sesión con el administrador que crea el microservicio de usuarios la primera vez: `admin@inventario.cl` / `admin123`.
5. Pruebas de la app: `./gradlew test`. Pruebas de cada microservicio: `./mvnw test`.

## Pruebas unitarias

- **App:** 89 pruebas con JUnit y corrutinas sobre el modelo (herencia, polimorfismo y excepciones), los validadores, los roles, `RepositorioInventario` e `InventarioViewModel`. Se usan clases falsas que reemplazan a los microservicios y al almacenamiento local.
- **Microservicios:** pruebas de los controladores con JUnit y Mockito (productos, movimientos y usuarios, incluyendo login y recuperación de clave).

### Cobertura (JaCoCo)

| Módulo | Cobertura de instrucciones |
|---|---|
| `viewmodel` (InventarioViewModel) | 95% |
| `data` → `RepositorioInventario` | 99% |
| `model` | 96% |

La cobertura se mide sobre la lógica de la app. Las clases que dependen del framework de Android (pantallas Compose, almacenamiento con SharedPreferences y notificaciones) no se prueban con pruebas unitarias; esas partes las validé a mano en el emulador. Por eso el total general del informe es menor.

Las capturas del informe están en la carpeta `evidencia/`:

- `evidencia/cobertura-general.png`
- `evidencia/cobertura-repositorio.png`

Para generar el informe de nuevo: `gradlew.bat createDebugUnitTestCoverageReport` y abrir `app/build/reports/coverage/test/debug/index.html`.

## APK firmado

- APK: `app/release/app-release.apk`
- Archivo de clave (.jks): `keystore/inventario.jks`
- Alias: `inventario`
- Clave del almacén y de la llave: `inventario123` (llave creada solo para este proyecto).
- Datos de firma: `keystore/keystore.properties` y bloque `signingConfigs` de `app/build.gradle.kts`.
- Para generarlo de nuevo: `gradlew.bat assembleRelease` (el APK queda en `app/build/outputs/apk/release/`).
- Verificar la firma: `apksigner verify --print-certs app-release.apk`.

El APK release se genera con la optimización de código (R8) desactivada, porque con ella la app se cerraba al abrir. Probé el APK firmado en el emulador y funciona igual que la versión de depuración.

## Código fuente

- App móvil: https://github.com/sebastian0975/InventarioMovilTI
- Microservicio de productos: https://github.com/sebastian0975/inventario-api
- Microservicio de movimientos: https://github.com/sebastian0975/inventario-movimientos
- Microservicio de usuarios: https://github.com/sebastian0975/inventario-usuarios

## Evidencia de trabajo

- Todos los commits de los cuatro repositorios son míos, porque desarrollé el proyecto de forma individual.
- Planificación en Trello: https://trello.com/b/NRLBnAWz/inventario-movil-ti

## Documentación técnica

Ver `DOCUMENTACION_TECNICA.md`.
