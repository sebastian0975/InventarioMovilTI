# DOCUMENTACIÓN TÉCNICA
## Inventario Móvil TI

### 1. Descripción del proyecto

Inventario Móvil TI es una aplicación móvil para gestionar productos tecnológicos, controlar existencias y registrar movimientos de inventario.

### 2. Tecnologías utilizadas

**Aplicación móvil**
- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material Design 3.
- Retrofit.
- Gson.
- Arquitectura MVVM.

**Backend**
- Java.
- Spring Boot.
- Spring Data JPA.
- Hibernate.
- Maven.
- H2.

### 3. Arquitectura

La aplicación utiliza el patrón MVVM:

- Model: contiene los modelos de datos.
- View: contiene las pantallas.
- ViewModel: administra los datos y la lógica de la aplicación.
- Repository: administra el acceso a los datos.

### 4. Microservicios

**Productos**
- Puerto: 8080.
- Entidad: Producto.
- Endpoint: `/api/productos`.
- Operaciones programadas: GET, POST, PUT y DELETE.

**Movimientos**
- Puerto: 8081.
- Entidad: Movimiento.
- Endpoint: `/api/movimientos`.
- Operaciones programadas: GET, POST, PUT y DELETE.

**Usuarios**
- Puerto: 8082.
- Entidad: Usuario.
- Endpoint: `/api/usuarios`.
- Operaciones programadas: GET, POST, PUT y DELETE.

### 5. API externa

Se utiliza DummyJSON mediante Retrofit para consultar productos de la categoría laptops.

### 6. Persistencia

Los microservicios utilizan H2 y Spring Data JPA para gestionar los datos.

La aplicación también utiliza SharedPreferences para almacenar información localmente.

### 7. Pruebas unitarias

Se registran 19 pruebas ejecutadas correctamente:
- 4 pruebas de Android.
- 5 pruebas de productos.
- 5 pruebas de movimientos.
- 5 pruebas de usuarios.

Se utiliza Mockito para simular dependencias en las pruebas de los controladores.

### 8. Generación del APK

Se generó una versión release del APK firmada digitalmente mediante Android Studio, utilizando un archivo de clave JKS.