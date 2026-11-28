# Documentación técnica
## Inventario Móvil TI

### 1. De qué trata el proyecto

Inventario Móvil TI es una app para Android que sirve para llevar el inventario de productos tecnológicos. Con ella se pueden registrar productos, ver cuánto stock queda, anotar entradas y salidas, y guardar usuarios.

### 2. Tecnologías que usé

**En la app**
- Kotlin y Android Studio.
- Jetpack Compose con Material 3 para las pantallas.
- Retrofit y Gson para conectarme a los microservicios y a la API externa.
- Arquitectura MVVM.

**En el backend**
- Java con Spring Boot.
- Spring Data JPA e Hibernate.
- Maven.
- H2 como base de datos.

### 3. Arquitectura

La app está hecha con MVVM, que separa el código en partes:

- **Model:** las clases con los datos (Producto, Movimiento).
- **View:** las pantallas hechas con Compose.
- **ViewModel:** guarda los datos y tiene la lógica de la app (`InventarioViewModel`).
- **Repository:** guarda y carga los datos locales (`RepositorioInventario`).

La carpeta `api` tiene las interfaces y los servicios de Retrofit para hablar con los microservicios.

### 4. Microservicios

Hice tres microservicios con Spring Boot. Cada uno tiene su entidad, su repositorio y su controlador, y todos tienen las operaciones GET, POST, PUT y DELETE.

**Productos**
- Puerto 8080.
- Endpoint: `/api/productos`.
- Entidad Producto: id, nombre, stock y minimo.

**Movimientos**
- Puerto 8081.
- Endpoint: `/api/movimientos`.
- Entidad Movimiento: id, productoId, tipo, cantidad y observacion.

**Usuarios**
- Puerto 8082.
- Endpoint: `/api/usuarios`.
- Entidad Usuario: id, nombre, correo, rol y telefono.

### 5. API externa

Usé DummyJSON con Retrofit para traer los productos de la categoría laptops. Es una API pública que ya existe en internet, así que solo la consulto y no puedo cambiarla. En cambio, los microservicios los programé yo, entonces ahí sí puedo cambiar los datos, los endpoints y la base de datos.

### 6. Dónde se guardan los datos

Los microservicios guardan los datos en H2, en archivos dentro de la carpeta de cada proyecto, así que no se pierden al apagar el servicio. Como uso `ddl-auto=update`, si agrego un campo nuevo a una entidad, H2 crea la columna sola y no borra lo que ya estaba guardado.

La app además usa SharedPreferences para guardar datos en el celular.

### 7. Cómo se conecta la app con los microservicios

La dirección está en un solo archivo: `ConfigRed.kt`, dentro de la carpeta `api`. Los tres servicios de Retrofit (`RetrofitService`, `MovimientoRetrofitService` y `UsuarioRetrofitService`) usan esa dirección. Así, si hay que cambiarla, se cambia en un solo lugar.

Hay dos opciones:

- **`10.0.2.2`:** es la dirección con la que el emulador llega al computador. No necesita nada más.
- **`localhost`:** funciona si antes se ejecutan estos comandos, cada vez que se enciende el emulador:

```
adb reverse tcp:8080 tcp:8080
adb reverse tcp:8081 tcp:8081
adb reverse tcp:8082 tcp:8082
```

En mi computador `10.0.2.2` daba error de tiempo de espera (timeout) en los tres puertos, así que usé `localhost` con `adb reverse` y funcionó.

### 8. Pruebas unitarias

Hay 19 pruebas y todas pasan:
- 4 de la app Android (validación de productos).
- 5 del microservicio de productos.
- 5 del microservicio de movimientos.
- 5 del microservicio de usuarios.

En los microservicios usé Mockito para simular el repositorio, así las pruebas no necesitan la base de datos real. Las de movimientos prueban el PUT, y las de usuarios revisan también el teléfono.

### 9. Cambio que realicé: teléfono en usuarios

Para practicar una modificación agregué el campo `telefono` a los usuarios:

- **Base de datos:** H2 creó la columna `telefono` sola.
- **Microservicio:** agregué el campo en la entidad `Usuario` y en el PUT del controlador.
- **App:** `UsuarioRemoto` tiene el campo nuevo y `UsuariosScreen` tiene un cuadro para escribir el teléfono y lo muestra en la lista.

### 10. APK firmado

Generé el APK release desde Android Studio y lo firmé con un archivo de clave JKS.