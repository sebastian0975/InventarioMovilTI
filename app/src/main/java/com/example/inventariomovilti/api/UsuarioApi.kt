package com.example.inventariomovilti.api

import retrofit2.http.*

data class UsuarioRemoto(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val rol: String,
    val telefono: String = "",
    // El servidor nunca devuelve la clave, por eso puede llegar nula
    val clave: String? = ""
)

interface UsuarioApi {

    @GET("api/usuarios")
    suspend fun obtenerUsuarios(): List<UsuarioRemoto>

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body usuario: UsuarioRemoto): UsuarioRemoto

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body usuario: UsuarioRemoto
    ): UsuarioRemoto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)

    @POST("api/usuarios/login")
    suspend fun login(@Body datos: UsuarioRemoto): UsuarioRemoto

    @POST("api/usuarios/recuperar")
    suspend fun recuperarClave(@Body datos: UsuarioRemoto): UsuarioRemoto
}
