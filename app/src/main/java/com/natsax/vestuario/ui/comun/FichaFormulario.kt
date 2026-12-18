package com.natsax.vestuario.ui.comun

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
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
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.TipoPrenda

/** Lo que llena la usuaria en la ficha. */
data class FichaDatos(
    val tipo: TipoPrenda? = null,
    val color: String? = null,
    val climas: Set<String> = emptySet(),
    val etiquetas: List<String> = listOf("", "", ""),
) {
    val completa: Boolean get() = tipo != null && color != null && climas.isNotEmpty()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FichaFormulario(
    datos: FichaDatos,
    onCambio: (FichaDatos) -> Unit,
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

        Seccion("Tipo") {
            TipoPrenda.entries.forEach { tipo ->
                FilterChip(
                    selected = datos.tipo == tipo,
                    onClick = { if (tipoEditable) onCambio(datos.copy(tipo = tipo)) },
                    enabled = tipoEditable || datos.tipo == tipo,
                    label = { Text(tipo.nombre) },
                )
            }
        }

        Seccion("Color") {
            Opciones.colores.forEach { (nombre, _) ->
                FilterChip(
                    selected = datos.color == nombre,
                    onClick = { onCambio(datos.copy(color = nombre)) },
                    label = { Text(nombre) },
                    leadingIcon = { MuestraColor(nombre) },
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
