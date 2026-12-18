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
) {
    val listaClimas: List<String> get() = climas.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val listaEtiquetas: List<String> get() = etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        const val ESTADO_EN_USO = "En uso"
    }
}

enum class TipoPrenda(val nombre: String, val prefijo: String, val capa: String) {
    BLUSA("Blusa", "BLU", "Arriba"),
    PANTALON("Pantalón", "PAN", "Abajo"),
    FALDA("Falda", "FAL", "Abajo"),
    VESTIDO("Vestido", "VES", "Cuerpo completo"),
    ABRIGO("Abrigo", "ABR", "Encima"),
    ZAPATOS("Zapatos", "ZAP", "Pies"),
    ACCESORIO("Accesorio", "ACC", "Accesorio");

    companion object {
        fun deNombre(nombre: String): TipoPrenda? = entries.firstOrNull { it.nombre == nombre }
    }
}

object Opciones {
    val climas = listOf("Calor", "Templado", "Frío", "Lluvia")

    /** Colores con su muestra (ARGB). */
    val colores: List<Pair<String, Long>> = listOf(
        "Blanco" to 0xFFFFFFFF,
        "Negro" to 0xFF1C1C1C,
        "Gris" to 0xFF9E9E9E,
        "Beige" to 0xFFE3D3B8,
        "Café" to 0xFF795548,
        "Azul marino" to 0xFF1F2D5A,
        "Azul" to 0xFF3F7DD1,
        "Celeste" to 0xFFA8D4F2,
        "Verde" to 0xFF4C8C4A,
        "Amarillo" to 0xFFF2D04B,
        "Naranja" to 0xFFF08A3C,
        "Rojo" to 0xFFC8303A,
        "Rosa" to 0xFFF2A7BF,
        "Morado" to 0xFF7E57C2,
        "Dorado" to 0xFFC9A54A,
        "Plateado" to 0xFFC7CBD1,
        "Estampado" to 0x00000000,
    )
}
