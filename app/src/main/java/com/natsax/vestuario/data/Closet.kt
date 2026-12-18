package com.natsax.vestuario.data

import java.io.File

/** Todo lo que la app sabe hacer con las prendas guardadas en el teléfono. */
class Closet(private val dao: PrendaDao) {
    val prendas = dao.todas()

    fun prenda(id: Long) = dao.porId(id)

    /** Siguiente clave libre para un tipo, por ejemplo BLU-008. */
    suspend fun siguienteClave(tipo: TipoPrenda): String {
        val mayor = dao.clavesConPrefijo(tipo.prefijo)
            .mapNotNull { it.substringAfter('-').toIntOrNull() }
            .maxOrNull() ?: 0
        return "%s-%03d".format(tipo.prefijo, mayor + 1)
    }

    /** Palabras clave ya usadas, para sugerirlas al escribir. */
    suspend fun etiquetasUsadas(): List<String> =
        dao.todasLasEtiquetas()
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .groupBy { it.lowercase() }
            .map { (_, iguales) -> iguales.first() }
            .sortedBy { it.lowercase() }

    suspend fun guardarNueva(prenda: Prenda): Long = dao.insertar(prenda)

    suspend fun actualizar(prenda: Prenda) = dao.actualizar(prenda)

    suspend fun borrar(prenda: Prenda) {
        dao.borrar(prenda)
        File(prenda.fotoFrente).delete()
        File(prenda.fotoEspalda).delete()
    }
}
