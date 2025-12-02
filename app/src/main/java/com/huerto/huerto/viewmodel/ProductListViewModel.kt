package com.huerto.huerto.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.huerto.huerto.data.ProductoRepository
import com.huerto.huerto.data.local.AppDatabase
import com.huerto.huerto.data.remote.RetrofitInstance
import com.huerto.huerto.model.Producto
import com.huerto.huerto.utils.Connectivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val productos: List<Producto>) : UiState()
    data class Error(val message: String) : UiState()
    object Empty : UiState()
}

class ProductListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProductoRepository
    private val _uiState = MutableStateFlow<UiState>(UiState.Empty)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _showSnackbar = MutableStateFlow<String?>(null)
    val showSnackbar: StateFlow<String?> = _showSnackbar.asStateFlow()

    init {
        val productoDao = AppDatabase.getDatabase(application).productoDao()
        val apiService = RetrofitInstance.api
        repository = ProductoRepository(apiService, productoDao)
    }

    fun loadProductosFromApi(onSuccess: () -> Unit) {
        if (!Connectivity.isInternetAvailable(getApplication())) {
            _showSnackbar.value = "Sin conexión a Internet"
            return
        }

        _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val productos = repository.fetchProductosFromApi()
                _uiState.value = UiState.Success(productos)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error al cargar desde API: ${e.message}")
            }
        }
    }

    fun loadProductosFromLocal(onSuccess: () -> Unit) {
        viewModelScope.launch {
            if (repository.countLocalProductos() == 0) {
                _showSnackbar.value = "No hay datos locales almacenados"
                _uiState.value = UiState.Empty
                return@launch
            }

            _uiState.value = UiState.Loading
            repository.getProductosFromLocal().collect { productos ->
                _uiState.value = UiState.Success(productos)
                onSuccess()
            }
        }
    }

    fun saveProductosToLocal(productos: List<Producto>) {
        viewModelScope.launch {
            try {
                repository.saveProductosToLocal(productos)
                _showSnackbar.value = "Datos guardados en la base de datos local."
            } catch (e: Exception) {
                _showSnackbar.value = "Error al guardar en BD: ${e.message}"
            }
        }
    }

    fun snackbarShown() {
        _showSnackbar.value = null
    }
}
