# Inventario Móvil TI

## Descripción del proyecto

Este proyecto consiste en una aplicación móvil para gestionar el inventario de productos tecnológicos. Su objetivo es facilitar el registro y control de productos, movimientos de stock y usuarios.

La aplicación fue desarrollada como parte de la asignatura Desarrollo de Aplicaciones Móviles.

## Tecnologías utilizadas

- Kotlin.
- Android Studio.
- Jetpack Compose.
- Material Design 3.
- Retrofit.
- Gson.
- Spring Boot.
- Java.
- Maven.
- H2 Database.

## Aplicación móvil

La aplicación fue desarrollada en Kotlin utilizando Android Studio y Jetpack Compose.

Para organizar el código utilicé la arquitectura MVVM, separando las pantallas, la lógica y los datos.

La aplicación permite trabajar con productos, usuarios y movimientos de inventario.

## Microservicios

Para conectar la aplicación con la base de datos desarrollé tres microservicios utilizando Spring Boot.

- **Productos:** permite consultar, registrar, modificar y eliminar productos. Puerto 8080.
- **Movimientos:** permite gestionar los movimientos del inventario. Puerto 8081.
- **Usuarios:** permite gestionar los usuarios del sistema. Puerto 8082.

Cada microservicio cuenta con sus propios endpoints REST y utiliza H2 como base de datos.

## API externa

También incorporé una API externa llamada DummyJSON para obtener información de productos tecnológicos y mostrarla en la aplicación.

## Pruebas unitarias

Realicé pruebas unitarias para comprobar el funcionamiento de la aplicación y de los microservicios.

En total, el proyecto cuenta con 19 pruebas unitarias:

- 4 pruebas de la aplicación Android.
- 5 pruebas del microservicio de productos.
- 5 pruebas del microservicio de movimientos.
- 5 pruebas del microservicio de usuarios.

## APK firmado

Generé una versión Release del proyecto Android y realicé el proceso de firma del APK para dejar preparada la aplicación para su publicación.

## Documentación técnica

En este repositorio también se encuentra el archivo `DOCUMENTACION_TECNICA.md`, donde se explica la estructura del proyecto, las tecnologías utilizadas, los microservicios y las pruebas realizadas.

## Desarrollo del proyecto

El desarrollo de este proyecto fue realizado de manera individual, incluyendo la aplicación móvil, los microservicios, las pruebas unitarias y la documentación.