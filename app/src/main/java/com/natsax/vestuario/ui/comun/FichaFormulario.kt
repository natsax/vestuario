package com.natsax.vestuario.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.ColorPrenda
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.Tipo

/** Lo que llena la usuaria en la ficha. */
data class FichaDatos(
    val tipo: Tipo? = null,
    val color: String? = null,
    val climas: Set<String> = emptySet(),
    val etiquetas: List<String> = listOf("", "", ""),
    val ajuste: Int = 0,
    val comodidad: Int = 0,
) {
    val completa: Boolean get() = tipo != null && color != null && climas.isNotEmpty()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FichaFormulario(
    datos: FichaDatos,
    onCambio: (FichaDatos) -> Unit,
    tipos: List<Tipo>,
    colores: List<ColorPrenda>,
    etiquetasUsadas: List<String>,
    clave: String?,
    tipoEditable: Boolean = true,
) {
    var campoActivo by remember { mutableIntStateOf(-1) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Clave", style = MaterialTheme.typography.labelLarge)
            Text(
                clave ?: "Se crea al elegir el tipo",
                style = MaterialTheme.typography.titleLarge,
                color = if (clave != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            )
        }

        SelectorTipo(datos.tipo, tipos, tipoEditable) { onCambio(datos.copy(tipo = it)) }

        Seccion("Color") {
            colores.forEach { c ->
                FilterChip(
                    selected = datos.color == c.nombre,
                    onClick = { onCambio(datos.copy(color = c.nombre)) },
                    label = { Text(c.nombre) },
                    leadingIcon = { MuestraArgb(c.argb) },
                )
            }
        }

        Seccion("Clima (puedes elegir varios)") {
            Opciones.climas.forEach { clima ->
                val elegido = clima in datos.climas
                FilterChip(
                    selected = elegido,
                    onClick = {
                        onCambio(datos.copy(climas = if (elegido) datos.climas - clima else datos.climas + clima))
                    },
                    label = { Text(clima) },
                    leadingIcon = if (elegido) {
                        { Icon(Icons.Default.Check, contentDescription = null) }
                    } else null,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Ajuste (qué tan bien te queda)", style = MaterialTheme.typography.labelLarge)
            Estrellas(datos.ajuste, alCambiar = { onCambio(datos.copy(ajuste = it)) })
            Text("Comodidad", style = MaterialTheme.typography.labelLarge)
            Estrellas(datos.comodidad, alCambiar = { onCambio(datos.copy(comodidad = it)) })
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("3 palabras clave", style = MaterialTheme.typography.labelLarge)
            datos.etiquetas.forEachIndexed { i, texto ->
                OutlinedTextField(
                    value = texto,
                    onValueChange = { nuevo ->
                        val lista = datos.etiquetas.toMutableList().also { it[i] = nuevo.replace(",", "") }
                        onCambio(datos.copy(etiquetas = lista))
                    },
                    label = { Text("Palabra ${i + 1}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.isFocused) campoActivo = i },
                )
                if (campoActivo == i) {
                    val escrito = texto.trim().lowercase()
                    val usadas = datos.etiquetas.map { it.trim().lowercase() }
                    val sugerencias = etiquetasUsadas
                        .filter { it.lowercase() !in usadas && it.lowercase().startsWith(escrito) }
                        .take(8)
                    if (sugerencias.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sugerencias.forEach { s ->
                                AssistChip(
                                    onClick = {
                                        val lista = datos.etiquetas.toMutableList().also { it[i] = s }
                                        onCambio(datos.copy(etiquetas = lista))
                                    },
                                    label = { Text(s) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Seccion(titulo: String, chips: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titulo, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
    }
}

/** Los cuatro menús de tipo: cada uno junta varias capas y se divide en subgrupos. */
private class Menu(val titulo: String, val capas: List<String>)

private val menus = listOf(
    Menu("Tops", listOf("Arriba", "Encima", "Cuerpo completo")),
    Menu("Bottoms", listOf("Abajo")),
    Menu("Zapatos", listOf("Pies")),
    Menu("Accesorios", listOf("Accesorio")),
)

private val subtitulosCapa = mapOf(
    "Arriba" to "Blusas, playeras y suéteres",
    "Encima" to "Abrigos y chamarras",
    "Cuerpo completo" to "Vestidos y enterizos",
)

/** Tipo de prenda en cuatro menús desplegables: Tops, Bottoms, Zapatos y Accesorios. */
@Composable
private fun SelectorTipo(elegido: Tipo?, tipos: List<Tipo>, editable: Boolean, alElegir: (Tipo) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tipo", style = MaterialTheme.typography.labelLarge)
        if (editable) {
            menus.chunked(2).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    fila.forEach { m ->
                        MenuTipo(m, elegido, tipos.filter { it.capa in m.capas }, alElegir, Modifier.weight(1f))
                    }
                }
            }
        } else {
            Text(elegido?.nombre ?: "", style = MaterialTheme.typography.titleMedium)
            Text(
                "El tipo no se cambia porque de él sale la clave.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuTipo(menu: Menu, elegido: Tipo?, tipos: List<Tipo>, alElegir: (Tipo) -> Unit, modifier: Modifier) {
    var abierto by remember { mutableStateOf(false) }
    val deEste = elegido?.takeIf { e -> tipos.any { it.nombre == e.nombre } }
    ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }, modifier = modifier) {
        OutlinedTextField(
            value = deEste?.nombre ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(menu.titulo) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierto) },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            // Subgrupos: por capa en Tops, por subgrupo en Accesorios
            val grupos: List<Pair<String, List<Tipo>>> = if (menu.capas.size > 1) {
                menu.capas.map { c -> (subtitulosCapa[c] ?: c) to tipos.filter { it.capa == c } }
            } else {
                tipos.groupBy { it.subgrupo.ifEmpty { if (it.propio) "Agregados por ti" else "" } }.toList()
            }
            grupos.filter { it.second.isNotEmpty() }.forEach { (titulo, lista) ->
                if (titulo.isNotEmpty() && grupos.size > 1) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
                    )
                }
                lista.forEach { t ->
                    DropdownMenuItem(
                        text = { Text(t.nombre) },
                        trailingIcon = if (t.nombre == elegido?.nombre) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null,
                        onClick = { alElegir(t); abierto = false },
                    )
                }
            }
        }
    }
}
