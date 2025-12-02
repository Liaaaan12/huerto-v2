package com.huerto.huerto.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.huerto.huerto.viewmodel.ProductListViewModel
import com.huerto.huerto.viewmodel.UiState

@Composable
fun ProductDetailScreen(
    sku: String,
    onBack: () -> Unit,
    viewModel: ProductListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Producto") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is UiState.Success -> {
                    val producto = state.productos.find { it.sku == sku }
                    if (producto != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(text = "SKU: ${producto.sku}", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Nombre: ${producto.nombre}", style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Precio: $${producto.precio}", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Descripción:", style = MaterialTheme.typography.titleSmall)
                            Text(text = producto.descripcion, style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Categoría: ${producto.categoria ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                            Text(text = "URL Imagen: ${producto.imagenUrl}", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        Text("Producto no encontrado", style = MaterialTheme.typography.headlineSmall)
                    }
                }
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                UiState.Empty -> Text("No hay datos para mostrar", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}
