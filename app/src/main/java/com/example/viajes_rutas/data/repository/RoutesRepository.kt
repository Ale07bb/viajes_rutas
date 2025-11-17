package com.example.viajes_rutas.data.repository

import com.example.viajes_rutas.data.model.*
import com.example.viajes_rutas.data.remote.ApiClient
import com.example.viajes_rutas.data.remote.LocationsApi
import com.example.viajes_rutas.data.remote.RoutesApi

class RoutesRepository(
    private val routesApi: RoutesApi = ApiClient.routesApi,
    private val locationsApi: LocationsApi = ApiClient.locationsApi
) {
    suspend fun getRoutes(username: String?): List<RouteDto> =
        if (username == null) routesApi.getRoutes() else routesApi.getRoutesByUser(username)

    suspend fun createRoute(name: String, username: String): RouteDto =
        routesApi.createRoute(CreateRouteRequest(name, username))

    suspend fun updateRoute(id: Int, name: String, username: String): RouteDto =
        routesApi.updateRoute(id, CreateRouteRequest(name, username))

    suspend fun deleteRoute(id: Int) {
        routesApi.deleteRoute(id)
    }

    suspend fun getLocationsByRoute(routeId: Int): List<LocationDto> =
        locationsApi.getLocationsByRoute(routeId)

    suspend fun addLocation(routeId: Int, lat: Double, lon: Double): LocationDto =
        locationsApi.createLocation(CreateLocationRequest(lat, lon, routeId))

    suspend fun updateLocation(id: Int, routeId: Int, lat: Double, lon: Double): LocationDto =
        locationsApi.updateLocation(id, CreateLocationRequest(lat, lon, routeId))

    suspend fun deleteLocation(id: Int) {
        locationsApi.deleteLocation(id)
    }
}
