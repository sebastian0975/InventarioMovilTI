package com.example.inventariomovilti.api

import retrofit2.Call
import retrofit2.http.*

data class ProductoRemoto(
    val id: Long? = null,
    val nombre: String,
    val stock: Int,
    val minimo: Int
)

interface ProductoApi {

    @GET("api/productos")
    fun obtenerProductos(): Call<List<ProductoRemoto>>

    @POST("api/productos")
    fun crearProducto(
        @Body producto: ProductoRemoto
    ): Call<ProductoRemoto>

    @PUT("api/productos/{id}")
    fun actualizarProducto(
        @Path("id") id: Long,
        @Body producto: ProductoRemoto
    ): Call<ProductoRemoto>

    @DELETE("api/productos/{id}")
    fun eliminarProducto(
        @Path("id") id: Long
    ): Call<Void>
}