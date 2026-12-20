package com.natsax.vestuario.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.natsax.vestuario.R

/** Paleta pastel que eligió Laura: rosa, lila, celeste, verde, amarillo y durazno. */
object Pastel {
    val rosa = Color(0xFFFADADD)
    val lila = Color(0xFFE9E4FF)
    val celeste = Color(0xFFD6F0FF)
    val verde = Color(0xFFE4F5E1)
    val amarillo = Color(0xFFFFF5CC)
    val durazno = Color(0xFFFFE2D6)
    val papel = Color(0xFFFBF7F0)
    val tinta = Color(0xFF4A3630)
}

private val Colores = lightColorScheme(
    primary = Color(0xFFA8566A),
    onPrimary = Color.White,
    primaryContainer = Pastel.rosa,
    onPrimaryContainer = Pastel.tinta,
    secondary = Color(0xFF6E5F96),
    onSecondary = Color.White,
    secondaryContainer = Pastel.lila,
    onSecondaryContainer = Pastel.tinta,
    tertiary = Color(0xFF3F7396),
    tertiaryContainer = Pastel.celeste,
    onTertiaryContainer = Pastel.tinta,
    background = Pastel.papel,
    onBackground = Pastel.tinta,
    surface = Pastel.papel,
    onSurface = Pastel.tinta,
    surfaceVariant = Pastel.durazno,
    onSurfaceVariant = Color(0xFF6B524A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDF9F2),
    surfaceContainer = Color(0xFFFFF0EA),
    surfaceContainerHigh = Color(0xFFFFF8E0),
    surfaceContainerHighest = Pastel.amarillo,
    outline = Color(0xFFB8A59A),
    outlineVariant = Color(0xFFE6D9CF),
)

/** Letra a mano (Patrick Hand, licencia libre OFL). */
val LetraAMano = FontFamily(Font(R.font.patrick_hand))

private val base = Typography()

private fun TextStyle.aMano(extra: Float = 1.12f) =
    copy(fontFamily = LetraAMano, fontSize = fontSize * extra, lineHeight = lineHeight * extra)

private val Letras = Typography(
    displayLarge = base.displayLarge.aMano(), displayMedium = base.displayMedium.aMano(), displaySmall = base.displaySmall.aMano(),
    headlineLarge = base.headlineLarge.aMano(), headlineMedium = base.headlineMedium.aMano(), headlineSmall = base.headlineSmall.aMano(),
    titleLarge = base.titleLarge.aMano(1.18f), titleMedium = base.titleMedium.aMano(), titleSmall = base.titleSmall.aMano(),
    bodyLarge = base.bodyLarge.aMano(), bodyMedium = base.bodyMedium.aMano(), bodySmall = base.bodySmall.aMano(),
    labelLarge = base.labelLarge.aMano(), labelMedium = base.labelMedium.aMano(), labelSmall = base.labelSmall.aMano(1.15f),
)

@Composable
fun VestuarioTema(contenido: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colores, typography = Letras, content = contenido)
}
