package com.huerto.huerto.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

// Modelo para un Producto, compatible con la API REST y la Base de Datos Local (Room)
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey
    @SerializedName("sku")
    val sku: String,
    @SerializedName("nombre")
    val nombre: String,
    @SerializedName("descripcion")
    val descripcion: String,
    @SerializedName("precio")
    val precio: Double,
    @SerializedName("imagen")
    val imagenUrl: String,
    @SerializedName("categoria")
    val categoria: String? = null
)

// Mantener CartItem por si es usado en otras partes del código original
data class CartItem(
    val product: Producto,
    val quantity: Int
)
