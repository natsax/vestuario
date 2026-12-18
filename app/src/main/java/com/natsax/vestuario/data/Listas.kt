package com.natsax.vestuario.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Algo que quieres comprar. */
@Entity(tableName = "compras")
data class Compra(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val texto: String,
    val nota: String = "",
    /** De dónde vino: "Agregado a mano" o el nombre de la inspiración. */
    val origen: String = ORIGEN_MANO,
    val comprada: Boolean = false,
    val fecha: Long,
) {
    companion object {
        const val ORIGEN_MANO = "Agregado a mano"
    }
}

/** Un outfit agendado para un día del calendario. */
@Entity(tableName = "agenda")
data class Agendado(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Día (medianoche local, en milisegundos). */
    val dia: Long,
    val nombre: String,
    /** Ids de las prendas separados por coma. */
    val prendas: String,
    /** Outfit de la Biblioteca del que salió (0 = ninguno, por ejemplo Ahorro de prendas). */
    val outfitId: Long = 0,
    /** Ya confirmaste "Lo usé". */
    val usado: Boolean = false,
) {
    val idsPrendas: List<Long> get() = prendas.split(",").mapNotNull { it.trim().toLongOrNull() }
}
