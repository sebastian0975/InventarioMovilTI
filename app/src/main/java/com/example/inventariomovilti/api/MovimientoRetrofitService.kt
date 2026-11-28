package com.example.inventariomovilti.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MovimientoRetrofitService {

    private const val BASE_URL = "http://10.0.2.2:8081/"

    val api: MovimientoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovimientoApi::class.java)
    }
}