package com.example.viajes_rutas.data.model

import com.google.gson.annotations.SerializedName

data class CreateLocationRequest(
    val latitude: Double,
    val longitude: Double,
    @SerializedName("route_id") val routeId: Int
)
