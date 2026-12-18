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
) {
    data class Resultado(val prendasNuevas: Int, val prendasRepetidas: Int, val tipos: Int, val colores: Int)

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
                        .put("fotoFrente", frente).put("fotoEspalda", espalda),
                )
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
                        ),
                    )
                    nuevas++
                }
            }
            Resultado(nuevas, repetidas, tiposNuevos, coloresNuevos)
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
            appendLine("| Clave | Tipo | Color | Clima | Palabras clave | Ajuste | Comodidad | Capa | Estado |")
            appendLine("|---|---|---|---|---|---|---|---|---|")
            lista.forEach { p ->
                appendLine(
                    "| ${p.clave} | ${p.tipo} | ${p.color} | ${p.listaClimas.joinToString(", ")} | " +
                        "${p.listaEtiquetas.joinToString(", ")} | ${p.ajuste} | ${p.comodidad} | ${p.capa} | ${p.estado} |",
                )
            }
        }
    }

    companion object {
        const val FORMATO = 1
        private const val ARCHIVO_DATOS = "vestuario.json"
    }
}
