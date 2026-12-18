package com.natsax.vestuario.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogoDao {
    @Query("SELECT * FROM tipos_propios ORDER BY nombre")
    fun tipos(): Flow<List<TipoPropio>>

    @Query("SELECT * FROM colores_propios ORDER BY nombre")
    fun colores(): Flow<List<ColorPropio>>

    @Query("SELECT * FROM tipos_propios")
    suspend fun listaTipos(): List<TipoPropio>

    @Query("SELECT * FROM colores_propios")
    suspend fun listaColores(): List<ColorPropio>

    @Insert
    suspend fun agregarTipo(tipo: TipoPropio)

    @Insert
    suspend fun agregarColor(color: ColorPropio)

    @Query("DELETE FROM tipos_propios WHERE nombre = :nombre")
    suspend fun borrarTipo(nombre: String)

    @Query("DELETE FROM colores_propios WHERE nombre = :nombre")
    suspend fun borrarColor(nombre: String)

    @Query("SELECT COUNT(*) FROM prendas WHERE tipo = :nombre")
    suspend fun prendasDeTipo(nombre: String): Int

    @Query("SELECT COUNT(*) FROM prendas WHERE color = :nombre")
    suspend fun prendasDeColor(nombre: String): Int
}
