package com.natsax.vestuario.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una prenda del clóset con su ficha. */
@Entity(tableName = "prendas")
data class Prenda(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Clave que pone la app, por ejemplo BLU-007. */
    val clave: String,
    /** Nombre del tipo, ver [TipoPrenda]. */
    val tipo: String,
    val color: String,
    /** Climas separados por coma. */
    val climas: String,
    /** Hasta 3 palabras clave separadas por coma. */
    val etiquetas: String,
    val fotoFrente: String,
    val fotoEspalda: String,
    val fechaRegistro: Long,
    /** Capa en el maniquí, la pone la app según el tipo. */
    val capa: String,
    /** En uso, En reparación o En Limpieza. */
    val estado: String = ESTADO_EN_USO,
    /** Qué tan bien le queda, de 1 a 5 estrellas (0 = sin calificar). */
    val ajuste: Int = 0,
    /** Qué tan cómoda es, de 1 a 5 estrellas (0 = sin calificar). */
    val comodidad: Int = 0,
) {
    val listaClimas: List<String> get() = climas.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val listaEtiquetas: List<String> get() = etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        const val ESTADO_EN_USO = "En uso"
    }
}

