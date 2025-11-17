package com.example.viajes_rutas.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {
    private const val BASE_URL = "https://apipractico4.jmacboy.com/api/"

    private val client = OkHttpClient.Builder().build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val routesApi: RoutesApi = retrofit.create(RoutesApi::class.java)
    val locationsApi: LocationsApi = retrofit.create(LocationsApi::class.java)
}
