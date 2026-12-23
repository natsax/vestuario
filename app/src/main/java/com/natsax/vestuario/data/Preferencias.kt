package com.natsax.vestuario.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Ajustes simples guardados en el teléfono. */
class Preferencias(context: Context) {
    private val prefs = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    private val _mesesOlvidada = MutableStateFlow(prefs.getInt(MESES, 12))
    /** Meses sin usar para que una prenda cuente como olvidada (1 año por defecto). */
    val mesesOlvidada: StateFlow<Int> = _mesesOlvidada

    fun cambiarMesesOlvidada(meses: Int) {
        prefs.edit().putInt(MESES, meses).apply()
        _mesesOlvidada.value = meses
    }

    private val _descartadas = MutableStateFlow(prefs.getStringSet(DESCARTADAS, emptySet())!!.toSet())
    /** Combinaciones que la usuaria no quiere que se le vuelvan a sugerir (ids ordenados, separados por coma). */
    val descartadas: StateFlow<Set<String>> = _descartadas

    fun descartar(ids: Collection<Long>) {
        val nuevo = _descartadas.value + claveCombo(ids)
        prefs.edit().putStringSet(DESCARTADAS, nuevo).apply()
        _descartadas.value = nuevo
    }

    private val _basicosOcultos = MutableStateFlow(prefs.getStringSet(OCULTOS, emptySet())!!.toSet())
    /** Básicos que la usuaria ocultó de la Biblioteca. */
    val basicosOcultos: StateFlow<Set<String>> = _basicosOcultos

    fun ocultarBasico(id: String, ocultar: Boolean) {
        val nuevo = if (ocultar) _basicosOcultos.value + id else _basicosOcultos.value - id
        prefs.edit().putStringSet(OCULTOS, nuevo).apply()
        _basicosOcultos.value = nuevo
    }

    /** Grupos de etiquetas que la usuaria dijo que son distintas (no se le vuelven a proponer). */
    var etiquetasDistintas: Set<String>
        get() = prefs.getStringSet(DISTINTAS, emptySet())!!.toSet()
        set(v) = prefs.edit().putStringSet(DISTINTAS, v).apply()

    /** Vuelve a permitir todas las sugerencias descartadas y los básicos ocultos. */
    fun restaurarSugerencias() {
        prefs.edit().remove(DESCARTADAS).remove(OCULTOS).apply()
        _descartadas.value = emptySet()
        _basicosOcultos.value = emptySet()
    }

    var ultimoAvisoOlvidadas: Long
        get() = prefs.getLong(ULTIMO_AVISO, 0)
        set(v) = prefs.edit().putLong(ULTIMO_AVISO, v).apply()

    /** Ya se pusieron mayúsculas a lo guardado antes de la 0.8. */
    var mayusculasListas: Boolean
        get() = prefs.getBoolean("mayusculas_v1", false)
        set(v) = prefs.edit().putBoolean("mayusculas_v1", v).apply()

    var pidioPermisoAvisos: Boolean
        get() = prefs.getBoolean(PERMISO, false)
        set(v) = prefs.edit().putBoolean(PERMISO, v).apply()

    companion object {
        val opcionesMeses = listOf(3, 6, 9, 12, 18, 24)
        private const val MESES = "meses_olvidada"
        private const val ULTIMO_AVISO = "ultimo_aviso_olvidadas"
        private const val PERMISO = "pidio_permiso_avisos"
        private const val DESCARTADAS = "sugerencias_descartadas"
        private const val OCULTOS = "basicos_ocultos"
        private const val DISTINTAS = "etiquetas_distintas"

        fun claveCombo(ids: Collection<Long>): String = ids.toSortedSet().joinToString(",")
    }
}
