package com.natsax.vestuario.ui.agregar

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.data.QuitarFondo
import com.natsax.vestuario.ui.comun.FichaDatos
import kotlinx.coroutines.launch

enum class Lado(val titulo: String) { FRENTE("frente"), ESPALDA("espalda") }

enum class Paso { FRENTE, ESPALDA, FICHA }

sealed interface FotoEstado {
    data object Vacia : FotoEstado
    data object Procesando : FotoEstado
    data class Lista(val imagen: Bitmap, val sinFondo: Boolean) : FotoEstado
    data class Fallo(val original: Bitmap?, val mensaje: String) : FotoEstado
}

class AgregarViewModel(
    private val closet: Closet,
    private val quitarFondo: QuitarFondo,
) : ViewModel() {

    val tipos = closet.tipos
    val colores = closet.colores

    var paso by mutableStateOf(Paso.FRENTE)
        private set
    var frente by mutableStateOf<FotoEstado>(FotoEstado.Vacia)
        private set
    var espalda by mutableStateOf<FotoEstado>(FotoEstado.Vacia)
        private set
    var ficha by mutableStateOf(FichaDatos())
        private set
    var clave by mutableStateOf<String?>(null)
        private set
    var etiquetasUsadas by mutableStateOf<List<String>>(emptyList())
        private set
    var guardando by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch { etiquetasUsadas = closet.etiquetasUsadas() }
    }

    fun estado(lado: Lado) = if (lado == Lado.FRENTE) frente else espalda

    private fun poner(lado: Lado, estado: FotoEstado) {
        if (lado == Lado.FRENTE) frente = estado else espalda = estado
    }

    fun procesar(lado: Lado, uri: Uri) {
        poner(lado, FotoEstado.Procesando)
        viewModelScope.launch {
            val original = try {
                quitarFondo.cargar(uri)
            } catch (e: Exception) {
                poner(lado, FotoEstado.Fallo(null, "No se pudo abrir la foto. Intenta de nuevo."))
                return@launch
            }
            try {
                poner(lado, FotoEstado.Lista(quitarFondo.recortar(original), sinFondo = true))
            } catch (e: Exception) {
                poner(
                    lado,
                    FotoEstado.Fallo(
                        original,
                        "No se pudo quitar el fondo. Si es la primera vez, el teléfono puede estar " +
                            "descargando la herramienta: espera un minuto y repite. También ayuda un " +
                            "fondo liso que contraste con la prenda.",
                    ),
                )
            }
        }
    }

    fun usarOriginal(lado: Lado) {
        val fallo = estado(lado) as? FotoEstado.Fallo ?: return
        fallo.original?.let { poner(lado, FotoEstado.Lista(it, sinFondo = false)) }
    }

    fun repetir(lado: Lado) = poner(lado, FotoEstado.Vacia)

    /** Sin foto de la espalda: se usa la misma del frente. */
    fun saltarEspalda() {
        val f = frente as? FotoEstado.Lista ?: return
        espalda = f
        paso = Paso.FICHA
    }

    fun aprobar(lado: Lado) {
        paso = if (lado == Lado.FRENTE) Paso.ESPALDA else Paso.FICHA
    }

    /** Regresa un paso. Devuelve false si ya está en el primero. */
    fun atras(): Boolean {
        paso = when (paso) {
            Paso.FRENTE -> return false
            Paso.ESPALDA -> Paso.FRENTE
            Paso.FICHA -> Paso.ESPALDA
        }
        return true
    }

    fun cambiarFicha(nueva: FichaDatos) {
        val cambioTipo = nueva.tipo != ficha.tipo
        ficha = nueva
        if (cambioTipo && nueva.tipo != null) {
            viewModelScope.launch { clave = closet.siguienteClave(nueva.tipo) }
        }
    }

    fun guardar(alTerminar: () -> Unit) {
        val imgFrente = (frente as? FotoEstado.Lista)?.imagen ?: return
        val imgEspalda = (espalda as? FotoEstado.Lista)?.imagen ?: return
        val tipo = ficha.tipo ?: return
        val color = ficha.color ?: return
        if (guardando) return
        guardando = true
        viewModelScope.launch {
            val claveFinal = closet.siguienteClave(tipo)
            closet.guardarNueva(
                Prenda(
                    clave = claveFinal,
                    tipo = tipo.nombre,
                    color = color,
                    climas = ficha.climas.joinToString(","),
                    etiquetas = ficha.etiquetas.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(","),
                    fotoFrente = quitarFondo.guardar(imgFrente),
                    fotoEspalda = quitarFondo.guardar(imgEspalda),
                    fechaRegistro = System.currentTimeMillis(),
                    capa = tipo.capa,
                    ajuste = ficha.ajuste,
                    comodidad = ficha.comodidad,
                ),
            )
            alTerminar()
        }
    }
}
