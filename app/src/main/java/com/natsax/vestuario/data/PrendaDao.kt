package com.natsax.vestuario.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PrendaDao {
    @Query("SELECT * FROM prendas ORDER BY fechaRegistro DESC")
    fun todas(): Flow<List<Prenda>>

    @Query("SELECT * FROM prendas WHERE id = :id")
    fun porId(id: Long): Flow<Prenda?>

    @Query("SELECT clave FROM prendas WHERE clave LIKE :prefijo || '-%'")
    suspend fun clavesConPrefijo(prefijo: String): List<String>

    @Query("SELECT etiquetas FROM prendas")
    suspend fun todasLasEtiquetas(): List<String>

    @Insert
    suspend fun insertar(prenda: Prenda): Long

    @Update
    suspend fun actualizar(prenda: Prenda)

    @Delete
    suspend fun borrar(prenda: Prenda)
}
