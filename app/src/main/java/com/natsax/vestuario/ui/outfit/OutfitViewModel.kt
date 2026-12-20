package com.natsax.vestuario.ui.outfit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Outfit
import com.natsax.vestuario.data.Prenda
import kotlinx.coroutines.launch

/** Corrimiento y tamaño de una prenda mientras se acomoda. */
data class Acomodo(val x: Float, val y: Float, val escala: Float)

/** Lo que está armado ahora en la pantalla Arma tu outfit. Vive mientras la app está abierta. */
class OutfitViewModel(private val closet: Closet) : ViewModel() {

    val puestas = mutableStateListOf<Long>()
    var espalda by mutableStateOf(false)
    var seleccion by mutableStateOf<Long?>(null)
        private set
    /** Fondo elegido a mano; null = automático según la ropa. */
    var fondoElegido by mutableStateOf<Fondo?>(null)
    /** Outfit de la Biblioteca que se está editando, si lo hay. */
    var outfitActual by mutableStateOf<Outfit?>(null)
        private set
    private val acomodos = mutableStateMapOf<Long, Acomodo>()

    /** Las prendas puestas, con el acomodo que se está haciendo aplicado. */
    fun prendasPuestas(todas: List<Prenda>): List<Prenda> {
        val porId = todas.associateBy { it.id }
        return puestas.mapNotNull { id ->
            val p = porId[id] ?: return@mapNotNull null
            acomodos[id]?.let { a -> p.copy(posX = a.x, posY = a.y, escala = a.escala) } ?: p
        }
    }

    fun agregar(prenda: Prenda, todas: List<Prenda>) {
        deSorteo = false
        val porId = todas.associateBy { it.id }
        fun capaDe(id: Long) = porId[id]?.capa
        if (prenda.id in puestas) return
        when (prenda.capa) {
            "Accesorio" -> {
                if (puestas.count { capaDe(it) == "Accesorio" } >= 4) {
                    puestas.remove(puestas.first { capaDe(it) == "Accesorio" })
                }
            }
            // Capas de arriba: se suman (blusa sobre blusa, suéter y chamarra), hasta 4
            "Arriba", "Encima" -> {
                val superiores = puestas.filter { capaDe(it) == "Arriba" || capaDe(it) == "Encima" }
                if (superiores.size >= 4) puestas.remove(superiores.first())
            }
            "Cuerpo completo", "Abajo" -> puestas.removeAll { capaDe(it) == "Abajo" || capaDe(it) == "Cuerpo completo" }
            else -> puestas.removeAll { capaDe(it) == prenda.capa }
        }
        puestas.add(prenda.id)
    }

    fun tocar(id: Long?, todas: List<Prenda>) {
        guardarAcomodos(todas)
        seleccion = if (id == seleccion) null else id
    }

    fun quitar(id: Long, todas: List<Prenda>) {
        deSorteo = false
        guardarAcomodos(todas)
        puestas.remove(id)
        if (seleccion == id) seleccion = null
    }

    fun transformar(id: Long, dx: Float, dy: Float, zoom: Float, todas: List<Prenda>) {
        val p = todas.firstOrNull { it.id == id } ?: return
        val a = acomodos[id] ?: Acomodo(p.posX, p.posY, p.escala)
        acomodos[id] = Acomodo(
            x = (a.x + dx).coerceIn(-0.8f, 0.8f),
            y = (a.y + dy).coerceIn(-0.8f, 0.8f),
            escala = (a.escala * zoom).coerceIn(0.3f, 3f),
        )
    }

    fun centrar(id: Long) {
        acomodos[id] = Acomodo(0f, 0f, 1f)
    }

    /** La app recuerda cómo acomodaste cada prenda para los siguientes outfits. */
    fun guardarAcomodos(todas: List<Prenda>) {
        if (acomodos.isEmpty()) return
        val cambios = acomodos.toMap()
        acomodos.clear()
        val porId = todas.associateBy { it.id }
        viewModelScope.launch {
            cambios.forEach { (id, a) ->
                porId[id]?.let { closet.actualizar(it.copy(posX = a.x, posY = a.y, escala = a.escala)) }
            }
        }
    }

    fun listo(todas: List<Prenda>) {
        guardarAcomodos(todas)
        seleccion = null
    }

    fun empezarDeCero(todas: List<Prenda>) {
        deSorteo = false
        guardarAcomodos(todas)
        puestas.clear()
        seleccion = null
        outfitActual = null
    }

    /** Empieza un outfit nuevo con estas prendas (por ejemplo, desde un básico). */
    fun cargarPrendas(prendas: List<Prenda>, todas: List<Prenda>) {
        empezarDeCero(todas)
        prendas.forEach { agregar(it, todas) }
    }

    fun cargar(outfit: Outfit, todas: List<Prenda>) {
        deSorteo = false
        guardarAcomodos(todas)
        puestas.clear()
        val existentes = todas.map { it.id }.toSet()
        puestas.addAll(outfit.idsPrendas.filter { it in existentes })
        seleccion = null
        outfitActual = outfit
    }

    /** true si lo que está en pantalla salió del dado y no se ha tocado. */
    var deSorteo by mutableStateOf(false)
        private set

    /** Sortea evitando las combinaciones descartadas. */
    fun sortear(todas: List<Prenda>, descartadas: Set<String>) {
        repeat(25) {
            sortear(todas)
            if (com.natsax.vestuario.data.Preferencias.claveCombo(puestas.toList()) !in descartadas) return
        }
    }

    /** Arma un outfit al azar con lo que hay en el clóset. */
    fun sortear(todas: List<Prenda>) {
        guardarAcomodos(todas)
        val disponibles = todas.filter { it.disponible }
        fun una(capa: String) = disponibles.filter { it.capa == capa }.randomOrNull()
        val arriba = una("Arriba")
        val abajo = una("Abajo")
        val vestido = una("Cuerpo completo")
        val elegidas = mutableListOf<Prenda>()
        val usarVestido = vestido != null && (arriba == null || abajo == null || Math.random() < 0.35)
        if (usarVestido) elegidas += vestido!! else listOfNotNull(arriba, abajo).forEach { elegidas += it }
        una("Pies")?.let { elegidas += it }
        if (Math.random() < 0.5) una("Encima")?.let { elegidas += it }
        if (Math.random() < 0.5) una("Accesorio")?.let { elegidas += it }
        puestas.clear()
        puestas.addAll(elegidas.map { it.id })
        seleccion = null
        outfitActual = null
        deSorteo = true
    }

    fun guardar(nombre: String, estilo: String, estrellas: Int, favorito: Boolean, comoNuevo: Boolean, todas: List<Prenda>, alTerminar: () -> Unit) {
        guardarAcomodos(todas)
        val base = outfitActual?.takeIf { !comoNuevo }
        val outfit = Outfit(
            id = base?.id ?: 0,
            nombre = nombre.trim(),
            estilo = estilo.trim(),
            estrellas = estrellas,
            favorito = favorito,
            fecha = base?.fecha ?: System.currentTimeMillis(),
            prendas = puestas.joinToString(","),
        )
        viewModelScope.launch {
            val id = closet.guardarOutfit(outfit)
            outfitActual = outfit.copy(id = id)
            alTerminar()
        }
    }

    fun usarHoy(todas: List<Prenda>, alTerminar: () -> Unit) {
        val prendas = prendasPuestas(todas)
        acomodos.clear()
        viewModelScope.launch {
            closet.registrarUso(prendas, outfitActual?.id ?: 0)
            alTerminar()
        }
    }
}
