package com.example.viajes_rutas.ui.routes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viajes_rutas.data.model.RouteDto
import com.example.viajes_rutas.viewmodel.RoutesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutesListScreen(
    username: String,
    onOpenRoute: (routeId: Int, routeName: String) -> Unit,
    onBack: () -> Unit,
    vm: RoutesViewModel = viewModel()
) {
    val routes by vm.routes.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    var showCreate by remember { mutableStateOf(false) }
    var showEditFor by remember { mutableStateOf<RouteDto?>(null) }

    LaunchedEffect(username) { vm.loadRoutes(username) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rutas de $username") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    TextButton(onClick = { showCreate = true }) { Text("Crear Ruta") }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                error != null -> Text("Error: $error", Modifier.align(Alignment.Center))
                else -> LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    items(routes) { r ->
                        RouteItem(
                            route = r,
                            onOpen = { onOpenRoute(r.id, r.name) },
                            onEdit = { showEditFor = r },
                            onDelete = { vm.deleteRoute(r.id, username) }
                        )
                        Divider()
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateOrEditRouteDialog(
            title = "Crear Ruta",
            initial = "",
            onDismiss = { showCreate = false },
            onConfirm = { name ->
                vm.createRoute(name, username)
                showCreate = false
            }
        )
    }

    showEditFor?.let { toEdit ->
        CreateOrEditRouteDialog(
            title = "Editar Ruta",
            initial = toEdit.name,
            onDismiss = { showEditFor = null },
            onConfirm = { newName ->
                vm.updateRoute(toEdit.id, newName, username)
                showEditFor = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateOrEditRouteDialog(
    title: String,
    initial: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { if (text.trim().isNotEmpty()) onConfirm(text.trim()) }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("Nombre de la ruta") }
            )
        }
    )
}
