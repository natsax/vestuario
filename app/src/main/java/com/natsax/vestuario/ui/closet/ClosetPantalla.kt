package com.natsax.vestuario.ui.closet

import com.natsax.vestuario.data.conMayuscula
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Etiquetas
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.ui.comun.FilaGrupo
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.width
import com.natsax.vestuario.data.Prenda
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.SuggestionChip
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.natsax.vestuario.ui.comun.FondoCuadritos
import com.natsax.vestuario.ui.comun.MuestraColor
import com.natsax.vestuario.ui.comun.Proximamente
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosetPantalla(
    todas: List<Prenda>,
    alAgregar: () -> Unit,
    alAbrir: (Long) -> Unit,
    alAjustes: () -> Unit,
) {
    // Las prendas en Limpieza o que ya salieron se ven en Listas › Limpieza
    val prendas = todas.filter { it.activa }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var consulta by rememberSaveable { mutableStateOf("") }
    // Categoría tocada: sus prendas se muestran desglosadas por tipo
    var categoria by rememberSaveable { mutableStateOf<String?>(null) }
    val teclado = LocalSoftwareKeyboardController.current
    val vocabulario = remember(prendas) { Etiquetas.vocabulario(prendas) }
    val predicciones = remember(busqueda, vocabulario) { Etiquetas.predecir(busqueda, vocabulario) }
    // El texto que falta, en gris dentro de la línea (como autocompletar)
    val fantasma = predicciones.firstOrNull()?.let { p ->
        if (p.length > busqueda.length && Etiquetas.normalizar(p.take(busqueda.length)) == Etiquetas.normalizar(busqueda))
            p.drop(busqueda.length) else null
    }
    fun buscar(texto: String = busqueda) { busqueda = texto; consulta = texto; teclado?.hide() }

    val visibles = Etiquetas.buscar(prendas, consulta)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi clóset") },
                actions = {
                    IconButton(onClick = alAjustes) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = alAgregar,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar prenda") },
            )
        },
    ) { margen ->
        if (prendas.isEmpty()) {
            Column(Modifier.padding(margen)) {
                Proximamente(
                    Icons.Default.Checkroom,
                    "Tu clóset está vacío",
                    "Toca “Agregar prenda” para tomar la foto del frente y de la espalda de tu primera prenda.",
                )
            }
            return@Scaffold
        }

        Column(Modifier.padding(margen).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it.conMayuscula(); if (it.isBlank()) consulta = "" },
                trailingIcon = {
                    // La lupa acepta lo que se ve en gris y busca
                    IconButton(onClick = { buscar(busqueda + (fantasma ?: "")) }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar")
                    }
                },
                visualTransformation = TextoFantasma(fantasma, MaterialTheme.colorScheme.outline),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { buscar(busqueda + (fantasma ?: "")) }),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (predicciones.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(predicciones) { p ->
                        SuggestionChip(onClick = { buscar(p) }, label = { Text(p) })
                    }
                }
            }
            // Botones de categoría: tocar uno la desglosa por tipo; tocarlo otra vez vuelve a la vista normal
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(CATEGORIAS) { c ->
                    FilterChip(
                        selected = categoria == c,
                        onClick = { categoria = if (categoria == c) null else c },
                        label = { Text(c) },
                    )
                }
            }
            Text(
                "${visibles.size} de ${prendas.size} prendas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            val porCategoria = visibles.groupBy { Opciones.categoriaDe(it.capa) }
            LazyColumn(contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)) {
                val cat = categoria
                if (cat == null) {
                    CATEGORIAS.forEach { c ->
                        val lista = porCategoria[c].orEmpty()
                        if (lista.isNotEmpty()) item(key = c) {
                            FilaGrupo(c, lista, llave = { it.id }) { prenda -> TarjetaPrenda(prenda) { alAbrir(prenda.id) } }
                        }
                    }
                } else {
                    // Desglose: una fila por tipo (lentes, bolsos, aretes…), los que más tienes primero
                    porCategoria[cat].orEmpty().groupBy { it.tipo }.entries
                        .sortedWith(compareByDescending<Map.Entry<String, List<Prenda>>> { it.value.size }.thenBy { it.key })
                        .forEach { (tipo, lista) ->
                            item(key = "tipo-$tipo") {
                                FilaGrupo(tipo, lista, llave = { it.id }) { prenda -> TarjetaPrenda(prenda) { alAbrir(prenda.id) } }
                            }
                        }
                    if (porCategoria[cat].isNullOrEmpty()) item {
                        Text(
                            "No hay prendas en $cat.",
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

private val CATEGORIAS = listOf("Tops", "Bottoms", "Zapatos", "Accesorios")

@Composable
private fun TarjetaPrenda(prenda: Prenda, alTocar: () -> Unit) {
    Column(Modifier.width(96.dp).clickable(onClick = alTocar)) {
        FondoCuadritos(Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(10.dp))) {
            AsyncImage(
                model = File(prenda.fotoFrente),
                contentDescription = prenda.clave,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MuestraColor(prenda.color)
            Text(prenda.clave, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
        if (prenda.necesitaReparacion) Text("reparar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        if (prenda.enTintoreria) Text("tintorería", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
    }
}

/** Muestra en gris, después del cursor, el resto de la palabra predicha. */
private class TextoFantasma(private val resto: String?, private val color: Color) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (resto.isNullOrEmpty()) return TransformedText(text, OffsetMapping.Identity)
        val largo = text.length
        val nuevo = buildAnnotatedString {
            append(text)
            withStyle(SpanStyle(color = color)) { append(resto) }
        }
        return TransformedText(nuevo, object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = offset
            override fun transformedToOriginal(offset: Int) = offset.coerceAtMost(largo)
        })
    }

    override fun equals(other: Any?) = other is TextoFantasma && other.resto == resto && other.color == color
    override fun hashCode() = resto.hashCode() * 31 + color.hashCode()
}
