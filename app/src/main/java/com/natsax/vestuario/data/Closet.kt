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
    private val listas: ListasDao,
) {
    val prendas = dao.todas()

    /** Tipos de fábrica más los que agregó la usuaria. */
    val tipos: Flow<List<Tipo>> = catalogo.tipos().map { propios ->
        val deFabrica = Opciones.tipos.map { it.nombre.lowercase() }.toSet()
        Opciones.tipos + propios.filter { it.nombre.lowercase() !in deFabrica }
            .map { Tipo(it.nombre, it.prefijo, it.capa, propio = true) }
    }

    /** Colores de fábrica más los que agregó la usuaria. */
    val colores: Flow<List<ColorPrenda>> = catalogo.colores().map { propios ->
        Opciones.colores + propios.map { ColorPrenda(it.nombre, it.argb, propio = true) }
    }

    /** Devuelve un mensaje si no se pudo agregar. */
    suspend fun agregarTipo(nombre: String, prefijo: String, capa: String): String? {
        val n = nombre.trim().conMayuscula()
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
        val n = nombre.trim().conMayuscula()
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

    /** Etiquetas ya usadas, en el orden en que se guardaron por primera vez. */
    suspend fun etiquetasUsadas(): List<String> = Etiquetas.enOrden(dao.todasLasEtiquetas())

    /** Cambia en todas las prendas las etiquetas [variantes] por [queda]. Devuelve cuántas prendas cambiaron. */
    suspend fun unificarEtiquetas(queda: String, variantes: List<String>): Int {
        val cambiar = variantes.map { it.lowercase() }.toSet()
        var n = 0
        dao.lista().forEach { p ->
            val actuales = p.listaEtiquetas
            if (actuales.none { it.lowercase() in cambiar }) return@forEach
            val nuevas = actuales.map { if (it.lowercase() in cambiar) queda else it }
                .distinctBy { it.lowercase() }
            dao.actualizar(p.copy(etiquetas = nuevas.joinToString(",")))
            n++
        }
        return n
    }

    suspend fun guardarNueva(prenda: Prenda): Long = dao.insertar(prenda.copy(etiquetas = etiquetasConMayuscula(prenda.etiquetas)))

    suspend fun actualizar(prenda: Prenda) = dao.actualizar(prenda.copy(etiquetas = etiquetasConMayuscula(prenda.etiquetas)))

    /**
     * Una sola vez: pone mayúscula inicial a lo que ya estaba guardado (etiquetas, tipos y colores
     * propios, outfits, compras, inspiraciones y notas) sin crear repetidos.
     */
    suspend fun ponerMayusculas() {
        catalogo.listaTipos().filter { it.nombre.conMayuscula() != it.nombre }.forEach { catalogo.renombrarTipo(it.nombre, it.nombre.conMayuscula()) }
        catalogo.listaColores().filter { it.nombre.conMayuscula() != it.nombre }.forEach { catalogo.renombrarColor(it.nombre, it.nombre.conMayuscula()) }
        dao.lista().forEach { p ->
            val e = etiquetasConMayuscula(p.etiquetas)
            if (e != p.etiquetas) dao.actualizar(p.copy(etiquetas = e))
        }
        bitacora.listaOutfits().forEach { o ->
            val n = o.copy(nombre = o.nombre.conMayuscula(), estilo = o.estilo.conMayuscula())
            if (n != o) bitacora.actualizarOutfit(n)
        }
        bitacora.listaInspiraciones().forEach { i ->
            if (i.nombre.conMayuscula() != i.nombre) bitacora.actualizarInspiracion(i.copy(nombre = i.nombre.conMayuscula()))
        }
        listas.listaCompras().forEach { c ->
            val n = c.copy(texto = c.texto.conMayuscula(), nota = c.nota.conMayuscula())
            if (n != c) listas.actualizarCompra(n)
        }
    }

    // Bitácora

    fun observaciones(prendaId: Long) = bitacora.observaciones(prendaId)

    suspend fun agregarObservacion(prendaId: Long, texto: String) {
        if (texto.isBlank()) return
        bitacora.agregarObservacion(Observacion(prendaId = prendaId, fecha = System.currentTimeMillis(), texto = texto.trim().conMayuscula()))
    }

    suspend fun borrarObservacion(id: Long) = bitacora.borrarObservacion(id)

    /** Suma un uso a cada prenda y lo anota para el calendario. [fecha] puede ser un día pasado. */
    suspend fun registrarUso(prendas: List<Prenda>, outfitId: Long = 0, fecha: Long = System.currentTimeMillis()) {
        prendas.forEach { p ->
            // Se relee la prenda para no pisar cambios recientes
            val actual = dao.buscar(p.id) ?: p
            bitacora.agregarUso(Uso(prendaId = p.id, fecha = fecha, outfitId = outfitId))
            dao.actualizar(
                p.copy(
                    vecesUsada = actual.vecesUsada + 1,
                    ultimoUso = maxOf(actual.ultimoUso, fecha),
                    posponerAlarmaHasta = 0,
                ),
            )
        }
    }

    val usos = bitacora.usos()

    // Limpieza

    suspend fun mandarALimpieza(prenda: Prenda) = dao.actualizar(prenda.copy(estado = Prenda.ESTADO_LIMPIEZA))

    suspend fun mandarATintoreria(prenda: Prenda) = dao.actualizar(prenda.copy(estado = Prenda.ESTADO_TINTORERIA))

    suspend fun regresarAlCloset(prenda: Prenda) = dao.actualizar(
        prenda.copy(estado = if (prenda.necesitaReparacion) Prenda.ESTADO_REPARACION else Prenda.ESTADO_EN_USO),
    )

    /** Donada, vendida o tirada: sale del clóset y queda en el historial con su ficha. */
    suspend fun darSalida(prenda: Prenda, destino: String) = dao.actualizar(prenda.copy(estado = destino))

    suspend fun posponerAlarma(prenda: Prenda, meses: Int = 3) =
        dao.actualizar(prenda.copy(posponerAlarmaHasta = Fechas.sumarMeses(System.currentTimeMillis(), meses)))

    /** Prendas activas que llevan más de [meses] sin usarse (contando desde el alta si nunca se usaron). */
    fun olvidadas(prendas: List<Prenda>, meses: Int, ahora: Long = System.currentTimeMillis()): List<Prenda> {
        val limite = Fechas.restarMeses(ahora, meses)
        return prendas.filter { p ->
            p.activa && p.posponerAlarmaHasta < ahora &&
                (if (p.ultimoUso > 0) p.ultimoUso else p.fechaRegistro) < limite
        }.sortedBy { if (it.ultimoUso > 0) it.ultimoUso else it.fechaRegistro }
    }

    suspend fun listaPrendas() = dao.lista()

    // Compras

    val compras = listas.compras()

    suspend fun agregarCompra(texto: String, nota: String, origen: String = Compra.ORIGEN_MANO) {
        if (texto.isBlank()) return
        listas.agregarCompra(Compra(texto = texto.trim().conMayuscula(), nota = nota.trim().conMayuscula(), origen = origen, fecha = System.currentTimeMillis()))
    }

    suspend fun marcarComprada(c: Compra, comprada: Boolean) = listas.actualizarCompra(c.copy(comprada = comprada))

    suspend fun borrarCompra(id: Long) = listas.borrarCompra(id)

    // Calendario

    val agenda = listas.agenda()

    suspend fun agendar(dia: Long, nombre: String, prendas: List<Long>, outfitId: Long = 0) {
        if (prendas.isEmpty()) return
        listas.agendar(Agendado(dia = Fechas.inicioDelDia(dia), nombre = nombre, prendas = prendas.joinToString(","), outfitId = outfitId))
    }

    suspend fun quitarAgendado(id: Long) = listas.quitarAgendado(id)

    suspend fun agendaDeHoy() = listas.agendaDelDia(Fechas.inicioDelDia())

    /** Confirma "Lo usé" de un outfit agendado: suma el uso a sus prendas ese día. */
    suspend fun confirmarAgendado(id: Long) {
        val a = listas.agendado(id) ?: return
        if (a.usado) return
        val prendas = a.idsPrendas.mapNotNull { dao.buscar(it) }
        val fecha = if (a.dia == Fechas.inicioDelDia()) System.currentTimeMillis() else a.dia + 12 * 60 * 60 * 1000
        registrarUso(prendas, a.outfitId, fecha)
        listas.actualizarAgendado(a.copy(usado = true))
    }

    suspend fun cambiarReparacion(prenda: Prenda, necesita: Boolean, nota: String) {
        dao.actualizar(
            prenda.copy(
                necesitaReparacion = necesita,
                reparacionNota = if (necesita) nota.trim() else "",
                estado = when {
                    necesita && prenda.enTintoreria -> prenda.estado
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
        outfit.copy(nombre = outfit.nombre.trim().conMayuscula(), estilo = outfit.estilo.trim().conMayuscula()).let { o ->
            if (o.id == 0L) bitacora.agregarOutfit(o) else { bitacora.actualizarOutfit(o); o.id }
        }

    suspend fun borrarOutfit(id: Long) = bitacora.borrarOutfit(id)

    // Inspiraciones

    val inspiraciones = bitacora.inspiraciones()

    /** Copia la foto a la app y crea la inspiración. Devuelve su id. */
    suspend fun agregarInspiracion(foto: File, nombre: String): Long =
        bitacora.agregarInspiracion(Inspiracion(nombre = nombre.conMayuscula(), foto = foto.absolutePath, fecha = System.currentTimeMillis()))

    suspend fun actualizarInspiracion(i: Inspiracion) = bitacora.actualizarInspiracion(i)

    suspend fun borrarInspiracion(i: Inspiracion) {
        bitacora.borrarInspiracion(i.id)
        File(i.foto).delete()
    }

    suspend fun borrar(prenda: Prenda) {
        bitacora.borrarObservacionesDe(prenda.id)
        dao.borrar(prenda)
        File(prenda.fotoFrente).delete()
        File(prenda.fotoEspalda).delete()
    }
}
