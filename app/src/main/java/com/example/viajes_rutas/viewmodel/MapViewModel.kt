package com.example.viajes_rutas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajes_rutas.data.model.LocationDto
import com.example.viajes_rutas.data.repository.RoutesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MapViewModel(
    private val repository: RoutesRepository = RoutesRepository()
) : ViewModel() {

    private val _locations = MutableStateFlow<List<LocationDto>>(emptyList())
    val locations = _locations.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _pendingPoint = MutableStateFlow<Pair<Double, Double>?>(null)
    val pendingPoint = _pendingPoint.asStateFlow()

    fun load(routeId: Int) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _locations.value = repository.getLocationsByRoute(routeId)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun setPendingPoint(lat: Double, lon: Double) {
        _pendingPoint.value = lat to lon
    }

    fun addPendingPoint(routeId: Int) {
        val p = _pendingPoint.value ?: return
        viewModelScope.launch {
            try {
                _loading.value = true
                repository.addLocation(routeId, p.first, p.second)
                _pendingPoint.value = null
                _locations.value = repository.getLocationsByRoute(routeId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteLocation(id: Int, routeId: Int) {
        viewModelScope.launch {
            try {
                _loading.value = true
                repository.deleteLocation(id)
                _locations.value = repository.getLocationsByRoute(routeId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}
