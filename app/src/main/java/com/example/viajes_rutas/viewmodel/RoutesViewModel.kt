package com.example.viajes_rutas.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viajes_rutas.data.model.RouteDto
import com.example.viajes_rutas.data.repository.RoutesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutesViewModel(
    private val repository: RoutesRepository = RoutesRepository()
) : ViewModel() {

    private val _routes = MutableStateFlow<List<RouteDto>>(emptyList())
    val routes = _routes.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun loadRoutes(username: String?) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _routes.value = repository.getRoutes(username)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun createRoute(name: String, username: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                repository.createRoute(name, username)
                loadRoutes(username)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateRoute(id: Int, name: String, username: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                repository.updateRoute(id, name, username)
                loadRoutes(username)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteRoute(id: Int, username: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                repository.deleteRoute(id)
                loadRoutes(username)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}
