package com.natsax.vestuario.data

import java.text.Normalizer

/** Reglas para que una misma etiqueta no se escriba de varias formas (clásico, clasic, clásica). */
object Etiquetas {

    /** Minúsculas, sin acentos y solo letras y números. */
    fun normalizar(s: String): String =
        Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^a-z0-9ñ ]"), "")
            .replace(Regex("\\s+"), " ")

    /** Raíz: sin la terminación de género o plural (clasico, clasica, clasicos → clasic). */
    private fun raiz(s: String): String {
        var r = normalizar(s)
        if (r.length > 4) r = r.replace(Regex("(es|s)$"), "")
        if (r.length > 4) r = r.replace(Regex("[aeo]$"), "")
        return r
    }

    private fun distancia(a: String, b: String): Int {
        val fila = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var previo = fila[0]
            fila[0] = i
            for (j in 1..b.length) {
                val tmp = fila[j]
                fila[j] = minOf(fila[j] + 1, fila[j - 1] + 1, previo + if (a[i - 1] == b[j - 1]) 0 else 1)
                previo = tmp
            }
        }
        return fila[b.length]
    }

    /** true si parecen la misma etiqueta escrita distinto. */
    fun parecidas(a: String, b: String): Boolean {
        val na = normalizar(a)
        val nb = normalizar(b)
        if (na.isEmpty() || nb.isEmpty()) return false
        if (na == nb) return true
        val ra = raiz(a)
        val rb = raiz(b)
        if (ra == rb && ra.length >= 3) return true
        val corta = minOf(ra.length, rb.length)
        return corta >= 5 && distancia(ra, rb) <= 1
    }

    /**
     * Etiquetas distintas en el orden en que se guardaron por primera vez.
     * [porPrenda] viene ordenado de la prenda más antigua a la más nueva.
     */
    fun enOrden(porPrenda: List<String>): List<String> {
        val vistas = LinkedHashMap<String, String>()
        porPrenda.flatMap { it.split(",") }.map { it.trim() }.filter { it.isNotEmpty() }.forEach { e ->
            vistas.putIfAbsent(e.lowercase(), e)
        }
        return vistas.values.toList()
    }

    /** Grupos de etiquetas parecidas; la primera de cada grupo es la que se guardó primero. */
    fun grupos(enOrden: List<String>): List<List<String>> {
        val grupos = mutableListOf<MutableList<String>>()
        enOrden.forEach { e ->
            val g = grupos.firstOrNull { grupo -> grupo.any { parecidas(it, e) } }
            if (g != null) g += e else grupos += mutableListOf(e)
        }
        return grupos
    }

    /** Busca prendas por categoría, tipo, color, clima, etiqueta o estado. Cada palabra escrita debe aparecer. */
    fun buscar(prendas: List<Prenda>, consulta: String): List<Prenda> {
        val palabras = normalizar(consulta).split(" ").filter { it.isNotEmpty() }
        if (palabras.isEmpty()) return prendas
        return prendas.filter { p ->
            val campos = listOf(Opciones.categoriaDe(p.capa), p.tipo, p.color, p.estado) + p.listaClimas + p.listaEtiquetas
            val textos = campos.map { normalizar(it) }
            val cualquierClima = Opciones.CUALQUIERA in p.listaClimas
            palabras.all { w ->
                textos.any { it.contains(w) } ||
                    p.listaEtiquetas.any { parecidas(it, w) } ||
                    (cualquierClima && Opciones.climas.any { normalizar(it).startsWith(w) })
            }
        }
    }

    /** Sugerencias mientras se escribe: una por grupo, la más antigua, primero las que empiezan igual. */
    fun sugerir(escrito: String, enOrden: List<String>, yaPuestas: List<String>, max: Int = 8): List<String> {
        val n = normalizar(escrito)
        val canonicas = grupos(enOrden).map { it.first() }
        val puestas = yaPuestas.map { normalizar(it) }.filter { it.isNotEmpty() }
        val libres = canonicas.filter { c -> puestas.none { it == normalizar(c) } }
        if (n.isEmpty()) return libres.take(max)
        val empiezan = libres.filter { normalizar(it).startsWith(n) }
        val parecidas = libres.filter { it !in empiezan && (parecidas(it, escrito) || normalizar(it).contains(n)) }
        return (empiezan + parecidas).take(max)
    }
}
