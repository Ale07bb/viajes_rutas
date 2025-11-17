package com.example.viajes_rutas.data.remote

import com.example.viajes_rutas.data.model.CreateRouteRequest
import com.example.viajes_rutas.data.model.RouteDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RoutesApi {
    @GET("routes")
    suspend fun getRoutes(): List<RouteDto>

    @GET("routes/{username}")
    suspend fun getRoutesByUser(@Path("username") username: String): List<RouteDto>

    @POST("routes")
    suspend fun createRoute(@Body body: CreateRouteRequest): RouteDto

    @PUT("routes/{id}")
    suspend fun updateRoute(@Path("id") id: Int, @Body body: CreateRouteRequest): RouteDto

    @DELETE("routes/{id}")
    suspend fun deleteRoute(@Path("id") id: Int): Response<Unit>
}