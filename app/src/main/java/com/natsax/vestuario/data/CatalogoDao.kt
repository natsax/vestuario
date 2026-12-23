package com.natsax.vestuario.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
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

    @Query("UPDATE tipos_propios SET nombre = :nuevo WHERE nombre = :viejo")
    suspend fun renombrarTipoPropio(viejo: String, nuevo: String)

    @Query("UPDATE prendas SET tipo = :nuevo WHERE tipo = :viejo")
    suspend fun renombrarTipoEnPrendas(viejo: String, nuevo: String)

    @Query("UPDATE colores_propios SET nombre = :nuevo WHERE nombre = :viejo")
    suspend fun renombrarColorPropio(viejo: String, nuevo: String)

    @Query("UPDATE prendas SET color = :nuevo WHERE color = :viejo")
    suspend fun renombrarColorEnPrendas(viejo: String, nuevo: String)

    @Transaction
    suspend fun renombrarTipo(viejo: String, nuevo: String) { renombrarTipoPropio(viejo, nuevo); renombrarTipoEnPrendas(viejo, nuevo) }

    @Transaction
    suspend fun renombrarColor(viejo: String, nuevo: String) { renombrarColorPropio(viejo, nuevo); renombrarColorEnPrendas(viejo, nuevo) }

    @Query("SELECT COUNT(*) FROM prendas WHERE tipo = :nombre")
    suspend fun prendasDeTipo(nombre: String): Int

    @Query("SELECT COUNT(*) FROM prendas WHERE color = :nombre")
    suspend fun prendasDeColor(nombre: String): Int
}
