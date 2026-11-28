package com.example.inventariomovilti.api

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class RespuestaExterna(
    val products: List<ProductoExterno>
)

data class ProductoExterno(
    val id: Int,
    val title: String,
    val price: Double,
    val category: String
)

interface ApiExterna {

    @GET("products/category/laptops")
    fun obtenerProductos(): Call<RespuestaExterna>
}

object RetrofitExterno {

    val api: ApiExterna by lazy {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiExterna::class.java)
    }
}