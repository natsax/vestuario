package com.natsax.vestuario.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ListasDao {
    @Query("SELECT * FROM compras ORDER BY comprada, fecha DESC")
    fun compras(): Flow<List<Compra>>

    @Query("SELECT * FROM compras")
    suspend fun listaCompras(): List<Compra>

    @Insert
    suspend fun agregarCompra(c: Compra)

    @Update
    suspend fun actualizarCompra(c: Compra)

    @Query("DELETE FROM compras WHERE id = :id")
    suspend fun borrarCompra(id: Long)

    @Query("SELECT * FROM agenda ORDER BY dia")
    fun agenda(): Flow<List<Agendado>>

    @Query("SELECT * FROM agenda")
    suspend fun listaAgenda(): List<Agendado>

    @Query("SELECT * FROM agenda WHERE dia = :dia")
    suspend fun agendaDelDia(dia: Long): List<Agendado>

    @Query("SELECT * FROM agenda WHERE id = :id")
    suspend fun agendado(id: Long): Agendado?

    @Insert
    suspend fun agendar(a: Agendado): Long

    @Update
    suspend fun actualizarAgendado(a: Agendado)

    @Query("DELETE FROM agenda WHERE id = :id")
    suspend fun quitarAgendado(id: Long)
}
