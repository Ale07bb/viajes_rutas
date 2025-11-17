package com.example.viajes_rutas.ui.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viajes_rutas.R
import com.example.viajes_rutas.viewmodel.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.MapsInitializer.Renderer
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteMapScreen(
    routeId: Int,
    routeName: String,
    username: String,
    onBack: () -> Unit,
    vm: MapViewModel = viewModel()
) {
    val locations by vm.locations.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()
    val pending by vm.pendingPoint.collectAsState()

    val defaultCenter = LatLng(-17.7833, -63.1821) // Santa Cruz (ejemplo)
    val initial = locations.firstOrNull()?.let { LatLng(it.latitude, it.longitude) } ?: defaultCenter

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(initial, 13f)
    }

    var showDeleteFor by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(routeId) { vm.load(routeId) }

    // Inicializa Maps (evita NPE al crear BitmapDescriptor)
    val context = LocalContext.current
    var mapsReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        runCatching { MapsInitializer.initialize(context, Renderer.LATEST) { } }
        mapsReady = true
    }

    // Íconos PNG escalados por altura en dp
    val stopIcon: BitmapDescriptor? = remember(mapsReady) {
        if (!mapsReady) null
        else descriptorFromResByHeightDp(context, R.drawable.marcadorn, targetHeightDp = 36f)
    }
    val destinationIcon: BitmapDescriptor? = remember(mapsReady) {
        if (!mapsReady) null
        else descriptorFromResByHeightDp(context, R.drawable.marcador, targetHeightDp = 40f)
    }

    // Orden cronológico por id (primero creado = destino fijo)
    val ordered = remember(locations) { locations.sortedBy { it.id } }
    val destinationId = ordered.firstOrNull()?.id

    // Auto-encuadre a todos los puntos
    LaunchedEffect(ordered) {
        if (ordered.isNotEmpty()) {
            val b = LatLngBounds.Builder()
            ordered.forEach { b.include(LatLng(it.latitude, it.longitude)) }
            cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(b.build(), 80))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$routeName · $username") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pending != null) {
                    Button(
                        onClick = { vm.addPendingPoint(routeId) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Agregar punto") }
                } else {
                    Text("Toca el mapa para seleccionar una parada…")
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapClick = { latLng -> vm.setPendingPoint(latLng.latitude, latLng.longitude) }
            ) {
                // Dibuja destino (rojo, fijo) y paradas (negro)
                ordered.forEachIndexed { index, loc ->
                    val isDestination = (loc.id == destinationId) // <-- rojo fijo: el primero creado
                    val icon = if (isDestination) destinationIcon else stopIcon

                    Marker(
                        state = MarkerState(LatLng(loc.latitude, loc.longitude)),
                        title = if (isDestination) "Destino" else "Parada ${index + 1}",
                        snippet = "Route ${loc.routeId}",
                        icon = icon, // si es null, usa default
                        zIndex = if (isDestination) 2f else 1f,
                        onClick = {
                            showDeleteFor = loc.id
                            true
                        }
                    )
                }

                // Trazo en orden de creación (inicia en el destino y sigue por las paradas)
                if (ordered.size >= 2) {
                    Polyline(points = ordered.map { LatLng(it.latitude, it.longitude) })
                }

                // Punto pendiente (previo a guardar) como parada negra
                pending?.let { (lat, lon) ->
                    Marker(
                        state = MarkerState(LatLng(lat, lon)),
                        title = "Nueva parada",
                        icon = stopIcon,
                        zIndex = 1.5f
                    )
                }
            }

            if (loading) CircularProgressIndicator(Modifier.align(Alignment.Center))
            error?.let { Text("Error: $it", Modifier.align(Alignment.BottomCenter)) }
        }
    }

    // Confirmación de eliminación
    showDeleteFor?.let { id ->
        AlertDialog(
            onDismissRequest = { showDeleteFor = null },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteLocation(id, routeId)
                    showDeleteFor = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteFor = null }) { Text("Cancelar") }
            },
            title = { Text("Eliminar punto") },
            text = { Text("¿Deseas eliminar el punto #$id?") }
        )
    }
}

/**
 * Crea un BitmapDescriptor desde un PNG escalándolo a una ALTURA en dp.
 * Mantiene la proporción. Si falla, devuelve null (el Marker usará el icono por defecto).
 */
private fun descriptorFromResByHeightDp(
    context: Context,
    resId: Int,
    targetHeightDp: Float
): BitmapDescriptor? = runCatching {
    val dm = context.resources.displayMetrics
    val targetH = (targetHeightDp * dm.density).roundToInt().coerceAtLeast(1)
    val original: Bitmap = BitmapFactory.decodeResource(context.resources, resId) ?: return@runCatching null
    val ratio = targetH / original.height.toFloat()
    val targetW = (original.width * ratio).roundToInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(original, targetW, targetH, true)
    BitmapDescriptorFactory.fromBitmap(scaled)
}.getOrNull()
