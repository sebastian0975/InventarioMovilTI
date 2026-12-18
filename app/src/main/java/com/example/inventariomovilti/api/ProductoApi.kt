package com.example.inventariomovilti.api

import retrofit2.http.*

data class ProductoRemoto(
    val id: Long? = null,
    val nombre: String,
    val stock: Int,
    val minimo: Int
)

interface ProductoApi {

    @GET("api/productos")
    suspend fun obtenerProductos(): List<ProductoRemoto>

    @POST("api/productos")
    suspend fun crearProducto(
        @Body producto: ProductoRemoto
    ): ProductoRemoto

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: Long,
        @Body producto: ProductoRemoto
    ): ProductoRemoto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(
        @Path("id") id: Long
    )
}
