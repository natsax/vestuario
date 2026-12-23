package com.natsax.vestuario.ui.outfit

import androidx.compose.foundation.background
import com.natsax.vestuario.R
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.ColorPrenda
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.Prenda
import java.io.File
import kotlin.random.Random

/** Fondos del lienzo: texturas propias que eligió Laura. */
enum class Fondo(val nombre: String, @DrawableRes val imagen: Int, val colorBase: Long, val oscuro: Boolean = false) {
    PAPEL_NEGRO("Papel negro arrugado", R.drawable.fondo_papel_negro, 0xFF303032, oscuro = true),
    PAPEL_BEIGE("Papel beige arrugado", R.drawable.fondo_papel_beige, 0xFFE6D6BE),
    PAPEL_BLANCO("Papel blanco arrugado", R.drawable.fondo_papel_blanco, 0xFFF2F2F0),
    PAPEL_TEXTURIZADO("Papel beige texturizado", R.drawable.fondo_papel_texturizado, 0xFFE8DCC8),
    CONCRETO("Concreto gris", R.drawable.fondo_concreto, 0xFF8E8E8E),
    METAL("Metal gris", R.drawable.fondo_metal, 0xFFB4BEC6),
    SEDA("Seda blanca", R.drawable.fondo_seda, 0xFFEDEDEF),
    MARMOL_BLANCO("Mármol blanco", R.drawable.fondo_marmol_blanco, 0xFFF0F0EE),
}

/** Proporción ancho / alto del lienzo, como una foto vertical. */
const val PROPORCION_LIENZO = 0.8f

/** Elige el fondo según qué tan clara u oscura es la ropa del outfit. */
fun fondoAutomatico(prendas: List<Prenda>, colores: List<ColorPrenda>): Fondo =
    fondoPorColores(prendas.map { it.color }, colores)

/** Igual que [fondoAutomatico], a partir de los nombres de los colores. */
fun fondoPorColores(nombres: List<String>, colores: List<ColorPrenda>): Fondo {
    if (nombres.isEmpty()) return Fondo.CONCRETO
    val luz = nombres.map { nombre ->
        val argb = colores.firstOrNull { it.nombre == nombre }?.argb ?: 0L
        if (argb == 0L) 0.5 else {
            val r = ((argb shr 16) and 0xFF) / 255.0
            val g = ((argb shr 8) and 0xFF) / 255.0
            val b = (argb and 0xFF) / 255.0
            0.299 * r + 0.587 * g + 0.114 * b
        }
    }.average()
    return when {
        luz < 0.38 -> Fondo.PAPEL_BEIGE
        luz > 0.62 -> Fondo.PAPEL_NEGRO
        else -> Fondo.CONCRETO
    }
}

private enum class Alinear { ARRIBA, CENTRO, ABAJO }

private class Lugar(val prenda: Prenda, val caja: Rect, val alinear: Alinear)

private val tiposBolsa = setOf("Bolsa", "Mochila", "Cangurera", "Clutch o cartera de mano", "Tote o bolsa de playa")

private val ordenCapas = listOf("Encima", "Arriba", "Cuerpo completo", "Abajo", "Pies", "Accesorio")

private fun Rect.seEncima(otro: Rect): Boolean {
    val ancho = minOf(right, otro.right) - maxOf(left, otro.left)
    val alto = minOf(bottom, otro.bottom) - maxOf(top, otro.top)
    return ancho > 0 && alto > 0 && ancho * alto > 0.3f * width * height
}

/**
 * Acomoda cada prenda en su lugar del flat lay (fracciones del lienzo).
 * Varias prendas de arriba (blusas, suéteres, chamarras) se reparten una al lado
 * de la otra en lugar de encimarse.
 */
private fun acomodar(prendas: List<Prenda>): List<Lugar> {
    val ordenadas = prendas.sortedBy { ordenCapas.indexOf(it.capa).let { i -> if (i < 0) 99 else i } }
    val hayVestido = ordenadas.any { it.capa == "Cuerpo completo" }
    val superiores = ordenadas.filter { it.capa == "Encima" || it.capa == "Arriba" }
    val lugaresArriba: List<Rect> = if (hayVestido) {
        listOf(
            Rect(0.02f, 0.02f, 0.27f, 0.36f), Rect(0.73f, 0.02f, 0.98f, 0.36f),
            Rect(0.02f, 0.38f, 0.27f, 0.64f), Rect(0.73f, 0.38f, 0.98f, 0.64f),
        )
    } else when (superiores.size) {
        0, 1 -> listOf(Rect(0.22f, 0.02f, 0.78f, 0.42f))
        2 -> listOf(Rect(0.03f, 0.02f, 0.50f, 0.42f), Rect(0.53f, 0.05f, 0.96f, 0.41f))
        else -> listOf(
            Rect(0.02f, 0.02f, 0.40f, 0.32f), Rect(0.60f, 0.02f, 0.98f, 0.32f),
            Rect(0.71f, 0.34f, 0.98f, 0.60f), Rect(0.02f, 0.34f, 0.29f, 0.60f),
        )
    }
    val usadosArriba = lugaresArriba.take(superiores.size)
    val huecosAccesorios = listOf(
        Rect(0.44f, 0.02f, 0.56f, 0.12f),
        Rect(0.76f, 0.46f, 0.92f, 0.62f),
        Rect(0.05f, 0.48f, 0.26f, 0.66f),
        Rect(0.05f, 0.72f, 0.28f, 0.92f),
        Rect(0.40f, 0.02f, 0.52f, 0.10f),
        Rect(0.08f, 0.93f, 0.26f, 0.99f),
    ).filter { hueco -> usadosArriba.none { hueco.seEncima(it) } }.toMutableList()

    // La bolsa va a la izquierda, a media altura, como en la foto de referencia
    val lugarBolsa = Rect(0.03f, 0.46f, 0.29f, 0.72f)
    if (ordenadas.any { it.tipo in tiposBolsa }) huecosAccesorios.removeAll { it.seEncima(lugarBolsa) || lugarBolsa.seEncima(it) }
    var bolsas = 0

    var indiceArriba = 0
    return ordenadas.map { p ->
        when (p.capa) {
            "Encima", "Arriba" -> Lugar(p, lugaresArriba.getOrElse(indiceArriba++) { lugaresArriba.last() }, Alinear.ARRIBA)
            "Cuerpo completo" -> Lugar(p, Rect(0.26f, 0.05f, 0.74f, 0.93f), Alinear.ARRIBA)
            "Abajo" -> Lugar(p, Rect(0.30f, 0.33f, 0.70f, 0.97f), Alinear.ARRIBA)
            "Pies" -> Lugar(p, Rect(0.68f, 0.71f, 0.97f, 0.93f), Alinear.CENTRO)
            else -> if (p.tipo in tiposBolsa && bolsas++ == 0) Lugar(p, lugarBolsa, Alinear.CENTRO) else Lugar(p, huecosAccesorios.removeFirstOrNull() ?: Rect(0.78f, 0.02f, 0.95f, 0.14f), Alinear.CENTRO)
        }
    }
}

/** Rectángulo en pantalla de una prenda, ya movida y escalada. */
private fun rectEnPantalla(l: Lugar, w: Float, h: Float): Rect {
    val c = Rect(l.caja.left * w, l.caja.top * h, l.caja.right * w, l.caja.bottom * h)
    val s = l.prenda.escala
    val centro = c.center + Offset(l.prenda.posX * w, l.prenda.posY * h)
    return Rect(centro.x - c.width * s / 2, centro.y - c.height * s / 2, centro.x + c.width * s / 2, centro.y + c.height * s / 2)
}

/**
 * Las prendas recortadas acomodadas planas sobre un fondo liso, estilo flat lay.
 * Si [interactivo], tocar una prenda la selecciona y la seleccionada se mueve con un dedo
 * y se agranda o achica con dos.
 */
@Composable
fun Lienzo(
    prendas: List<Prenda>,
    espalda: Boolean,
    fondo: Fondo?,
    modifier: Modifier = Modifier,
    seleccion: Long? = null,
    interactivo: Boolean = false,
    alTocar: (Long?) -> Unit = {},
    alTransformar: (id: Long, dx: Float, dy: Float, zoom: Float) -> Unit = { _, _, _, _ -> },
    vacio: @Composable () -> Unit = {},
) {
    val lugares = acomodar(prendas)
    val lugaresActuales by rememberUpdatedState(lugares)
    val alTocarActual by rememberUpdatedState(alTocar)
    val alTransformarActual by rememberUpdatedState(alTransformar)
    BoxWithConstraints(modifier.clipToBounds()) {
        val densidad = LocalDensity.current
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()
        var gestos: Modifier = Modifier
        if (interactivo) {
            gestos = gestos.pointerInput(w, h) {
                detectTapGestures { toque ->
                    val tocada = lugaresActuales.lastOrNull { rectEnPantalla(it, w, h).contains(toque) }
                    alTocarActual(tocada?.prenda?.id)
                }
            }
            if (seleccion != null) {
                gestos = gestos.pointerInput(seleccion, w, h) {
                    detectTransformGestures { _, mover, zoom, _ ->
                        alTransformarActual(seleccion, mover.x / w, mover.y / h, zoom)
                    }
                }
            }
        }

        Box(Modifier.fillMaxSize().then(gestos)) {
            // Sin fondo elegido (miniaturas de la biblioteca): blanco liso
            if (fondo == null) Box(Modifier.fillMaxSize().background(Color.White))
            else DibujoFondo(fondo, Modifier.fillMaxSize())
            if (prendas.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { vacio() }
            lugares.forEach { l ->
                val c = l.caja
                val alineacion = when (l.alinear) {
                    Alinear.ARRIBA -> Alignment.TopCenter
                    Alinear.CENTRO -> Alignment.Center
                    Alinear.ABAJO -> Alignment.BottomCenter
                }
                val foto = File(if (espalda) l.prenda.fotoEspalda else l.prenda.fotoFrente)
                with(densidad) {
                    Box(
                        Modifier
                            .offset((c.left * w).toDp(), (c.top * h).toDp())
                            .size((c.width * w).toDp(), (c.height * h).toDp())
                            .graphicsLayer {
                                translationX = l.prenda.posX * w
                                translationY = l.prenda.posY * h
                                scaleX = l.prenda.escala
                                scaleY = l.prenda.escala
                            }
                            .then(
                                if (seleccion == l.prenda.id) {
                                    Modifier.border(2.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                                } else Modifier,
                            ),
                    ) {
                        // Sombra suave para que parezca puesta sobre la superficie
                        AsyncImage(
                            model = foto,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            alignment = alineacion,
                            colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxSize().offset(3.dp, 5.dp),
                        )
                        AsyncImage(
                            model = foto,
                            contentDescription = l.prenda.clave,
                            contentScale = ContentScale.Fit,
                            alignment = alineacion,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DibujoFondo(fondo: Fondo, modifier: Modifier = Modifier) {
    val imagen = ImageBitmap.imageResource(fondo.imagen)
    Canvas(modifier) { pintarFondo(fondo, imagen) }
}

/** Dibuja la textura del fondo recortada para llenar el lienzo (o su color base si no hay imagen). */
fun DrawScope.pintarFondo(fondo: Fondo, imagen: ImageBitmap?) {
    if (imagen == null) {
        drawRect(Color(fondo.colorBase))
        return
    }
    val escala = maxOf(size.width / imagen.width, size.height / imagen.height)
    val ancho = (size.width / escala).toInt().coerceIn(1, imagen.width)
    val alto = (size.height / escala).toInt().coerceIn(1, imagen.height)
    drawImage(
        imagen,
        srcOffset = IntOffset((imagen.width - ancho) / 2, (imagen.height - alto) / 2),
        srcSize = IntSize(ancho, alto),
        dstSize = IntSize(size.width.toInt(), size.height.toInt()),
        filterQuality = FilterQuality.Medium,
    )
}

/** Orden de capas para ordenar listas. */
fun indiceCapa(capa: String): Int = Opciones.capas.indexOf(capa).let { if (it < 0) 99 else it }
