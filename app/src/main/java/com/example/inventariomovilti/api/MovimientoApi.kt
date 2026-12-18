package com.example.inventariomovilti.api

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
    suspend fun obtenerMovimientos(): List<MovimientoRemoto>

    @POST("api/movimientos")
    suspend fun crearMovimiento(@Body movimiento: MovimientoRemoto): MovimientoRemoto

    @PUT("api/movimientos/{id}")
    suspend fun actualizarMovimiento(
        @Path("id") id: Long,
        @Body movimiento: MovimientoRemoto
    ): MovimientoRemoto

    @DELETE("api/movimientos/{id}")
    suspend fun eliminarMovimiento(@Path("id") id: Long)
}
