package com.huerto.huerto.data.remote

import com.huerto.huerto.model.Producto
import retrofit2.http.GET

interface ApiService {
    @GET("productos.json")
    suspend fun getProductos(): List<Producto>
}
