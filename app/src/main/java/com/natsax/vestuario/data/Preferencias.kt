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

    var ultimoAvisoOlvidadas: Long
        get() = prefs.getLong(ULTIMO_AVISO, 0)
        set(v) = prefs.edit().putLong(ULTIMO_AVISO, v).apply()

    var pidioPermisoAvisos: Boolean
        get() = prefs.getBoolean(PERMISO, false)
        set(v) = prefs.edit().putBoolean(PERMISO, v).apply()

    companion object {
        val opcionesMeses = listOf(3, 6, 9, 12, 18, 24)
        private const val MESES = "meses_olvidada"
        private const val ULTIMO_AVISO = "ultimo_aviso_olvidadas"
        private const val PERMISO = "pidio_permiso_avisos"
    }
}
