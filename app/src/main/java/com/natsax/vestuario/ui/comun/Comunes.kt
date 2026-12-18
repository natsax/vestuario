package com.natsax.vestuario.ui.comun

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Opciones

/** Pantalla de las pestañas que llegan en pasos siguientes. */
@Composable
fun Proximamente(icono: ImageVector, titulo: String, texto: String) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icono, contentDescription = null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
        Text(titulo, style = MaterialTheme.typography.headlineSmall)
        Text(texto, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.secondary)
    }
}

/** Fondo de cuadritos suaves para que se note lo que quedó sin fondo. */
@Composable
fun FondoCuadritos(modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val lado = 12.dp.toPx()
            val claro = Color(0xFFF7F2EE)
            val oscuro = Color(0xFFEDE5DF)
            drawRect(claro)
            var y = 0f
            var fila = 0
            while (y < size.height) {
                var x = if (fila % 2 == 0) 0f else lado
                while (x < size.width) {
                    drawRect(oscuro, Offset(x, y), Size(lado, lado))
                    x += lado * 2
                }
                y += lado
                fila++
            }
        }
        contenido()
    }
}

/** Colores disponibles (de fábrica y propios) para dibujar las muestras. */
val LocalColores = staticCompositionLocalOf { Opciones.colores }

/** Circulito con el color de la prenda. */
@Composable
fun MuestraColor(nombre: String, modifier: Modifier = Modifier) {
    val argb = LocalColores.current.firstOrNull { it.nombre == nombre }?.argb ?: 0L
    MuestraArgb(argb, modifier)
}

/** Circulito de un color; argb 0 dibuja un multicolor. */
@Composable
fun MuestraArgb(argb: Long, modifier: Modifier = Modifier) {
    val base = modifier.size(18.dp).clip(CircleShape)
        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
    if (argb == 0L) {
        // Estampado: un circulito de colores
        Canvas(base) {
            val colores = listOf(Color(0xFFC8303A), Color(0xFFF2D04B), Color(0xFF3F7DD1), Color(0xFF4C8C4A))
            colores.forEachIndexed { i, c ->
                drawArc(c, startAngle = i * 90f, sweepAngle = 90f, useCenter = true)
            }
        }
    } else {
        Box(base.background(Color(argb)))
    }
}

/** Fila de 5 estrellas. Si [alCambiar] es null solo se muestra. Tocar la misma estrella la quita. */
@Composable
fun Estrellas(valor: Int, alCambiar: ((Int) -> Unit)? = null, tamano: androidx.compose.ui.unit.Dp = 32.dp) {
    androidx.compose.foundation.layout.Row {
        for (i in 1..5) {
            val llena = i <= valor
            val icono = if (llena) androidx.compose.material.icons.Icons.Filled.Star
            else androidx.compose.material.icons.Icons.Outlined.StarOutline
            val mod = if (alCambiar != null) {
                Modifier.size(tamano + 8.dp).clip(CircleShape)
                    .clickable { alCambiar(if (valor == i) 0 else i) }
                    .padding(4.dp)
            } else Modifier.size(tamano)
            Icon(
                icono,
                contentDescription = "$i estrellas",
                tint = if (llena) Color(0xFFE0A526) else MaterialTheme.colorScheme.outline,
                modifier = mod,
            )
        }
    }
}
