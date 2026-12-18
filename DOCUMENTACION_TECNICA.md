# Documentación técnica
## Inventario Móvil TI

### 1. De qué trata el proyecto

Inventario Móvil TI es una app para Android que sirve para llevar el inventario de productos tecnológicos. Se pueden registrar productos con foto, anotar entradas y salidas de stock, ver el historial y administrar usuarios. Cada usuario entra con su cuenta y tiene permisos según su rol.

### 2. Tecnologías

**App:** Kotlin, Jetpack Compose con Material 3, Navigation Compose, Retrofit y Gson, corrutinas, arquitectura MVVM.

**Backend:** Java con Spring Boot, Spring Data JPA, Maven y H2.

### 3. Arquitectura de la app (MVVM)

- **Model** (`model`): `Producto`, `Movimiento`, `Rol` y las excepciones propias.
- **View** (`ui/screens`): las pantallas en Compose. Solo muestran datos y llaman al ViewModel.
- **ViewModel** (`InventarioViewModel`): guarda el estado (productos, movimientos, usuarios, usuario actual, mensajes) y tiene la lógica de la app. No usa nada de la interfaz.
- **Repository** (`RepositorioInventario`): junta el almacenamiento local con los microservicios.
- **Validadores** (`ValidadorProducto`, `ValidadorUsuario`, `ValidadorMovimiento`): reglas de validación separadas de las pantallas.

El ViewModel recibe el repositorio por constructor (`InventarioViewModelFactory`), así en las pruebas se puede reemplazar por versiones falsas.

### 4. Programación orientada a objetos

- `Movimiento` es una clase abstracta con `Entrada` y `Salida` como clases hijas (herencia).
- Cada hija implementa `aplicar` y `revertir` a su manera: la entrada suma stock y la salida lo resta (polimorfismo). El ViewModel solo llama a `movimiento.aplicar(stock)` sin preguntar de qué tipo es.
- Las excepciones propias heredan de `InventarioException`: `StockInsuficienteException` y `DatosInvalidosException`. Se lanzan, por ejemplo, al sacar más stock del que hay o al usar una cantidad menor a 1, y el ViewModel las captura para mostrar un mensaje.

### 5. Roles y permisos

Hay cuatro roles (`Rol`): Administrador, Bodeguero, Vendedor y Supervisor. Cada uno tiene permisos distintos (tabla en el README). Las pantallas esconden los botones que el rol no puede usar y el ViewModel además revisa el permiso antes de ejecutar la acción.

### 6. Cuentas de usuario

- **Inicio de sesión:** `POST /api/usuarios/login` con correo y clave.
- **Registro:** crea el usuario con rol Vendedor.
- **Recuperar clave:** `POST /api/usuarios/recuperar` cambia la clave a partir del correo (es una recuperación simulada, no envía correos).
- **Perfil:** el usuario puede cambiar su nombre, teléfono y clave.
- El microservicio crea un administrador (`admin@inventario.cl`) si no existe.

### 7. Microservicios

Tres microservicios Spring Boot, cada uno con su entidad, repositorio, controlador y base H2 en archivo (los datos no se pierden al apagarlos).

| Servicio | Puerto | Entidad |
|---|---|---|
| Productos | 8080 | id, nombre, stock, minimo |
| Movimientos | 8081 | id, productoId, tipo, cantidad, observacion |
| Usuarios | 8082 | id, nombre, correo, rol, telefono, clave |

Todos tienen GET, POST, PUT y DELETE. El de usuarios además tiene login y recuperar clave, y responde 401 (clave incorrecta), 404 (usuario no existe) y 409 (correo repetido).

### 8. API externa

Se usa DummyJSON con Retrofit para mostrar laptops en la pantalla "Productos externos". Esa pantalla muestra estados de carga y de error y no toca los datos de los microservicios.

### 9. Almacenamiento local y externo

- **Local:** SharedPreferences guarda una copia de productos y movimientos para verlos sin conexión, y las fotos se guardan en la carpeta privada de la app. Las fotos solo existen en el teléfono porque el microservicio no las guarda.
- **Externo:** los microservicios son la fuente oficial. Para guardar, editar o eliminar la app primero se comunica con el servidor y solo cambia la pantalla si salió bien. Si no hay conexión se avisa al usuario y no se pierde nada.
- Al sincronizar se vuelve a copiar la foto local de cada producto, así no se pierde.

### 10. Recursos nativos

- **Cámara:** foto del producto (`CamaraProducto`), guardada en el almacenamiento privado de la app.
- **Vibrador:** vibra al llegar un producto al stock mínimo (`NotificadorStock.vibrar`, permiso normal `VIBRATE`).
- **Notificaciones:** aviso de stock bajo (`NotificadorStock`). Pide el permiso `POST_NOTIFICATIONS` en Android 13 o superior y el canal de notificación solo se crea en Android 8 o superior.

### 11. Animaciones

Transiciones de entrada y salida entre pantallas (`NavHost`), `AnimatedVisibility` en la alerta de stock bajo, en los mensajes y en el formulario de edición del historial, y `animateContentSize` en las tarjetas de productos.

### 12. Pruebas unitarias

Las pruebas de la app usan JUnit y clases falsas (`Fakes.kt`) que reemplazan a los microservicios y al almacenamiento local:

- `MovimientoTest`: herencia, polimorfismo y excepciones.
- `ValidadoresTest`: validadores de productos, usuarios y movimientos, y roles.
- `RepositorioInventarioTest`: repositorio.
- `InventarioViewModelTest`: ViewModel (sesión, permisos, CRUD de productos, movimientos y usuarios, errores de red).

Los microservicios tienen pruebas de sus controladores con JUnit y Mockito.

### 13. Conexión de la app con los microservicios

La dirección está en `api/ConfigRed.kt`. Con el emulador se usa `localhost` junto con `adb reverse` (o `10.0.2.2` sin `adb reverse`).

### 14. APK firmado

El APK release se genera desde Android Studio (Build > Generate Signed App Bundle / APK) y se firma con un archivo de clave JKS (`keystore/inventario.jks`). La configuración está en `signingConfigs` de `app/build.gradle.kts` y los datos en `keystore/keystore.properties`. En `rules.keep` se agregaron reglas para que el APK release no cambie los nombres de las clases que usa Gson.
