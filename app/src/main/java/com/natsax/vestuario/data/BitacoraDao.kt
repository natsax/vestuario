package com.natsax.vestuario.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BitacoraDao {
    @Query("SELECT * FROM observaciones WHERE prendaId = :prendaId ORDER BY fecha DESC")
    fun observaciones(prendaId: Long): Flow<List<Observacion>>

    @Insert
    suspend fun agregarObservacion(o: Observacion)

    @Query("DELETE FROM observaciones WHERE id = :id")
    suspend fun borrarObservacion(id: Long)

    @Query("SELECT * FROM observaciones")
    suspend fun todasLasObservaciones(): List<Observacion>

    @Insert
    suspend fun agregarUso(u: Uso)

    @Query("SELECT * FROM usos")
    suspend fun todosLosUsos(): List<Uso>

    @Query("SELECT * FROM usos ORDER BY fecha")
    fun usos(): Flow<List<Uso>>

    @Query("SELECT * FROM outfits ORDER BY fecha DESC")
    fun outfits(): Flow<List<Outfit>>

    @Query("SELECT * FROM outfits")
    suspend fun listaOutfits(): List<Outfit>

    @Insert
    suspend fun agregarOutfit(o: Outfit): Long

    @Update
    suspend fun actualizarOutfit(o: Outfit)

    @Query("DELETE FROM outfits WHERE id = :id")
    suspend fun borrarOutfit(id: Long)

    @Query("SELECT * FROM inspiraciones ORDER BY fecha DESC")
    fun inspiraciones(): Flow<List<Inspiracion>>

    @Query("SELECT * FROM inspiraciones")
    suspend fun listaInspiraciones(): List<Inspiracion>

    @Insert
    suspend fun agregarInspiracion(i: Inspiracion): Long

    @Update
    suspend fun actualizarInspiracion(i: Inspiracion)

    @Query("DELETE FROM inspiraciones WHERE id = :id")
    suspend fun borrarInspiracion(id: Long)

    @Query("DELETE FROM observaciones WHERE prendaId = :prendaId")
    suspend fun borrarObservacionesDe(prendaId: Long)
}
