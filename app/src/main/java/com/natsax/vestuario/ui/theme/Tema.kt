package com.natsax.vestuario.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colores = lightColorScheme(
    primary = Color(0xFF7A4E3D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3DED4),
    onPrimaryContainer = Color(0xFF3A2016),
    secondary = Color(0xFF6E6259),
    secondaryContainer = Color(0xFFEDE3DC),
    background = Color(0xFFFBF7F4),
    surface = Color(0xFFFBF7F4),
    surfaceVariant = Color(0xFFF1EAE5),
)

@Composable
fun VestuarioTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, content = contenido)
}
