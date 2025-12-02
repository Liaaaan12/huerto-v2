package com.huerto.huerto.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.huerto.huerto.model.Producto
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos")
    fun getAllProductos(): Flow<List<Producto>>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertAll(productos: List<Producto>)

    @Query("SELECT COUNT(sku) FROM productos")
    suspend fun countProductos(): Int

    @Query("DELETE FROM productos")
    suspend fun deleteAll()
}