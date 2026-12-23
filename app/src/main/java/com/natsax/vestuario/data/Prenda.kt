package com.natsax.vestuario.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una prenda del clóset con su ficha. */
@Entity(tableName = "prendas")
data class Prenda(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Clave que pone la app, por ejemplo BLU-007. */
    val clave: String,
    /** Nombre del tipo, ver [Tipo]. */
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
    /** Calificación general de la bitácora, de 1 a 5 (0 = sin calificar). */
    val calificacion: Int = 0,
    val necesitaReparacion: Boolean = false,
    /** Qué le falta: botón, costura, tintorería… */
    val reparacionNota: String = "",
    val vecesUsada: Int = 0,
    /** Fecha del último uso (0 = nunca). */
    val ultimoUso: Long = 0,
    /** Ajuste en el maniquí: corrimiento (fracción del maniquí) y tamaño. */
    val posX: Float = 0f,
    val posY: Float = 0f,
    val escala: Float = 1f,
    /** La alarma de prenda olvidada no avisa antes de esta fecha. */
    val posponerAlarmaHasta: Long = 0,
) {
    /** Sigue en el clóset (no está en Limpieza ni salió). */
    val activa: Boolean get() = estado == ESTADO_EN_USO || estado == ESTADO_REPARACION || estado == ESTADO_TINTORERIA

    /** Lista para ponérsela hoy: en el clóset, sin reparación pendiente y no en tintorería. */
    val disponible: Boolean get() = activa && !necesitaReparacion && estado != ESTADO_TINTORERIA

    val enTintoreria: Boolean get() = estado == ESTADO_TINTORERIA

    val listaClimas: List<String> get() = climas.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    /** Sirve para ese clima (o para cualquiera, o no tiene clima marcado). */
    fun sirvePara(clima: String): Boolean =
        listaClimas.isEmpty() || Opciones.CUALQUIERA in listaClimas || clima in listaClimas
    val listaEtiquetas: List<String> get() = etiquetas.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        const val ESTADO_EN_USO = "En uso"
        const val ESTADO_REPARACION = "En reparación"
        const val ESTADO_LIMPIEZA = "En Limpieza"
        const val ESTADO_TINTORERIA = "En tintorería"
        /** Destinos al hacer la limpieza: la prenda sale del clóset y queda en el historial. */
        val salidas = listOf("Donada", "Vendida", "Tirada")
    }
}

