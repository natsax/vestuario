package com.natsax.vestuario.ui.biblioteca

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.natsax.vestuario.data.ColorPrenda
import com.natsax.vestuario.data.Forma
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.OutfitBasico
import com.natsax.vestuario.data.Patron
import com.natsax.vestuario.data.PiezaBasica
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.outfit.pintarFondo
import com.natsax.vestuario.ui.outfit.fondoPorColores

/** Dibujo plano (flat lay) de un outfit básico, con figuras propias de cada prenda. */
@Composable
fun IlustracionBasico(basico: OutfitBasico, modifier: Modifier = Modifier) {
    val colores = LocalColores.current
    val imagen = ImageBitmap.imageResource(fondoPorColores(basico.piezas.map { it.color }, colores).imagen)
    Canvas(modifier) { dibujarBasico(basico, colores, imagen) }
}

/** Fondo y prendas de un básico; sirve también para pruebas sin pantalla. */
fun DrawScope.dibujarBasico(basico: OutfitBasico, colores: List<ColorPrenda>, fondo: ImageBitmap? = null) {
    clipRect {
        pintarFondo(fondoPorColores(basico.piezas.map { it.color }, colores), fondo)
        acomodarBasico(basico.piezas).forEach { (pieza, caja) -> dibujarPieza(pieza, caja, colores) }
    }
}

// Acomodo

private enum class Rol { ENCIMA, ARRIBA, CUERPO, ABAJO, PIES, BOLSA, MEDIAS, ALTO, CHICO }

private fun rolDe(p: PiezaBasica): Rol {
    val tipo = Opciones.tipos.firstOrNull { it.nombre == p.tipo }
    return when {
        p.forma == Forma.MEDIAS -> Rol.MEDIAS
        p.forma == Forma.BUFANDA || p.forma == Forma.PARAGUAS -> Rol.ALTO
        tipo?.subgrupo == "Bolsas" || p.forma in setOf(Forma.BOLSA, Forma.TOTE, Forma.MOCHILA) -> Rol.BOLSA
        tipo?.capa == "Encima" -> Rol.ENCIMA
        tipo?.capa == "Arriba" -> Rol.ARRIBA
        tipo?.capa == "Cuerpo completo" -> Rol.CUERPO
        tipo?.capa == "Abajo" -> Rol.ABAJO
        tipo?.capa == "Pies" -> Rol.PIES
        else -> Rol.CHICO
    }
}

/** Proporción ancho / alto de cada figura. */
private fun proporcion(f: Forma): Float = when (f) {
    Forma.PLAYERA, Forma.SUETER, Forma.CUELLO_TORTUGA, Forma.POLO -> 1.0f
    Forma.TOP -> 0.78f
    Forma.CAMISA, Forma.BLUSA_MONO, Forma.CARDIGAN -> 0.92f
    Forma.CHALECO -> 0.85f
    Forma.BLAZER -> 0.85f
    Forma.ABRIGO, Forma.GABARDINA, Forma.IMPERMEABLE -> 0.62f
    Forma.CHAMARRA, Forma.CHAMARRA_CUERO -> 1.05f
    Forma.PANTALON_ANCHO -> 0.56f
    Forma.JEANS, Forma.JOGGER -> 0.5f
    Forma.LEGGINGS -> 0.42f
    Forma.FALDA_PLISADA -> 1.15f
    Forma.FALDA_LARGA -> 0.62f
    Forma.FALDA_CORTA -> 1.2f
    Forma.SHORT -> 1.3f
    Forma.VESTIDO -> 0.5f
    Forma.VESTIDO_PUNTO -> 0.58f
    Forma.BOTAS_ALTAS -> 0.85f
    Forma.BOTINES, Forma.BOTAS_LLUVIA -> 1.2f
    Forma.MOCASINES, Forma.TENIS, Forma.FLATS, Forma.TACONES -> 2.0f
    Forma.BOLSA -> 1.2f
    Forma.TOTE -> 0.95f
    Forma.MOCHILA -> 0.8f
    Forma.BUFANDA -> 0.42f
    Forma.BOINA -> 1.7f
    Forma.GORRO -> 1.15f
    Forma.LENTES -> 2.6f
    Forma.CINTURON -> 4.5f
    Forma.PARAGUAS -> 0.9f
    Forma.MEDIAS -> 0.42f
}

private enum class Alinear { ARRIBA, CENTRO, ABAJO }

/** Cajas en fracciones del lienzo (izquierda, arriba, derecha, abajo). */
private fun r(l: Float, t: Float, rr: Float, b: Float) = Rect(l, t, rr, b)

private fun acomodarBasico(piezas: List<PiezaBasica>): List<Pair<PiezaBasica, Pair<Rect, Alinear>>> {
    val porRol = piezas.groupBy { rolDe(it) }
    val salida = mutableListOf<Pair<PiezaBasica, Pair<Rect, Alinear>>>()
    val superiores = (porRol[Rol.ENCIMA].orEmpty() + porRol[Rol.ARRIBA].orEmpty())
    val vestido = porRol[Rol.CUERPO]?.firstOrNull()
    val hayCapa = superiores.isNotEmpty() && (vestido != null || superiores.size > 1)

    if (vestido != null) {
        superiores.take(1).forEach { salida += it to (r(0.03f, 0.03f, 0.50f, 0.66f) to Alinear.ARRIBA) }
        val caja = if (hayCapa) r(0.40f, 0.04f, 0.80f, 0.80f) else r(0.28f, 0.04f, 0.72f, 0.82f)
        salida += vestido to (caja to Alinear.ARRIBA)
    } else {
        val cajas = when (superiores.size) {
            0 -> emptyList()
            1 -> listOf(r(0.24f, 0.03f, 0.76f, 0.42f))
            2 -> listOf(r(0.03f, 0.03f, 0.50f, 0.66f), r(0.40f, 0.04f, 0.80f, 0.40f))
            else -> listOf(r(0.03f, 0.03f, 0.48f, 0.66f), r(0.22f, 0.06f, 0.62f, 0.44f), r(0.46f, 0.04f, 0.80f, 0.36f))
        }
        superiores.take(cajas.size).forEachIndexed { i, p -> salida += p to (cajas[i] to Alinear.ARRIBA) }
        porRol[Rol.ABAJO]?.firstOrNull()?.let { salida += it to (r(0.34f, 0.40f, 0.70f, 0.83f) to Alinear.ARRIBA) }
    }
    porRol[Rol.PIES]?.firstOrNull()?.let { salida += it to (r(0.27f, 0.835f, 0.73f, 0.985f) to Alinear.ABAJO) }
    porRol[Rol.BOLSA]?.firstOrNull()?.let { salida += it to (r(0.71f, 0.44f, 0.97f, 0.68f) to Alinear.CENTRO) }

    // Accesorios en los huecos que quedan
    val huecos = mutableListOf(
        r(0.78f, 0.04f, 0.97f, 0.42f) to "alto",
        r(0.04f, 0.68f, 0.26f, 0.97f) to "alto",
        r(0.80f, 0.04f, 0.97f, 0.20f) to "chico",
        r(0.80f, 0.22f, 0.97f, 0.40f) to "chico",
        r(0.72f, 0.71f, 0.97f, 0.84f) to "chico",
    )
    fun tomar(prefiere: String): Rect? {
        val h = huecos.firstOrNull { it.second == prefiere } ?: huecos.firstOrNull() ?: return null
        huecos.remove(h)
        // Si se toma la columna derecha alta, se ocupan también los chicos de arriba, y al revés
        if (h.first.left > 0.75f && h.first.top < 0.1f) huecos.removeAll { it.first.left > 0.75f && it.first.top < 0.45f }
        return h.first
    }
    (porRol[Rol.MEDIAS].orEmpty()).forEach { p ->
        val caja = huecos.firstOrNull { it.first.left < 0.1f }?.also { huecos.remove(it) }?.first ?: tomar("alto")
        caja?.let { salida += p to (it to Alinear.CENTRO) }
    }
    (porRol[Rol.ALTO].orEmpty()).forEach { p -> tomar("alto")?.let { salida += p to (it to Alinear.CENTRO) } }
    (porRol[Rol.CHICO].orEmpty()).forEach { p -> tomar("chico")?.let { salida += p to (it to Alinear.CENTRO) } }
    porRol[Rol.BOLSA]?.drop(1)?.forEach { p -> tomar("chico")?.let { salida += p to (it to Alinear.CENTRO) } }
    return salida
}

// Dibujo

/** Lápiz que dibuja en coordenadas de 0 a 1 dentro de una caja. */
private class Lapiz(val c: Rect) {
    val path = Path()
    fun x(v: Float) = c.left + v * c.width
    fun y(v: Float) = c.top + v * c.height
    fun m(a: Float, b: Float) = path.moveTo(x(a), y(b))
    fun l(a: Float, b: Float) = path.lineTo(x(a), y(b))
    fun q(ca: Float, cb: Float, a: Float, b: Float) = path.quadraticTo(x(ca), y(cb), x(a), y(b))
    fun cerrar() = path.close()
    fun poligono(vararg p: Float) {
        m(p[0], p[1])
        var i = 2
        while (i < p.size) { l(p[i], p[i + 1]); i += 2 }
        cerrar()
    }
}

private fun figura(c: Rect, bloque: Lapiz.() -> Unit): Path = Lapiz(c).apply(bloque).path

private enum class Manga { NINGUNA, CORTA, LARGA }

/** Silueta de una prenda de arriba, simétrica. */
private fun Lapiz.torso(manga: Manga, bajo: Float, finManga: Float = 0.78f, cuello: Float = 0.12f, arriba: Float = 0.03f, holgura: Float = 0f) {
    val cuelloA = 0.38f
    val hombroX = 0.20f - holgura
    val axilaX = 0.24f - holgura
    m(cuelloA, arriba)
    q(0.5f, arriba + cuello * 2, 1 - cuelloA, arriba)
    l(1 - hombroX, arriba + 0.05f)
    when (manga) {
        Manga.LARGA -> { l(1f, finManga - 0.02f); l(0.88f, finManga); l(1 - axilaX, 0.30f) }
        Manga.CORTA -> { l(0.99f, 0.30f); l(0.86f, 0.40f); l(1 - axilaX, 0.30f) }
        Manga.NINGUNA -> l(1 - axilaX, 0.30f)
    }
    l(1 - axilaX, bajo)
    l(axilaX, bajo)
    when (manga) {
        Manga.LARGA -> { l(axilaX, 0.30f); l(0.12f, finManga); l(0f, finManga - 0.02f) }
        Manga.CORTA -> { l(axilaX, 0.30f); l(0.14f, 0.40f); l(0.01f, 0.30f) }
        Manga.NINGUNA -> l(axilaX, 0.30f)
    }
    l(hombroX, arriba + 0.05f)
    cerrar()
}

private class Trazos(val ds: DrawScope, val c: Rect, val tinta: Color, val grosor: Float) {
    fun x(v: Float) = c.left + v * c.width
    fun y(v: Float) = c.top + v * c.height
    fun linea(a: Float, b: Float, cc: Float, d: Float, color: Color = tinta, g: Float = grosor) =
        ds.drawLine(color, Offset(x(a), y(b)), Offset(x(cc), y(d)), g, StrokeCap.Round)
    fun punto(a: Float, b: Float, rr: Float = 0.018f, color: Color = tinta) =
        ds.drawCircle(color, rr * c.width.coerceAtLeast(c.height), Offset(x(a), y(b)))
    fun relleno(p: Path, color: Color) = ds.drawPath(p, color)
    fun contorno(p: Path, color: Color = tinta, g: Float = grosor) = ds.drawPath(p, color, style = Stroke(g))
    fun arco(l: Float, t: Float, rr: Float, b: Float, inicio: Float, barrido: Float, g: Float = grosor * 2.2f, color: Color = tinta) =
        ds.drawArc(color, inicio, barrido, false, Offset(x(l), y(t)), Size(x(rr) - x(l), y(b) - y(t)), style = Stroke(g, cap = StrokeCap.Round))
}

private fun colorDe(nombre: String, colores: List<ColorPrenda>): Color {
    val argb = colores.firstOrNull { it.nombre == nombre }?.argb ?: 0L
    return if (argb == 0L) Color(0xFF9C8F86) else Color(argb.toInt())
}

private fun DrawScope.dibujarPieza(pieza: PiezaBasica, lugar: Pair<Rect, Alinear>, colores: List<ColorPrenda>) {
    val (fraccion, alinear) = lugar
    val slot = Rect(fraccion.left * size.width, fraccion.top * size.height, fraccion.right * size.width, fraccion.bottom * size.height)
    val a = proporcion(pieza.forma)
    val caja = if (slot.width / slot.height > a) {
        val w = slot.height * a
        Rect(slot.center.x - w / 2, slot.top, slot.center.x + w / 2, slot.bottom)
    } else {
        val h = slot.width / a
        val top = when (alinear) {
            Alinear.ARRIBA -> slot.top
            Alinear.CENTRO -> slot.center.y - h / 2
            Alinear.ABAJO -> slot.bottom - h
        }
        Rect(slot.left, top, slot.right, top + h)
    }
    val base = colorDe(pieza.color, colores)
    val oscuro = base.luminance() < 0.18f
    val tinta = if (oscuro) lerp(base, Color.White, 0.28f) else lerp(base, Color.Black, 0.32f)
    val t = Trazos(this, caja, tinta, (size.minDimension * 0.006f).coerceAtLeast(1.2f))

    if (pieza.forma in pares) {
        val mitad = caja.width / 2
        listOf(Rect(caja.left, caja.top, caja.left + mitad * 1.04f, caja.bottom), Rect(caja.left + mitad * 0.96f, caja.top, caja.right, caja.bottom))
            .forEach { c -> zapato(pieza.forma, Trazos(this, c, tinta, t.grosor), base, pieza.patron) }
        return
    }
    val silueta = silueta(pieza.forma, caja)
    // Sombrita suave, como foto sobre mesa
    translate(t.grosor * 1.6f, t.grosor * 2.2f) { drawPath(silueta, Color.Black.copy(alpha = 0.16f)) }
    val relleno = if (pieza.forma == Forma.MEDIAS) base.copy(alpha = 0.82f) else base
    if (pieza.forma != Forma.LENTES) drawPath(silueta, relleno)
    if (pieza.patron != Patron.LISO) clipPath(silueta) { patron(pieza.patron, caja, base) }
    if (pieza.forma == Forma.LENTES) {
        t.contorno(silueta, base, t.grosor * 2.6f)
    } else {
        t.contorno(silueta)
    }
    detalles(pieza.forma, t, base)
}

private val pares = setOf(
    Forma.BOTAS_ALTAS, Forma.BOTINES, Forma.MOCASINES, Forma.TENIS, Forma.TACONES, Forma.FLATS, Forma.BOTAS_LLUVIA,
)

private fun silueta(f: Forma, c: Rect): Path = figura(c) {
    when (f) {
        Forma.PLAYERA -> torso(Manga.CORTA, 0.96f)
        Forma.POLO -> torso(Manga.CORTA, 0.96f, cuello = 0.05f)
        Forma.TOP -> poligono(0.34f, 0f, 0.40f, 0f, 0.5f, 0.14f, 0.60f, 0f, 0.66f, 0f, 0.68f, 0.18f, 0.76f, 0.34f, 0.76f, 0.97f, 0.24f, 0.97f, 0.24f, 0.34f, 0.32f, 0.18f)
        Forma.CAMISA, Forma.BLUSA_MONO -> torso(Manga.LARGA, 0.97f, finManga = 0.86f, cuello = 0.06f)
        Forma.SUETER -> torso(Manga.LARGA, 0.92f, finManga = 0.88f, cuello = 0.06f, holgura = 0.03f)
        Forma.CUELLO_TORTUGA -> {
            poligono(0.40f, 0f, 0.60f, 0f, 0.61f, 0.10f, 0.39f, 0.10f)
            torso(Manga.LARGA, 0.97f, finManga = 0.92f, cuello = 0.02f, arriba = 0.08f)
        }
        Forma.CARDIGAN -> torso(Manga.LARGA, 0.94f, finManga = 0.9f, cuello = 0.2f, holgura = 0.02f)
        Forma.CHALECO -> poligono(0.30f, 0f, 0.40f, 0f, 0.5f, 0.45f, 0.60f, 0f, 0.70f, 0f, 0.74f, 0.20f, 0.84f, 0.34f, 0.84f, 0.92f, 0.5f, 0.98f, 0.16f, 0.92f, 0.16f, 0.34f, 0.26f, 0.20f)
        Forma.BLAZER -> torso(Manga.LARGA, 0.98f, finManga = 0.9f, cuello = 0.24f)
        Forma.CHAMARRA, Forma.CHAMARRA_CUERO -> torso(Manga.LARGA, 0.86f, finManga = 0.9f, cuello = 0.08f, holgura = 0.02f)
        Forma.ABRIGO, Forma.GABARDINA -> torso(Manga.LARGA, 0.99f, finManga = 0.64f, cuello = 0.14f, holgura = -0.02f)
        Forma.IMPERMEABLE -> {
            m(0.33f, 0.07f); q(0.5f, -0.06f, 0.67f, 0.07f); l(0.62f, 0.10f); l(0.38f, 0.10f); cerrar()
            torso(Manga.LARGA, 0.96f, finManga = 0.62f, cuello = 0.06f, arriba = 0.06f, holgura = -0.02f)
        }
        Forma.PANTALON_ANCHO -> poligono(0.2f, 0f, 0.8f, 0f, 0.98f, 1f, 0.56f, 1f, 0.5f, 0.3f, 0.44f, 1f, 0.02f, 1f)
        Forma.JEANS -> poligono(0.18f, 0f, 0.82f, 0f, 0.88f, 1f, 0.54f, 1f, 0.5f, 0.3f, 0.46f, 1f, 0.12f, 1f)
        Forma.LEGGINGS -> poligono(0.22f, 0f, 0.78f, 0f, 0.70f, 1f, 0.54f, 1f, 0.5f, 0.28f, 0.46f, 1f, 0.30f, 1f)
        Forma.JOGGER -> poligono(0.18f, 0f, 0.82f, 0f, 0.86f, 0.88f, 0.78f, 0.92f, 0.78f, 1f, 0.55f, 1f, 0.55f, 0.92f, 0.5f, 0.3f, 0.45f, 0.92f, 0.45f, 1f, 0.22f, 1f, 0.22f, 0.92f, 0.14f, 0.88f)
        Forma.FALDA_PLISADA -> poligono(0.28f, 0f, 0.72f, 0f, 0.94f, 0.92f, 0.06f, 0.92f)
        Forma.FALDA_LARGA -> { m(0.30f, 0f); l(0.70f, 0f); q(0.80f, 0.5f, 0.86f, 1f); l(0.14f, 1f); q(0.20f, 0.5f, 0.30f, 0f); cerrar() }
        Forma.FALDA_CORTA -> poligono(0.26f, 0f, 0.74f, 0f, 0.88f, 0.96f, 0.12f, 0.96f)
        Forma.SHORT -> poligono(0.14f, 0f, 0.86f, 0f, 0.96f, 0.94f, 0.56f, 0.94f, 0.5f, 0.42f, 0.44f, 0.94f, 0.04f, 0.94f)
        Forma.VESTIDO -> { m(0.34f, 0f); l(0.40f, 0f); q(0.5f, 0.09f, 0.60f, 0f); l(0.66f, 0f); l(0.70f, 0.12f); l(0.64f, 0.36f); l(0.84f, 1f); l(0.16f, 1f); l(0.36f, 0.36f); l(0.30f, 0.12f); cerrar() }
        Forma.VESTIDO_PUNTO -> torso(Manga.LARGA, 0.99f, finManga = 0.54f, cuello = 0.04f)
        Forma.BOLSA -> { poligono(0.12f, 0.38f, 0.88f, 0.38f, 0.96f, 1f, 0.04f, 1f) }
        Forma.TOTE -> poligono(0.14f, 0.32f, 0.86f, 0.32f, 0.9f, 1f, 0.10f, 1f)
        Forma.MOCHILA -> { m(0.18f, 0.3f); q(0.18f, 0.12f, 0.5f, 0.12f); q(0.82f, 0.12f, 0.82f, 0.3f); l(0.84f, 1f); l(0.16f, 1f); cerrar() }
        Forma.BUFANDA -> poligono(0.24f, 0f, 0.76f, 0f, 0.80f, 0.92f, 0.20f, 0.92f)
        Forma.BOINA -> { m(0.04f, 0.62f); q(0.10f, 0.12f, 0.5f, 0.14f); q(0.96f, 0.16f, 0.96f, 0.62f); q(0.5f, 0.86f, 0.04f, 0.62f); cerrar() }
        Forma.GORRO -> { m(0.12f, 0.70f); q(0.10f, 0.0f, 0.5f, 0.02f); q(0.90f, 0.0f, 0.88f, 0.70f); l(0.90f, 0.96f); l(0.10f, 0.96f); cerrar() }
        Forma.LENTES -> {
            path.addOval(Rect(x(0.04f), y(0.18f), x(0.44f), y(0.86f)))
            path.addOval(Rect(x(0.56f), y(0.18f), x(0.96f), y(0.86f)))
        }
        Forma.CINTURON -> poligono(0f, 0.3f, 1f, 0.3f, 1f, 0.7f, 0f, 0.7f)
        Forma.PARAGUAS -> {
            m(0.02f, 0.42f); q(0.06f, 0.02f, 0.5f, 0.02f); q(0.94f, 0.02f, 0.98f, 0.42f)
            q(0.86f, 0.34f, 0.74f, 0.42f); q(0.62f, 0.34f, 0.5f, 0.42f); q(0.38f, 0.34f, 0.26f, 0.42f); q(0.14f, 0.34f, 0.02f, 0.42f); cerrar()
        }
        Forma.MEDIAS -> poligono(0.18f, 0f, 0.82f, 0f, 0.74f, 0.92f, 0.84f, 1f, 0.56f, 1f, 0.54f, 0.24f, 0.46f, 0.24f, 0.44f, 1f, 0.16f, 1f, 0.26f, 0.92f)
        else -> poligono(0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f)
    }
}

private fun DrawScope.patron(p: Patron, c: Rect, base: Color) {
    val linea = if (base.luminance() > 0.5f) Color(0xFF1F2D5A) else Color(0xFFF3E9D2)
    val paso = c.height * 0.075f
    when (p) {
        Patron.RAYAS -> {
            var yy = c.top + paso
            while (yy < c.bottom) { drawLine(linea, Offset(c.left, yy), Offset(c.right, yy), paso * 0.35f); yy += paso }
        }
        Patron.CUADROS -> {
            val claro = linea.copy(alpha = 0.35f)
            var yy = c.top + paso / 2
            while (yy < c.bottom) { drawLine(claro, Offset(c.left, yy), Offset(c.right, yy), paso * 0.28f); yy += paso }
            var xx = c.left + paso / 2
            while (xx < c.right) { drawLine(claro, Offset(xx, c.top), Offset(xx, c.bottom), paso * 0.28f); xx += paso }
            yy = c.top
            while (yy < c.bottom) { drawLine(linea.copy(alpha = 0.6f), Offset(c.left, yy), Offset(c.right, yy), paso * 0.06f); yy += paso * 2 }
        }
        Patron.ROMBOS -> {
            val claro = linea.copy(alpha = 0.45f)
            val d = c.width * 0.22f
            var k = -c.height
            while (k < c.width + c.height) {
                drawLine(claro, Offset(c.left + k, c.top), Offset(c.left + k + c.height, c.bottom), d * 0.08f)
                drawLine(claro, Offset(c.left + k, c.bottom), Offset(c.left + k + c.height, c.top), d * 0.08f)
                k += d
            }
        }
        Patron.LISO -> Unit
    }
}

private fun detalles(f: Forma, t: Trazos, base: Color) {
    when (f) {
        Forma.CAMISA, Forma.BLUSA_MONO -> {
            t.relleno(figura(t.c) { poligono(0.38f, 0.03f, 0.5f, 0.12f, 0.40f, 0.16f, 0.33f, 0.06f) }, base)
            t.contorno(figura(t.c) { poligono(0.38f, 0.03f, 0.5f, 0.12f, 0.40f, 0.16f, 0.33f, 0.06f) })
            t.relleno(figura(t.c) { poligono(0.62f, 0.03f, 0.5f, 0.12f, 0.60f, 0.16f, 0.67f, 0.06f) }, base)
            t.contorno(figura(t.c) { poligono(0.62f, 0.03f, 0.5f, 0.12f, 0.60f, 0.16f, 0.67f, 0.06f) })
            t.linea(0.5f, 0.12f, 0.5f, 0.97f)
            listOf(0.28f, 0.45f, 0.62f, 0.79f).forEach { t.punto(0.53f, it, 0.010f) }
            if (f == Forma.BLUSA_MONO) {
                val mono = Color(0xFF3B2A22)
                t.relleno(figura(t.c) { poligono(0.5f, 0.15f, 0.36f, 0.08f, 0.36f, 0.24f) }, mono)
                t.relleno(figura(t.c) { poligono(0.5f, 0.15f, 0.64f, 0.08f, 0.64f, 0.24f) }, mono)
                t.linea(0.49f, 0.16f, 0.44f, 0.38f, mono, t.grosor * 2.5f)
                t.linea(0.51f, 0.16f, 0.56f, 0.38f, mono, t.grosor * 2.5f)
            }
        }
        Forma.POLO -> {
            t.contorno(figura(t.c) { poligono(0.38f, 0.03f, 0.5f, 0.10f, 0.42f, 0.16f, 0.34f, 0.07f) })
            t.contorno(figura(t.c) { poligono(0.62f, 0.03f, 0.5f, 0.10f, 0.58f, 0.16f, 0.66f, 0.07f) })
            t.linea(0.5f, 0.10f, 0.5f, 0.30f)
            t.punto(0.5f, 0.18f, 0.010f); t.punto(0.5f, 0.26f, 0.010f)
        }
        Forma.SUETER -> {
            t.linea(0.27f, 0.86f, 0.73f, 0.86f)
            t.linea(0.02f, 0.80f, 0.13f, 0.82f); t.linea(0.98f, 0.80f, 0.87f, 0.82f)
            t.arco(0.40f, -0.02f, 0.60f, 0.12f, 0f, 180f, t.grosor)
        }
        Forma.CUELLO_TORTUGA -> {
            t.linea(0.41f, 0.04f, 0.59f, 0.04f); t.linea(0.41f, 0.07f, 0.59f, 0.07f)
            t.linea(0.27f, 0.92f, 0.73f, 0.92f)
        }
        Forma.CARDIGAN -> {
            t.linea(0.5f, 0.42f, 0.5f, 0.94f)
            t.linea(0.38f, 0.03f, 0.5f, 0.42f); t.linea(0.62f, 0.03f, 0.5f, 0.42f)
            listOf(0.50f, 0.62f, 0.74f, 0.86f).forEach { t.punto(0.535f, it, 0.012f) }
            t.linea(0.26f, 0.88f, 0.74f, 0.88f)
        }
        Forma.CHALECO -> {
            t.linea(0.5f, 0.45f, 0.5f, 0.98f)
            listOf(0.58f, 0.70f, 0.82f).forEach { t.punto(0.53f, it, 0.012f) }
            t.linea(0.18f, 0.86f, 0.5f, 0.92f); t.linea(0.82f, 0.86f, 0.5f, 0.92f)
        }
        Forma.BLAZER -> {
            t.linea(0.38f, 0.03f, 0.5f, 0.52f); t.linea(0.62f, 0.03f, 0.5f, 0.52f)
            t.linea(0.38f, 0.03f, 0.30f, 0.20f); t.linea(0.30f, 0.20f, 0.40f, 0.26f)
            t.linea(0.62f, 0.03f, 0.70f, 0.20f); t.linea(0.70f, 0.20f, 0.60f, 0.26f)
            t.linea(0.5f, 0.52f, 0.5f, 0.98f)
            t.punto(0.53f, 0.60f, 0.014f)
            t.linea(0.30f, 0.68f, 0.43f, 0.68f); t.linea(0.57f, 0.68f, 0.70f, 0.68f)
        }
        Forma.ABRIGO, Forma.GABARDINA -> {
            t.linea(0.38f, 0.03f, 0.48f, 0.30f); t.linea(0.62f, 0.03f, 0.52f, 0.30f)
            t.linea(0.38f, 0.03f, 0.28f, 0.14f); t.linea(0.28f, 0.14f, 0.42f, 0.20f)
            t.linea(0.62f, 0.03f, 0.72f, 0.14f); t.linea(0.72f, 0.14f, 0.58f, 0.20f)
            t.linea(0.5f, 0.30f, 0.5f, 0.99f)
            if (f == Forma.GABARDINA) {
                t.linea(0.26f, 0.44f, 0.74f, 0.44f, g = t.grosor * 3.2f)
                t.linea(0.56f, 0.44f, 0.60f, 0.62f, g = t.grosor * 2f)
                listOf(0.30f, 0.36f).forEach { t.punto(0.44f, it, 0.010f); t.punto(0.56f, it, 0.010f) }
            } else {
                listOf(0.38f, 0.50f, 0.62f).forEach { t.punto(0.54f, it, 0.012f) }
                t.linea(0.28f, 0.62f, 0.42f, 0.62f); t.linea(0.58f, 0.62f, 0.72f, 0.62f)
            }
        }
        Forma.IMPERMEABLE -> {
            t.linea(0.5f, 0.10f, 0.5f, 0.96f, g = t.grosor * 1.6f)
            t.linea(0.28f, 0.60f, 0.42f, 0.60f); t.linea(0.58f, 0.60f, 0.72f, 0.60f)
        }
        Forma.CHAMARRA -> {
            t.contorno(figura(t.c) { poligono(0.38f, 0.03f, 0.5f, 0.12f, 0.40f, 0.20f, 0.30f, 0.08f) })
            t.contorno(figura(t.c) { poligono(0.62f, 0.03f, 0.5f, 0.12f, 0.60f, 0.20f, 0.70f, 0.08f) })
            t.linea(0.5f, 0.12f, 0.5f, 0.86f)
            t.linea(0.30f, 0.30f, 0.44f, 0.30f); t.linea(0.56f, 0.30f, 0.70f, 0.30f)
            t.linea(0.30f, 0.30f, 0.30f, 0.42f); t.linea(0.70f, 0.30f, 0.70f, 0.42f)
            t.linea(0.26f, 0.78f, 0.74f, 0.78f)
            listOf(0.22f, 0.40f, 0.58f).forEach { t.punto(0.53f, it, 0.010f) }
        }
        Forma.CHAMARRA_CUERO -> {
            t.contorno(figura(t.c) { poligono(0.38f, 0.03f, 0.56f, 0.22f, 0.44f, 0.30f, 0.28f, 0.10f) })
            t.contorno(figura(t.c) { poligono(0.62f, 0.03f, 0.72f, 0.10f, 0.62f, 0.18f) })
            t.linea(0.56f, 0.22f, 0.62f, 0.86f, Color(0xFFB0B0B0))
            t.linea(0.30f, 0.50f, 0.40f, 0.46f, Color(0xFFB0B0B0))
            t.linea(0.24f, 0.80f, 0.76f, 0.80f, g = t.grosor * 2f)
        }
        Forma.PANTALON_ANCHO -> {
            t.linea(0.2f, 0.06f, 0.8f, 0.06f)
            t.linea(0.5f, 0.06f, 0.5f, 0.3f)
            t.linea(0.30f, 0.08f, 0.26f, 0.98f, t.tinta.copy(alpha = 0.4f)); t.linea(0.70f, 0.08f, 0.74f, 0.98f, t.tinta.copy(alpha = 0.4f))
        }
        Forma.JEANS -> {
            val hilo = Color(0xFFD9A441)
            t.linea(0.18f, 0.06f, 0.82f, 0.06f, hilo)
            t.arco(0.16f, 0.0f, 0.40f, 0.24f, 0f, 90f, t.grosor, hilo)
            t.arco(0.60f, 0.0f, 0.84f, 0.24f, 90f, 90f, t.grosor, hilo)
            t.linea(0.5f, 0.06f, 0.5f, 0.28f, hilo)
        }
        Forma.LEGGINGS -> t.linea(0.22f, 0.05f, 0.78f, 0.05f)
        Forma.JOGGER -> {
            t.linea(0.18f, 0.07f, 0.82f, 0.07f)
            t.linea(0.47f, 0.07f, 0.45f, 0.18f); t.linea(0.53f, 0.07f, 0.55f, 0.18f)
        }
        Forma.FALDA_PLISADA -> {
            t.linea(0.28f, 0.08f, 0.72f, 0.08f)
            listOf(0.2f, 0.35f, 0.5f, 0.65f, 0.8f).forEach { k ->
                val arriba = 0.28f + (k - 0.06f) / 0.88f * 0.44f
                t.linea(arriba, 0.10f, k, 0.92f)
            }
        }
        Forma.FALDA_LARGA, Forma.FALDA_CORTA -> t.linea(0.28f, 0.06f, 0.72f, 0.06f)
        Forma.SHORT -> { t.linea(0.14f, 0.08f, 0.86f, 0.08f); t.linea(0.5f, 0.08f, 0.5f, 0.42f) }
        Forma.VESTIDO -> t.linea(0.37f, 0.36f, 0.63f, 0.36f)
        Forma.VESTIDO_PUNTO -> { t.linea(0.27f, 0.94f, 0.73f, 0.94f); t.linea(0.02f, 0.50f, 0.12f, 0.52f); t.linea(0.98f, 0.50f, 0.88f, 0.52f) }
        Forma.BOLSA -> {
            t.arco(0.28f, 0.04f, 0.72f, 0.70f, 180f, 180f)
            t.linea(0.08f, 0.56f, 0.92f, 0.56f)
            t.punto(0.5f, 0.62f, 0.03f, Color(0xFFC9A54A))
        }
        Forma.TOTE -> {
            t.arco(0.22f, 0.0f, 0.46f, 0.64f, 180f, 180f)
            t.arco(0.54f, 0.0f, 0.78f, 0.64f, 180f, 180f)
        }
        Forma.MOCHILA -> {
            t.arco(0.38f, 0.0f, 0.62f, 0.24f, 180f, 180f)
            t.contorno(figura(t.c) { poligono(0.28f, 0.6f, 0.72f, 0.6f, 0.72f, 0.92f, 0.28f, 0.92f) })
            t.linea(0.28f, 0.68f, 0.72f, 0.68f)
        }
        Forma.BUFANDA -> listOf(0.28f, 0.36f, 0.44f, 0.52f, 0.60f, 0.68f, 0.76f).forEach { k -> t.linea(k, 0.92f, k - 0.01f, 1f, base, t.grosor * 1.6f) }
        Forma.BOINA -> t.linea(0.5f, 0.14f, 0.5f, 0.04f, g = t.grosor * 3f)
        Forma.GORRO -> { t.linea(0.10f, 0.72f, 0.90f, 0.72f); listOf(0.2f, 0.35f, 0.5f, 0.65f, 0.8f).forEach { t.linea(it, 0.74f, it, 0.94f) } }
        Forma.LENTES -> { t.arco(0.40f, 0.38f, 0.60f, 0.62f, 200f, 140f, t.grosor * 2.6f, base) }
        Forma.CINTURON -> {
            t.contorno(figura(t.c) { poligono(0.16f, 0.15f, 0.26f, 0.15f, 0.26f, 0.85f, 0.16f, 0.85f) }, Color(0xFFC9A54A), t.grosor * 1.8f)
            listOf(0.4f, 0.5f, 0.6f).forEach { t.punto(it, 0.5f, 0.006f) }
        }
        Forma.PARAGUAS -> {
            t.linea(0.5f, 0.02f, 0.5f, 0.88f, Color(0xFF3B2A22), t.grosor * 2f)
            t.arco(0.5f, 0.76f, 0.70f, 1.0f, 0f, 180f, t.grosor * 2f, Color(0xFF3B2A22))
            listOf(0.26f, 0.74f).forEach { t.linea(0.5f, 0.04f, it, 0.40f) }
        }
        else -> Unit
    }
}

/** Un zapato visto de lado, dentro de su mitad de la caja. */
private fun zapato(f: Forma, t: Trazos, base: Color, patron: Patron) {
    val p = figura(t.c) {
        when (f) {
            Forma.BOTAS_ALTAS -> { m(0.22f, 0f); l(0.56f, 0f); l(0.56f, 0.74f); q(0.96f, 0.80f, 0.96f, 0.96f); l(0.18f, 0.96f); cerrar() }
            Forma.BOTAS_LLUVIA -> { m(0.18f, 0.04f); l(0.58f, 0.04f); l(0.58f, 0.62f); q(0.96f, 0.68f, 0.96f, 0.94f); l(0.16f, 0.94f); cerrar() }
            Forma.BOTINES -> { m(0.20f, 0.12f); l(0.52f, 0.12f); l(0.54f, 0.58f); q(0.96f, 0.66f, 0.96f, 0.92f); l(0.18f, 0.92f); cerrar() }
            Forma.TENIS -> { m(0.06f, 0.48f); l(0.16f, 0.22f); l(0.46f, 0.30f); q(0.70f, 0.48f, 0.90f, 0.56f); q(0.98f, 0.62f, 0.96f, 0.88f); l(0.06f, 0.88f); cerrar() }
            Forma.MOCASINES -> { m(0.06f, 0.40f); l(0.40f, 0.38f); q(0.96f, 0.46f, 0.96f, 0.82f); l(0.06f, 0.82f); cerrar() }
            Forma.FLATS -> { m(0.06f, 0.48f); q(0.40f, 0.58f, 0.70f, 0.52f); q(0.96f, 0.56f, 0.96f, 0.80f); l(0.06f, 0.80f); cerrar() }
            Forma.TACONES -> { m(0.10f, 0.20f); l(0.22f, 0.22f); q(0.50f, 0.56f, 0.94f, 0.66f); l(0.96f, 0.82f); l(0.30f, 0.82f); l(0.20f, 0.60f); l(0.18f, 0.98f); l(0.12f, 0.98f); l(0.12f, 0.56f); cerrar() }
            else -> poligono(0f, 0f, 1f, 0f, 1f, 1f, 0f, 1f)
        }
    }
    with(t.ds) { translate(t.grosor * 1.4f, t.grosor * 1.8f) { drawPath(p, Color.Black.copy(alpha = 0.16f)) } }
    t.relleno(p, base)
    if (patron != Patron.LISO) with(t.ds) { clipPath(p) { patron(patron, t.c, base) } }
    t.contorno(p)
    when (f) {
        Forma.TENIS -> { t.linea(0.06f, 0.78f, 0.96f, 0.78f, Color(0xFFDDDDDD), t.grosor * 3f); listOf(0.26f, 0.34f, 0.42f).forEach { t.linea(it, 0.30f, it + 0.06f, 0.46f) } }
        Forma.MOCASINES -> t.linea(0.48f, 0.44f, 0.66f, 0.48f, Color(0xFFC9A54A), t.grosor * 2f)
        Forma.BOTINES, Forma.BOTAS_ALTAS -> t.linea(0.16f, 0.90f, 0.96f, 0.90f)
        Forma.BOTAS_LLUVIA -> { t.linea(0.18f, 0.20f, 0.58f, 0.20f, g = t.grosor * 2f); t.linea(0.16f, 0.86f, 0.96f, 0.86f, g = t.grosor * 2f) }
        else -> Unit
    }
}
