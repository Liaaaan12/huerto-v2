package com.huerto.huerto.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.huerto.huerto.model.Producto
import com.huerto.huerto.viewmodel.ProductListViewModel
import com.huerto.huerto.viewmodel.UiState

@Composable
fun ProductListScreen(
    onNavigateToDetail: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: ProductListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarMessage by viewModel.showSnackbar.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.snackbarShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listado de Productos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (uiState is UiState.Success) {
                        IconButton(onClick = {
                            val productos = (uiState as UiState.Success).productos
                            viewModel.saveProductosToLocal(productos)
                        }) {
                            Icon(Icons.Filled.Save, contentDescription = "Almacenar en Base de Datos Local")
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is UiState.Loading -> CircularProgressIndicator()
                is UiState.Success -> {
                    if (state.productos.isEmpty()) {
                        Text("No hay productos para mostrar.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(state.productos) { producto ->
                                ProductListItem(producto = producto, onClick = {
                                    onNavigateToDetail(producto.sku)
                                })
                            }
                        }
                    }
                }
                is UiState.Error -> Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                UiState.Empty -> Text("Cargue datos desde la API o la BD Local.")
            }
        }
    }
}

@Composable
fun ProductListItem(producto: Producto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text(text = "SKU: ${producto.sku}", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = "$${producto.precio}", style = MaterialTheme.typography.titleLarge)
        }
    }
}
