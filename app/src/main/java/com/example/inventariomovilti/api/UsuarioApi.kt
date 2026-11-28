package com.example.inventariomovilti.api

import retrofit2.Call
import retrofit2.http.*

data class UsuarioRemoto(
    val id: Long? = null,
    val nombre: String,
    val correo: String,
    val rol: String,
    val telefono: String = ""
)

interface UsuarioApi {

    @GET("api/usuarios")
    fun obtenerUsuarios(): Call<List<UsuarioRemoto>>

    @POST("api/usuarios")
    fun crearUsuario(@Body usuario: UsuarioRemoto): Call<UsuarioRemoto>

    @PUT("api/usuarios/{id}")
    fun actualizarUsuario(
        @Path("id") id: Long,
        @Body usuario: UsuarioRemoto
    ): Call<UsuarioRemoto>

    @DELETE("api/usuarios/{id}")
    fun eliminarUsuario(@Path("id") id: Long): Call<Void>
}