package com.natsax.vestuario.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Nota con fecha en la bitácora de una prenda. */
@Entity(tableName = "observaciones")
data class Observacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prendaId: Long,
    val fecha: Long,
    val texto: String,
)

/** Un día en que se usó una prenda (para el calendario de uso). */
@Entity(tableName = "usos")
data class Uso(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val prendaId: Long,
    val fecha: Long,
    /** Outfit con el que se usó (0 = suelta). */
    val outfitId: Long = 0,
)

/** Un outfit guardado en la Biblioteca. */
@Entity(tableName = "outfits")
data class Outfit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val estilo: String,
    val estrellas: Int = 0,
    val favorito: Boolean = false,
    val fecha: Long,
    /** Ids de las prendas separados por coma, en orden de capas. */
    val prendas: String,
) {
    val idsPrendas: List<Long> get() = prendas.split(",").mapNotNull { it.trim().toLongOrNull() }

    companion object {
        val estilosBase = listOf("Casual", "Trabajo", "Elegante", "Deportivo", "Fiesta")
    }
}
