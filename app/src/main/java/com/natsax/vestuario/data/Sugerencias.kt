package com.natsax.vestuario.data

import kotlin.random.Random

/** Propone outfits completos alrededor de una prenda. */
object Sugerencias {

    private val neutros = setOf(
        "Blanco", "Marfil", "Crema", "Beige", "Arena", "Caqui", "Camel", "Café", "Chocolate",
        "Gris claro", "Gris", "Gris oscuro", "Negro", "Azul marino", "Mezclilla",
    )

    private fun puntos(combo: List<Prenda>, base: Prenda): Double {
        // Colores: los neutros van con todo; más de dos colores fuertes se ven revueltos
        val fuertes = combo.map { it.color }.filter { it !in neutros }.distinct()
        var p = -2.0 * (fuertes.size - 2).coerceAtLeast(0) - 0.6 * (fuertes.size - 1).coerceAtLeast(0)
        if (fuertes.count { it == "Estampado" || it == "Multicolor" } > 0 && fuertes.size > 1) p -= 1.5
        // Clima: que todas sirvan para el mismo clima que la prenda base
        val todoClima = { p: Prenda -> p.listaClimas.isEmpty() || Opciones.CUALQUIERA in p.listaClimas }
        val climasBase = base.listaClimas.toSet()
        combo.filter { it.id != base.id }.forEach { o ->
            val c = o.listaClimas.toSet()
            p += when {
                todoClima(base) || todoClima(o) -> 0.7
                (c intersect climasBase).isNotEmpty() -> 1.0
                else -> -1.0
            }
        }
        // Las mejor calificadas y las más cómodas, primero
        p += combo.map { it.calificacion + it.comodidad * 0.5 }.average() * 0.25
        return p
    }

    /** Agrega una prenda a una combinación con las mismas reglas que Arma tu outfit. */
    fun agregarA(combo: List<Prenda>, p: Prenda): List<Prenda> {
        if (combo.any { it.id == p.id }) return combo
        val sinChoque = when (p.capa) {
            "Arriba", "Encima" -> combo
            "Accesorio" -> combo
            "Cuerpo completo", "Abajo" -> combo.filterNot { it.capa == "Abajo" || it.capa == "Cuerpo completo" }
            else -> combo.filterNot { it.capa == p.capa }
        }
        return sinChoque + p
    }

    fun sugerir(
        base: Prenda,
        todas: List<Prenda>,
        descartadas: Set<String> = emptySet(),
        cuantas: Int = 4,
        azar: Random = Random.Default,
    ): List<List<Prenda>> {
        val pool = todas.filter { it.disponible && it.id != base.id }
        // Los accesorios (bolsas, sombreros…) no se sugieren: los agrega la usuaria
        fun una(capa: String) = pool.filter { it.capa == capa }.randomOrNull(azar)
        val frio = "Frío" in base.listaClimas || "Lluvia" in base.listaClimas
        val candidatos = (1..80).map {
            val combo = mutableListOf(base)
            when (base.capa) {
                "Cuerpo completo" -> Unit
                "Arriba" -> una("Abajo")?.let { combo += it }
                "Abajo" -> una("Arriba")?.let { combo += it }
                else -> {
                    val vestido = una("Cuerpo completo")
                    val arriba = una("Arriba")
                    val abajo = una("Abajo")
                    if (vestido != null && (arriba == null || abajo == null || azar.nextDouble() < 0.3)) combo += vestido
                    else listOfNotNull(arriba, abajo).forEach { combo += it }
                }
            }
            if (base.capa != "Pies") una("Pies")?.let { combo += it }
            if (base.capa != "Encima" && azar.nextDouble() < if (frio) 0.8 else 0.35) una("Encima")?.let { combo += it }
            combo to puntos(combo, base) + azar.nextDouble() * 0.8
        }
        val elegidos = mutableListOf<List<Prenda>>()
        candidatos.sortedByDescending { it.second }.forEach { (combo, _) ->
            val ids = combo.map { it.id }.toSet()
            val repetido = elegidos.any { e ->
                val otros = e.map { it.id }.toSet()
                // Que cada sugerencia cambie al menos dos prendas
                (ids - otros).size < 2.coerceAtMost(ids.size - 1)
            }
            val descartada = Preferencias.claveCombo(ids) in descartadas
            if (!repetido && !descartada && elegidos.size < cuantas && combo.size > 1) elegidos += combo
        }
        return elegidos
    }
}
