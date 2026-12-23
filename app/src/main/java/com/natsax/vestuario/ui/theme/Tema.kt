package com.natsax.vestuario.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.natsax.vestuario.R

/** Paleta "poudre rosé" que eligió Laura. */
object PoudreRose {
    val vino = Color(0xFF7A3B4B)
    val grisPerla = Color(0xFFBEBEBF)
    val rosaEmpolvado = Color(0xFFE6B7C6)
    val arena = Color(0xFFE7DDCF)
    val malva = Color(0xFFC3A6B1)
    val papel = Color(0xFFF8F4EF)
    val tinta = Color(0xFF3A2A30)
}

private val Colores = lightColorScheme(
    primary = PoudreRose.vino,
    onPrimary = Color.White,
    primaryContainer = PoudreRose.rosaEmpolvado,
    onPrimaryContainer = Color(0xFF3D1E27),
    secondary = Color(0xFF7D6470),
    onSecondary = Color.White,
    secondaryContainer = PoudreRose.malva,
    onSecondaryContainer = Color(0xFF2F1F26),
    tertiary = Color(0xFF6E6E70),
    onTertiary = Color.White,
    tertiaryContainer = PoudreRose.grisPerla,
    onTertiaryContainer = Color(0xFF2A2A2B),
    background = PoudreRose.papel,
    onBackground = PoudreRose.tinta,
    surface = PoudreRose.papel,
    onSurface = PoudreRose.tinta,
    surfaceVariant = PoudreRose.arena,
    onSurfaceVariant = Color(0xFF5E4E54),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAF6F2),
    surfaceContainer = Color(0xFFF2EBE3),
    surfaceContainerHigh = Color(0xFFF0E8DF),
    surfaceContainerHighest = Color(0xFFEDE4D9),
    outline = Color(0xFFA89399),
    outlineVariant = Color(0xFFDCCFC6),
)

/** Serif fina y elegante para títulos (Cormorant Garamond, OFL). */
val LetraTitulos = FontFamily(
    Font(R.font.cormorant_medium, FontWeight.Medium),
    Font(R.font.cormorant_semibold, FontWeight.SemiBold),
)

/** Sans limpia para el texto (Montserrat, OFL). */
val LetraTexto = FontFamily(
    Font(R.font.montserrat_regular, FontWeight.Normal),
    Font(R.font.montserrat_medium, FontWeight.Medium),
)

private val base = Typography()

private fun TextStyle.titulo(peso: FontWeight = FontWeight.Medium, extra: Float = 1.15f) =
    copy(fontFamily = LetraTitulos, fontWeight = peso, fontSize = fontSize * extra, lineHeight = lineHeight * extra)

private fun TextStyle.texto(peso: FontWeight = FontWeight.Normal) = copy(fontFamily = LetraTexto, fontWeight = peso)

private val Letras = Typography(
    displayLarge = base.displayLarge.titulo(), displayMedium = base.displayMedium.titulo(), displaySmall = base.displaySmall.titulo(),
    headlineLarge = base.headlineLarge.titulo(), headlineMedium = base.headlineMedium.titulo(), headlineSmall = base.headlineSmall.titulo(),
    titleLarge = base.titleLarge.titulo(FontWeight.SemiBold, 1.2f),
    titleMedium = base.titleMedium.titulo(FontWeight.SemiBold, 1.2f),
    titleSmall = base.titleSmall.titulo(FontWeight.SemiBold, 1.2f),
    bodyLarge = base.bodyLarge.texto(), bodyMedium = base.bodyMedium.texto(), bodySmall = base.bodySmall.texto(),
    labelLarge = base.labelLarge.texto(FontWeight.Medium).copy(letterSpacing = 0.06.em),
    labelMedium = base.labelMedium.texto(FontWeight.Medium).copy(letterSpacing = 0.06.em),
    labelSmall = base.labelSmall.texto(FontWeight.Medium).copy(letterSpacing = 0.06.em),
)

@Composable
fun VestuarioTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, typography = Letras, content = contenido)
}
