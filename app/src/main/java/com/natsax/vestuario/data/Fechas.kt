package com.natsax.vestuario.data

import java.util.Calendar

object Fechas {
    const val DIA_MS = 24L * 60 * 60 * 1000

    /** Medianoche local del día de [ms]. */
    fun inicioDelDia(ms: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = ms
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    fun sumarDias(dia: Long, dias: Int): Long =
        Calendar.getInstance().apply { timeInMillis = dia; add(Calendar.DAY_OF_MONTH, dias) }.timeInMillis

    fun restarMeses(ms: Long, meses: Int): Long =
        Calendar.getInstance().apply { timeInMillis = ms; add(Calendar.MONTH, -meses) }.timeInMillis

    fun sumarMeses(ms: Long, meses: Int): Long =
        Calendar.getInstance().apply { timeInMillis = ms; add(Calendar.MONTH, meses) }.timeInMillis

    /** Próximo lunes (o hoy+1 si mañana ya es lunes). */
    fun proximoLunes(): Long {
        var d = sumarDias(inicioDelDia(), 1)
        while (Calendar.getInstance().apply { timeInMillis = d }.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) d = sumarDias(d, 1)
        return d
    }
}
