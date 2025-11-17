package com.example.viajes_rutas.data.remote

import com.example.viajes_rutas.data.model.CreateLocationRequest
import com.example.viajes_rutas.data.model.LocationDto
import retrofit2.Response
import retrofit2.http.*

interface LocationsApi {
    @GET("locations")
    suspend fun getLocations(): List<LocationDto>

    @GET("routes/{routeId}/locations")
    suspend fun getLocationsByRoute(@Path("routeId") routeId: Int): List<LocationDto>

    @POST("locations")
    suspend fun createLocation(@Body body: CreateLocationRequest): LocationDto

    @PUT("locations/{id}")
    suspend fun updateLocation(@Path("id") id: Int, @Body body: CreateLocationRequest): LocationDto

    @DELETE("locations/{id}")
    suspend fun deleteLocation(@Path("id") id: Int): Response<Unit>
}
