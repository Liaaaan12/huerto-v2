package com.huerto.huerto.data

import com.huerto.huerto.data.local.ProductoDao
import com.huerto.huerto.data.remote.ApiService
import com.huerto.huerto.model.Producto
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow

class ProductoRepository(
    private val apiService: ApiService,
    private val productoDao: ProductoDao
) {
    // Cargar desde la API REST
    suspend fun fetchProductosFromApi(): List<Producto> {
        return apiService.getProductos()
    }

    // Guardar en la base de datos local
    suspend fun saveProductosToLocal(productos: List<Producto>) {
        productoDao.insertAll(productos)
    }

    // Cargar desde la base de datos local
    fun getProductosFromLocal(): Flow<List<Producto>> {
        return productoDao.getAllProductos()
    }

    // Contar productos en la base de datos local
    suspend fun countLocalProductos(): Int {
        return productoDao.countProductos()
    }

    // Obtener un producto por SKU (para la pantalla de detalle)
    fun getProductoBySku(sku: String): Flow<Producto?> {
        return productoDao.getAllProductos().map { productos ->
            productos.find { it.sku == sku }
        }
    }
}
