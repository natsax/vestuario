package com.natsax.vestuario.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File

/** Todo lo que la app sabe hacer con las prendas guardadas en el teléfono. */
class Closet(
    private val dao: PrendaDao,
    private val catalogo: CatalogoDao,
    private val bitacora: BitacoraDao,
) {
    val prendas = dao.todas()

    /** Tipos de fábrica más los que agregó la usuaria. */
    val tipos: Flow<List<Tipo>> = catalogo.tipos().map { propios ->
        Opciones.tipos + propios.map { Tipo(it.nombre, it.prefijo, it.capa, propio = true) }
    }

    /** Colores de fábrica más los que agregó la usuaria. */
    val colores: Flow<List<ColorPrenda>> = catalogo.colores().map { propios ->
        Opciones.colores + propios.map { ColorPrenda(it.nombre, it.argb, propio = true) }
    }

    /** Devuelve un mensaje si no se pudo agregar. */
    suspend fun agregarTipo(nombre: String, prefijo: String, capa: String): String? {
        val n = nombre.trim()
        val p = prefijo.trim().uppercase()
        val actuales = tipos.first()
        return when {
            n.isEmpty() -> "Escribe el nombre del tipo."
            actuales.any { it.nombre.equals(n, ignoreCase = true) } -> "Ya existe un tipo con ese nombre."
            !Regex("[A-Z]{2,4}").matches(p) -> "La clave debe tener de 2 a 4 letras, sin acentos."
            actuales.any { it.prefijo == p } -> "Esas letras ya las usa otro tipo."
            else -> { catalogo.agregarTipo(TipoPropio(nombre = n, prefijo = p, capa = capa)); null }
        }
    }

    suspend fun agregarColor(nombre: String, argb: Long): String? {
        val n = nombre.trim()
        return when {
            n.isEmpty() -> "Escribe el nombre del color."
            colores.first().any { it.nombre.equals(n, ignoreCase = true) } -> "Ya existe un color con ese nombre."
            else -> { catalogo.agregarColor(ColorPropio(nombre = n, argb = argb)); null }
        }
    }

    /** Solo se borra si ninguna prenda lo usa. Devuelve un mensaje si no se pudo. */
    suspend fun borrarTipo(nombre: String): String? {
        val usadas = catalogo.prendasDeTipo(nombre)
        if (usadas > 0) return "No se puede borrar: $usadas prenda(s) usan este tipo."
        catalogo.borrarTipo(nombre)
        return null
    }

    suspend fun borrarColor(nombre: String): String? {
        val usadas = catalogo.prendasDeColor(nombre)
        if (usadas > 0) return "No se puede borrar: $usadas prenda(s) usan este color."
        catalogo.borrarColor(nombre)
        return null
    }

    fun prenda(id: Long) = dao.porId(id)

    /** Siguiente clave libre para un tipo, por ejemplo BLU-008. */
    suspend fun siguienteClave(tipo: Tipo): String {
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

    // Bitácora

    fun observaciones(prendaId: Long) = bitacora.observaciones(prendaId)

    suspend fun agregarObservacion(prendaId: Long, texto: String) {
        if (texto.isBlank()) return
        bitacora.agregarObservacion(Observacion(prendaId = prendaId, fecha = System.currentTimeMillis(), texto = texto.trim()))
    }

    suspend fun borrarObservacion(id: Long) = bitacora.borrarObservacion(id)

    /** Suma un uso a cada prenda y lo anota para el calendario. */
    suspend fun registrarUso(prendas: List<Prenda>, outfitId: Long = 0) {
        val ahora = System.currentTimeMillis()
        prendas.forEach { p ->
            bitacora.agregarUso(Uso(prendaId = p.id, fecha = ahora, outfitId = outfitId))
            dao.actualizar(p.copy(vecesUsada = p.vecesUsada + 1, ultimoUso = ahora))
        }
    }

    suspend fun cambiarReparacion(prenda: Prenda, necesita: Boolean, nota: String) {
        dao.actualizar(
            prenda.copy(
                necesitaReparacion = necesita,
                reparacionNota = if (necesita) nota.trim() else "",
                estado = when {
                    necesita -> Prenda.ESTADO_REPARACION
                    prenda.estado == Prenda.ESTADO_REPARACION -> Prenda.ESTADO_EN_USO
                    else -> prenda.estado
                },
            ),
        )
    }

    // Outfits

    val outfits = bitacora.outfits()

    suspend fun guardarOutfit(outfit: Outfit): Long =
        if (outfit.id == 0L) bitacora.agregarOutfit(outfit) else { bitacora.actualizarOutfit(outfit); outfit.id }

    suspend fun borrarOutfit(id: Long) = bitacora.borrarOutfit(id)

    suspend fun borrar(prenda: Prenda) {
        bitacora.borrarObservacionesDe(prenda.id)
        dao.borrar(prenda)
        File(prenda.fotoFrente).delete()
        File(prenda.fotoEspalda).delete()
    }
}
