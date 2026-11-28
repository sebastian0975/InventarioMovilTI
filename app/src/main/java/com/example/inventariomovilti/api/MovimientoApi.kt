package com.example.inventariomovilti.api

import retrofit2.Call
import retrofit2.http.*

data class MovimientoRemoto(
    val id: Long? = null,
    val productoId: Long,
    val tipo: String,
    val cantidad: Int,
    val observacion: String
)

interface MovimientoApi {

    @GET("api/movimientos")
    fun obtenerMovimientos(): Call<List<MovimientoRemoto>>

    @POST("api/movimientos")
    fun crearMovimiento(@Body movimiento: MovimientoRemoto): Call<MovimientoRemoto>

    @PUT("api/movimientos/{id}")
    fun actualizarMovimiento(
        @Path("id") id: Long,
        @Body movimiento: MovimientoRemoto
    ): Call<MovimientoRemoto>

    @DELETE("api/movimientos/{id}")
    fun eliminarMovimiento(@Path("id") id: Long): Call<Void>
}