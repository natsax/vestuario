package com.natsax.vestuario.data

import kotlin.math.sqrt

/** Qué tan bien una prenda del clóset cubre una pieza de un outfit. */
enum class Nivel { IGUAL, PARECIDA, FALTA }

data class Coincidencia(val pieza: PiezaBasica, val prenda: Prenda?, val nivel: Nivel)

/** Busca en el clóset las prendas que más se parecen a cada pieza de un outfit. */
object Coincidencias {

    /** Tipos que pueden sustituirse entre sí. */
    private val familias: List<Set<String>> = listOf(
        setOf("Blusa", "Camisa", "Playera", "Top", "Body", "Polo"),
        setOf("Suéter", "Sudadera", "Cuello de tortuga", "Cárdigan"),
        setOf("Cuello de tortuga", "Blusa", "Body"),
        setOf("Pantalón", "Jeans", "Leggings", "Jogger o pants"),
        setOf("Falda", "Short"),
        setOf("Vestido", "Enterizo", "Overol"),
        setOf("Abrigo", "Gabardina", "Impermeable"),
        setOf("Chamarra", "Blazer", "Chaleco", "Impermeable"),
        setOf("Botas", "Botines", "Botas de lluvia"),
        setOf("Zapatos", "Flats", "Mocasines", "Derby u oxford", "Tacones"),
        setOf("Tenis", "Zapatos"),
        setOf("Bolsa", "Tote o bolsa de playa", "Clutch o cartera de mano", "Mochila", "Cangurera"),
        setOf("Medias o mallas", "Calcetines"),
        setOf("Gorro o boina", "Sombrero o gorra"),
    )

    private fun puntosTipo(pieza: String, prenda: String): Int = when {
        pieza == prenda -> 2
        familias.any { pieza in it && prenda in it } -> 1
        else -> 0
    }

    private fun puntosColor(pieza: String, prenda: String, colores: List<ColorPrenda>): Int {
        if (pieza == prenda) return 2
        val a = colores.firstOrNull { it.nombre == pieza }?.argb ?: 0L
        val b = colores.firstOrNull { it.nombre == prenda }?.argb ?: 0L
        if (a == 0L || b == 0L) return 0
        fun c(v: Long, s: Int) = ((v shr s) and 0xFF) / 255.0
        val d = sqrt(
            (c(a, 16) - c(b, 16)).let { it * it } +
                (c(a, 8) - c(b, 8)).let { it * it } +
                (c(a, 0) - c(b, 0)).let { it * it },
        )
        return if (d < 0.2) 1 else 0
    }

    fun buscar(basico: OutfitBasico, prendas: List<Prenda>, colores: List<ColorPrenda>): List<Coincidencia> =
        buscar(basico.piezas, prendas, colores)

    fun buscar(piezas: List<PiezaBasica>, prendas: List<Prenda>, colores: List<ColorPrenda>): List<Coincidencia> {
        val disponibles = prendas.filter { it.activa }.toMutableList()
        // En orden: cada prenda del clóset se usa para una sola pieza
        val resultado = arrayOfNulls<Coincidencia>(piezas.size)
        piezas.withIndex().forEach { (i, pieza) ->
            val mejor = disponibles
                .map { pr -> pr to (puntosTipo(pieza.tipo, pr.tipo) to puntosColor(pieza.color, pr.color, colores)) }
                .filter { (_, pts) -> pts.first > 0 && pts.second > 0 }
                .maxWithOrNull(
                    compareBy<Pair<Prenda, Pair<Int, Int>>> { it.second.first + it.second.second }
                        .thenBy { it.second.first }
                        .thenBy { it.first.calificacion },
                )
            resultado[i] = if (mejor == null) {
                Coincidencia(pieza, null, Nivel.FALTA)
            } else {
                disponibles.remove(mejor.first)
                val igual = mejor.second.first == 2 && mejor.second.second == 2
                Coincidencia(pieza, mejor.first, if (igual) Nivel.IGUAL else Nivel.PARECIDA)
            }
        }
        return resultado.filterNotNull()
    }
}
