package com.natsax.vestuario.data

import kotlin.random.Random

/**
 * Ahorro de prendas: arma varios outfits distintos con la menor cantidad de prendas
 * (una "cápsula"). Reglas: colores que combinan, el mismo clima y palabras clave,
 * no repite outfits, evita la misma parte de arriba dos días seguidos y no usa
 * prendas en reparación ni en Limpieza.
 */
object Ahorro {
    data class Propuesta(val outfits: List<List<Prenda>>, val prendas: List<Prenda>, val aviso: String?)

    private val neutros = setOf(
        "Blanco", "Marfil", "Crema", "Beige", "Arena", "Caqui", "Camel", "Café", "Chocolate",
        "Gris claro", "Gris", "Gris oscuro", "Negro", "Azul marino", "Mezclilla",
    )

    private fun combinan(a: Prenda, b: Prenda) =
        a.color in neutros || b.color in neutros || a.color == b.color

    fun proponer(
        todas: List<Prenda>,
        cuantos: Int,
        clima: String?,
        palabra: String?,
        semilla: Int,
    ): Propuesta {
        val r = Random(semilla)
        val base = todas.filter { it.activa && !it.necesitaReparacion }
            .filter { clima == null || it.listaClimas.isEmpty() || clima in it.listaClimas }
        // La palabra clave aplica a la ropa; zapatos y abrigos pueden no tenerla
        fun conPalabra(l: List<Prenda>) =
            if (palabra == null) l else l.filter { p -> p.listaEtiquetas.any { it.equals(palabra, ignoreCase = true) } }.ifEmpty { l }

        val arriba = conPalabra(base.filter { it.capa == "Arriba" }).shuffled(r)
        val abajo = conPalabra(base.filter { it.capa == "Abajo" }).shuffled(r)
        val vestidos = conPalabra(base.filter { it.capa == "Cuerpo completo" }).shuffled(r)
        val pies = base.filter { it.capa == "Pies" }.shuffled(r)
        val encima = base.filter { it.capa == "Encima" }.shuffled(r)

        // Busca la combinación más chica de partes de arriba (k), de abajo (m) y vestidos (d)
        var mejor: Triple<Int, Int, Int>? = null
        for (k in 0..minOf(arriba.size, 6)) for (m in 0..minOf(abajo.size, 6)) for (d in 0..minOf(vestidos.size, 4)) {
            if (k * m + d < cuantos) continue
            val total = k + m + d
            val actual = mejor
            if (actual == null || total < actual.first + actual.second + actual.third ||
                (total == actual.first + actual.second + actual.third && d < actual.third)
            ) mejor = Triple(k, m, d)
        }
        val (k, m, d) = mejor ?: Triple(arriba.size, abajo.size, vestidos.size)

        // Elige partes de abajo y luego partes de arriba que combinen con ellas
        val abajoElegidas = abajo.sortedByDescending { it.color in neutros }.take(m)
        val arribaElegidas = arriba.sortedByDescending { a -> abajoElegidas.count { combinan(a, it) } }.take(k)
        val vestidosElegidos = vestidos.take(d)

        val pares = mutableListOf<List<Prenda>>()
        for (a in arribaElegidas) for (b in abajoElegidas) if (combinan(a, b)) pares += listOf(a, b)
        for (a in arribaElegidas) for (b in abajoElegidas) if (!combinan(a, b)) pares += listOf(a, b)
        val opciones = (pares.take(maxOf(cuantos - vestidosElegidos.size, 0)) + vestidosElegidos.map { listOf(it) }).toMutableList()

        // Ordena para no repetir la parte de arriba dos días seguidos
        val orden = mutableListOf<List<Prenda>>()
        while (opciones.isNotEmpty() && orden.size < cuantos) {
            val anterior = orden.lastOrNull()?.first()
            val siguiente = opciones.firstOrNull { it.first() != anterior } ?: opciones.first()
            opciones.remove(siguiente)
            orden += siguiente
        }

        val zapatos = pies.take(if (cuantos <= 4) 1 else 2)
        val abrigo = if (clima == "Frío" || clima == "Lluvia") encima.take(1) else emptyList()
        val outfits = orden.mapIndexed { i, ropa ->
            ropa + listOfNotNull(zapatos.getOrNull(i % maxOf(zapatos.size, 1))) + abrigo
        }
        val prendas = outfits.flatten().distinctBy { it.id }
        val aviso = when {
            outfits.isEmpty() -> "No hay suficientes prendas con esos filtros. Prueba sin clima o sin palabra clave."
            outfits.size < cuantos -> "Solo alcanzó para ${outfits.size} outfits distintos con esos filtros."
            else -> null
        }
        return Propuesta(outfits, prendas, aviso)
    }
}
