# Inventario Móvil TI

## Autor
Sebastián González Tapia

## Descripción
Aplicación móvil desarrollada para gestionar el inventario de productos tecnológicos, controlar existencias y registrar movimientos de stock.

## Funcionalidades
- Registro de productos.
- Validación de datos.
- Control de entradas y salidas de stock.
- Historial de movimientos.
- Alertas de stock bajo.
- Almacenamiento local.
- Resumen del inventario.
- Acceso a la cámara.
- Notificaciones.
- Consulta de productos mediante API externa.
- Gestión de usuarios.

## Tecnologías

### Aplicación móvil
- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material Design 3.
- Retrofit.
- Gson.
- MVVM.

### Backend
- Java.
- Spring Boot.
- Spring Data JPA.
- Hibernate.
- Maven.
- Base de datos H2.

## Arquitectura

La aplicación utiliza el patrón MVVM, separando la interfaz, la lógica y el acceso a los datos.

## Microservicios

| Microservicio | Puerto | Endpoint principal |
|---|---:|---|
| Productos | 8080 | `/api/productos` |
| Movimientos | 8081 | `/api/movimientos` |
| Usuarios | 8082 | `/api/usuarios` |

Los microservicios implementan operaciones GET, POST, PUT y DELETE.

## API externa

Se utiliza DummyJSON para consultar productos de la categoría laptops mediante Retrofit.

## Persistencia

- SharedPreferences para almacenamiento local en Android.
- H2 y Spring Data JPA para persistencia en los microservicios.

## Pruebas unitarias

Se ejecutaron 19 pruebas:
- 4 pruebas en Android.
- 5 pruebas en el microservicio de productos.
- 5 pruebas en el microservicio de movimientos.
- 5 pruebas en el microservicio de usuarios.

Resultado registrado: BUILD SUCCESSFUL.

## APK firmado

Se generó una versión release del APK mediante Android Studio, utilizando una clave de firma JKS.

## Ejecución

Abrir el proyecto en Android Studio y ejecutar la aplicación en un emulador o dispositivo Android.