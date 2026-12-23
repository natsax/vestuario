package com.natsax.vestuario.data

/** Todo texto empieza con mayúscula (solo la primera letra; lo demás queda como se escribió). */
fun String.conMayuscula(): String {
    val i = indexOfFirst { it.isLetter() }
    if (i < 0 || this[i].isUpperCase()) return this
    return substring(0, i) + this[i].uppercaseChar() + substring(i + 1)
}

/** Etiquetas separadas por coma, cada una con mayúscula y sin repetir. */
fun etiquetasConMayuscula(etiquetas: String): String =
    etiquetas.split(",").map { it.trim().conMayuscula() }.filter { it.isNotEmpty() }
        .distinctBy { it.lowercase() }.joinToString(",")
