package com.example.inventariomovilti.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MovimientoRetrofitService {

    private const val BASE_URL = "http://" + ConfigRed.DIRECCION + ":8081/"

    val api: MovimientoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovimientoApi::class.java)
    }
}