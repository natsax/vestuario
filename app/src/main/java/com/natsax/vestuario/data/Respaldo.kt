package com.natsax.vestuario.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Respaldo del clóset en un solo archivo .zip (datos en JSON + fotos) para
 * pasarlo a otro teléfono o a otra versión de la app, y resumen en texto
 * para pegarlo en una IA.
 */
class Respaldo(
    private val context: Context,
    private val prendas: PrendaDao,
    private val catalogo: CatalogoDao,
    private val bitacora: BitacoraDao,
    private val listas: ListasDao,
) {
    data class Resultado(val prendasNuevas: Int, val prendasRepetidas: Int, val tipos: Int, val colores: Int, val outfits: Int = 0)

    suspend fun exportar(destino: Uri): Int = withContext(Dispatchers.IO) {
        val lista = prendas.lista()
        val json = JSONObject()
        json.put("app", "Vestuario")
        json.put("formato", FORMATO)
        json.put("fecha", System.currentTimeMillis())
        json.put("tiposPropios", JSONArray().apply {
            catalogo.listaTipos().forEach {
                put(JSONObject().put("nombre", it.nombre).put("prefijo", it.prefijo).put("capa", it.capa))
            }
        })
        json.put("coloresPropios", JSONArray().apply {
            catalogo.listaColores().forEach { put(JSONObject().put("nombre", it.nombre).put("argb", it.argb)) }
        })
        val fotos = mutableListOf<Pair<String, File>>()
        json.put("prendas", JSONArray().apply {
            lista.forEach { p ->
                val frente = "fotos/${p.clave}_frente.png"
                val espalda = "fotos/${p.clave}_espalda.png"
                fotos += frente to File(p.fotoFrente)
                fotos += espalda to File(p.fotoEspalda)
                put(
                    JSONObject()
                        .put("clave", p.clave).put("tipo", p.tipo).put("color", p.color)
                        .put("climas", p.climas).put("etiquetas", p.etiquetas)
                        .put("fechaRegistro", p.fechaRegistro).put("capa", p.capa).put("estado", p.estado)
                        .put("ajuste", p.ajuste).put("comodidad", p.comodidad)
                        .put("calificacion", p.calificacion).put("necesitaReparacion", p.necesitaReparacion)
                        .put("reparacionNota", p.reparacionNota).put("vecesUsada", p.vecesUsada)
                        .put("ultimoUso", p.ultimoUso).put("posX", p.posX.toDouble())
                        .put("posY", p.posY.toDouble()).put("escala", p.escala.toDouble())
                        .put("posponerAlarmaHasta", p.posponerAlarmaHasta)
                        .put("fotoFrente", frente).put("fotoEspalda", espalda),
                )
            }
        })
        val claveDe = lista.associate { it.id to it.clave }
        json.put("observaciones", JSONArray().apply {
            bitacora.todasLasObservaciones().forEach { o ->
                val clave = claveDe[o.prendaId] ?: return@forEach
                put(JSONObject().put("clave", clave).put("fecha", o.fecha).put("texto", o.texto))
            }
        })
        val outfits = bitacora.listaOutfits()
        json.put("outfits", JSONArray().apply {
            outfits.forEach { o ->
                put(
                    JSONObject().put("id", o.id).put("nombre", o.nombre).put("estilo", o.estilo)
                        .put("estrellas", o.estrellas).put("favorito", o.favorito).put("fecha", o.fecha)
                        .put("prendas", JSONArray(o.idsPrendas.mapNotNull { claveDe[it] })),
                )
            }
        })
        json.put("usos", JSONArray().apply {
            bitacora.todosLosUsos().forEach { u ->
                val clave = claveDe[u.prendaId] ?: return@forEach
                put(JSONObject().put("clave", clave).put("fecha", u.fecha).put("outfit", u.outfitId))
            }
        })
        json.put("compras", JSONArray().apply {
            listas.listaCompras().forEach { c ->
                put(JSONObject().put("texto", c.texto).put("nota", c.nota).put("origen", c.origen).put("comprada", c.comprada).put("fecha", c.fecha))
            }
        })
        json.put("agenda", JSONArray().apply {
            listas.listaAgenda().forEach { a ->
                put(
                    JSONObject().put("dia", a.dia).put("nombre", a.nombre).put("usado", a.usado).put("outfit", a.outfitId)
                        .put("prendas", JSONArray(a.idsPrendas.mapNotNull { claveDe[it] })),
                )
            }
        })
        json.put("inspiraciones", JSONArray().apply {
            bitacora.listaInspiraciones().forEach { ins ->
                val archivo = File(ins.foto)
                val nombre = "inspiraciones/${ins.id}_${archivo.name}"
                fotos += nombre to archivo
                put(JSONObject().put("nombre", ins.nombre).put("piezas", ins.piezas).put("fecha", ins.fecha).put("foto", nombre))
            }
        })
        val salida = context.contentResolver.openOutputStream(destino) ?: error("No se pudo crear el archivo")
        ZipOutputStream(salida.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(ARCHIVO_DATOS))
            zip.write(json.toString(2).toByteArray())
            zip.closeEntry()
            fotos.forEach { (nombre, archivo) ->
                if (archivo.exists()) {
                    zip.putNextEntry(ZipEntry(nombre))
                    archivo.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
        }
        lista.size
    }

    /** Agrega lo del respaldo a lo que ya hay. Las prendas con una clave que ya existe se saltan. */
    suspend fun importar(origen: Uri): Resultado = withContext(Dispatchers.IO) {
        val temporal = File(context.cacheDir, "importar").apply { deleteRecursively(); mkdirs() }
        try {
            var datos: String? = null
            context.contentResolver.openInputStream(origen).use { entrada ->
                ZipInputStream((entrada ?: error("No se pudo abrir el archivo")).buffered()).use { zip ->
                    while (true) {
                        val e = zip.nextEntry ?: break
                        if (e.isDirectory) continue
                        if (e.name == ARCHIVO_DATOS) {
                            datos = zip.readBytes().decodeToString()
                        } else if (e.name.startsWith("fotos/") && !e.name.contains("..")) {
                            File(temporal, e.name.substringAfterLast("/")).outputStream().use { zip.copyTo(it) }
                        } else if (e.name.startsWith("inspiraciones/") && !e.name.contains("..")) {
                            File(temporal, "insp_" + e.name.substringAfterLast("/")).outputStream().use { zip.copyTo(it) }
                        }
                    }
                }
            }
            val json = JSONObject(datos ?: error("Este archivo no es un respaldo de Vestuario"))

            var tiposNuevos = 0
            val tiposActuales = (Opciones.tipos.map { it.nombre.lowercase() } +
                catalogo.listaTipos().map { it.nombre.lowercase() }).toMutableSet()
            val prefijosActuales = (Opciones.tipos.map { it.prefijo } + catalogo.listaTipos().map { it.prefijo }).toMutableSet()
            json.optJSONArray("tiposPropios")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val t = arr.getJSONObject(i)
                    val nombre = t.getString("nombre")
                    val prefijo = t.getString("prefijo")
                    if (nombre.lowercase() in tiposActuales || prefijo in prefijosActuales) continue
                    catalogo.agregarTipo(TipoPropio(nombre = nombre, prefijo = prefijo, capa = t.getString("capa")))
                    tiposActuales += nombre.lowercase(); prefijosActuales += prefijo
                    tiposNuevos++
                }
            }

            var coloresNuevos = 0
            val coloresActuales = (Opciones.colores.map { it.nombre.lowercase() } +
                catalogo.listaColores().map { it.nombre.lowercase() }).toMutableSet()
            json.optJSONArray("coloresPropios")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val c = arr.getJSONObject(i)
                    val nombre = c.getString("nombre")
                    if (nombre.lowercase() in coloresActuales) continue
                    catalogo.agregarColor(ColorPropio(nombre = nombre, argb = c.getLong("argb")))
                    coloresActuales += nombre.lowercase()
                    coloresNuevos++
                }
            }

            val carpeta = File(context.filesDir, "prendas").apply { mkdirs() }
            fun copiarFoto(ruta: String): String {
                val origenFoto = File(temporal, ruta.substringAfterLast("/"))
                val destino = File(carpeta, "${UUID.randomUUID()}.png")
                if (origenFoto.exists()) origenFoto.copyTo(destino)
                return destino.absolutePath
            }

            var nuevas = 0
            var repetidas = 0
            // Solo las prendas que entran nuevas reciben bitácora y usos del respaldo
            val idDeClave = mutableMapOf<String, Long>()
            json.optJSONArray("prendas")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val p = arr.getJSONObject(i)
                    val clave = p.getString("clave")
                    if (prendas.existeClave(clave) > 0) { repetidas++; continue }
                    prendas.insertar(
                        Prenda(
                            clave = clave,
                            tipo = p.getString("tipo"),
                            color = p.getString("color"),
                            climas = p.optString("climas"),
                            etiquetas = p.optString("etiquetas"),
                            fotoFrente = copiarFoto(p.getString("fotoFrente")),
                            fotoEspalda = copiarFoto(p.getString("fotoEspalda")),
                            fechaRegistro = p.optLong("fechaRegistro", System.currentTimeMillis()),
                            capa = p.optString("capa"),
                            estado = p.optString("estado", Prenda.ESTADO_EN_USO),
                            ajuste = p.optInt("ajuste", 0),
                            comodidad = p.optInt("comodidad", 0),
                            calificacion = p.optInt("calificacion", 0),
                            necesitaReparacion = p.optBoolean("necesitaReparacion", false),
                            reparacionNota = p.optString("reparacionNota"),
                            vecesUsada = p.optInt("vecesUsada", 0),
                            ultimoUso = p.optLong("ultimoUso", 0),
                            posX = p.optDouble("posX", 0.0).toFloat(),
                            posY = p.optDouble("posY", 0.0).toFloat(),
                            escala = p.optDouble("escala", 1.0).toFloat(),
                            posponerAlarmaHasta = p.optLong("posponerAlarmaHasta", 0),
                        ),
                    ).also { idNuevo -> idDeClave[clave] = idNuevo }
                    nuevas++
                }
            }
            json.optJSONArray("observaciones")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val id = idDeClave[o.getString("clave")] ?: continue
                    bitacora.agregarObservacion(Observacion(prendaId = id, fecha = o.getLong("fecha"), texto = o.getString("texto")))
                }
            }
            // Para los outfits se buscan todas las prendas por clave, nuevas o ya existentes
            val todas = prendas.lista().associate { it.clave to it.id }
            val idOutfitNuevo = mutableMapOf<Long, Long>()
            var outfitsNuevos = 0
            val existentes = bitacora.listaOutfits().map { it.nombre to it.prendas }.toSet()
            json.optJSONArray("outfits")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val claves = o.getJSONArray("prendas")
                    val ids = (0 until claves.length()).mapNotNull { todas[claves.getString(it)] }
                    if (ids.isEmpty()) continue
                    val outfit = Outfit(
                        nombre = o.getString("nombre"), estilo = o.optString("estilo"),
                        estrellas = o.optInt("estrellas"), favorito = o.optBoolean("favorito"),
                        fecha = o.optLong("fecha", System.currentTimeMillis()), prendas = ids.joinToString(","),
                    )
                    if ((outfit.nombre to outfit.prendas) in existentes) continue
                    idOutfitNuevo[o.optLong("id")] = bitacora.agregarOutfit(outfit)
                    outfitsNuevos++
                }
            }
            json.optJSONArray("usos")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val u = arr.getJSONObject(i)
                    val id = idDeClave[u.getString("clave")] ?: continue
                    bitacora.agregarUso(Uso(prendaId = id, fecha = u.getLong("fecha"), outfitId = idOutfitNuevo[u.optLong("outfit")] ?: 0))
                }
            }
            val comprasActuales = listas.listaCompras().map { it.texto.lowercase() }.toSet()
            json.optJSONArray("compras")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val c = arr.getJSONObject(i)
                    if (c.getString("texto").lowercase() in comprasActuales) continue
                    listas.agregarCompra(
                        Compra(
                            texto = c.getString("texto"), nota = c.optString("nota"),
                            origen = c.optString("origen", Compra.ORIGEN_MANO), comprada = c.optBoolean("comprada"),
                            fecha = c.optLong("fecha", System.currentTimeMillis()),
                        ),
                    )
                }
            }
            val agendaActual = listas.listaAgenda().map { it.dia to it.nombre }.toSet()
            json.optJSONArray("agenda")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val a = arr.getJSONObject(i)
                    val claves = a.getJSONArray("prendas")
                    val ids = (0 until claves.length()).mapNotNull { todas[claves.getString(it)] }
                    if (ids.isEmpty() || (a.getLong("dia") to a.getString("nombre")) in agendaActual) continue
                    listas.agendar(
                        Agendado(
                            dia = a.getLong("dia"), nombre = a.getString("nombre"), prendas = ids.joinToString(","),
                            outfitId = idOutfitNuevo[a.optLong("outfit")] ?: 0, usado = a.optBoolean("usado"),
                        ),
                    )
                }
            }
            val inspiracionesActuales = bitacora.listaInspiraciones().map { it.nombre to it.fecha }.toSet()
            json.optJSONArray("inspiraciones")?.let { arr ->
                val carpeta = File(context.filesDir, "inspiraciones").apply { mkdirs() }
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    if ((o.getString("nombre") to o.optLong("fecha")) in inspiracionesActuales) continue
                    val origenFoto = File(temporal, "insp_" + o.getString("foto").substringAfterLast("/"))
                    if (!origenFoto.exists()) continue
                    val destinoFoto = File(carpeta, "${System.currentTimeMillis()}_$i.jpg")
                    origenFoto.copyTo(destinoFoto, overwrite = true)
                    bitacora.agregarInspiracion(
                        Inspiracion(nombre = o.getString("nombre"), foto = destinoFoto.absolutePath, piezas = o.optString("piezas"), fecha = o.optLong("fecha", System.currentTimeMillis())),
                    )
                }
            }
            Resultado(nuevas, repetidas, tiposNuevos, coloresNuevos, outfitsNuevos)
        } finally {
            temporal.deleteRecursively()
        }
    }

    /** Texto con todo el clóset, pensado para pegarlo en una IA (Claude, ChatGPT, Gemini…). */
    suspend fun resumenParaIA(): String = withContext(Dispatchers.IO) {
        val lista = prendas.lista()
        val fecha = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("es", "MX")).format(Date())
        buildString {
            appendLine("# Mi clóset (Vestuario)")
            appendLine()
            appendLine("Resumen generado el $fecha. Tengo ${lista.size} prendas.")
            appendLine("Úsalo para ayudarme a combinar outfits solo con estas prendas; cita cada prenda por su clave.")
            appendLine("Ajuste y comodidad van de 1 a 5 estrellas (0 = sin calificar).")
            appendLine()
            appendLine("## Cuántas tengo por tipo")
            lista.groupBy { it.tipo }.toSortedMap().forEach { (tipo, ps) -> appendLine("- $tipo: ${ps.size}") }
            appendLine()
            appendLine("## Prendas")
            appendLine()
            appendLine("| Clave | Tipo | Color | Clima | Etiquetas (estilo) | Calificación | Ajuste | Comodidad | Veces usada | Estado |")
            appendLine("|---|---|---|---|---|---|---|---|---|---|")
            lista.forEach { p ->
                val estado = if (p.necesitaReparacion) "${p.estado} (${p.reparacionNota})" else p.estado
                appendLine(
                    "| ${p.clave} | ${p.tipo} | ${p.color} | ${p.listaClimas.joinToString(", ")} | " +
                        "${p.listaEtiquetas.joinToString(", ")} | ${p.calificacion} | ${p.ajuste} | ${p.comodidad} | " +
                        "${p.vecesUsada} | $estado |",
                )
            }
            val claveDe = lista.associate { it.id to it.clave }
            val outfits = bitacora.listaOutfits()
            if (outfits.isNotEmpty()) {
                appendLine()
                appendLine("## Mis outfits guardados")
                outfits.sortedByDescending { it.estrellas }.forEach { o ->
                    val fav = if (o.favorito) " ♥" else ""
                    appendLine("- ${o.nombre} (${o.estilo}, ${o.estrellas} estrellas$fav): ${o.idsPrendas.mapNotNull { claveDe[it] }.joinToString(" + ")}")
                }
            }
        }
    }

    companion object {
        const val FORMATO = 4
        private const val ARCHIVO_DATOS = "vestuario.json"
    }
}
