package com.natsax.vestuario.ui.detalle

import com.natsax.vestuario.data.conMayuscula
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Outfit
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.Estrellas
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val formatoFecha = SimpleDateFormat("d MMM yyyy", Locale("es", "MX"))

@Composable
fun BitacoraPrenda(prenda: Prenda, closet: Closet, alAbrirOutfit: (Outfit) -> Unit) {
    val alcance = rememberCoroutineScope()
    val observaciones by remember(prenda.id) { closet.observaciones(prenda.id) }.collectAsStateWithLifecycle(emptyList())
    val outfits by closet.outfits.collectAsStateWithLifecycle(emptyList())
    var nota by remember(prenda.id) { mutableStateOf("") }
    var reparacion by remember(prenda.id, prenda.reparacionNota) { mutableStateOf(prenda.reparacionNota) }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Calificación
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Calificación", style = MaterialTheme.typography.titleSmall)
            Estrellas(prenda.calificacion, alCambiar = { n ->
                alcance.launch { closet.actualizar(prenda.copy(calificacion = n)) }
            })
        }
        HorizontalDivider()

        // Uso
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Uso", style = MaterialTheme.typography.titleSmall)
                Text(
                    when (prenda.vecesUsada) {
                        0 -> "Todavía no la registras como usada."
                        1 -> "Usada 1 vez, el ${formatoFecha.format(Date(prenda.ultimoUso))}."
                        else -> "Usada ${prenda.vecesUsada} veces. Última: ${formatoFecha.format(Date(prenda.ultimoUso))}."
                    },
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Button(onClick = { alcance.launch { closet.registrarUso(listOf(prenda)) } }) { Text("La usé hoy") }
        }
        HorizontalDivider()

        // Reparación
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Necesita reparación", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Switch(
                    checked = prenda.necesitaReparacion,
                    onCheckedChange = { si -> alcance.launch { closet.cambiarReparacion(prenda, si, reparacion) } },
                )
            }
            if (prenda.necesitaReparacion) {
                OutlinedTextField(
                    value = reparacion,
                    onValueChange = { reparacion = it.conMayuscula() },
                    label = { Text("¿Qué le falta? Botón, costura, tintorería…") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        enabled = reparacion.trim() != prenda.reparacionNota,
                        onClick = { alcance.launch { closet.cambiarReparacion(prenda, true, reparacion) } },
                    ) { Text("Guardar nota") }
                    Button(onClick = { alcance.launch { closet.cambiarReparacion(prenda, false, "") } }) {
                        Text("Ya está arreglada")
                    }
                }
            }
        }
        HorizontalDivider()

        // Observaciones
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Observaciones", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it.conMayuscula() },
                label = { Text("Por ejemplo: se arruga mucho") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                enabled = nota.isNotBlank(),
                onClick = {
                    val texto = nota
                    nota = ""
                    alcance.launch { closet.agregarObservacion(prenda.id, texto) }
                },
            ) { Text("Agregar nota") }
            observaciones.forEach { o ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                            Text(formatoFecha.format(Date(o.fecha)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(o.texto)
                        }
                        IconButton(onClick = { alcance.launch { closet.borrarObservacion(o.id) } }) {
                            Icon(Icons.Default.Delete, contentDescription = "Borrar nota")
                        }
                    }
                }
            }
        }
        HorizontalDivider()

        // Combinaciones favoritas
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Combinaciones", style = MaterialTheme.typography.titleSmall)
            val conEsta = outfits.filter { prenda.id in it.idsPrendas }
                .sortedWith(compareByDescending<Outfit> { it.favorito }.thenByDescending { it.estrellas })
            if (conEsta.isEmpty()) {
                Text("Todavía no está en ningún outfit guardado.", color = MaterialTheme.colorScheme.secondary)
            }
            conEsta.forEach { o ->
                Card(Modifier.fillMaxWidth().clickable { alAbrirOutfit(o) }) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (o.favorito) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorito", tint = Color(0xFFC8303A))
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(o.nombre, style = MaterialTheme.typography.titleSmall)
                            Text(o.estilo, color = MaterialTheme.colorScheme.secondary)
                        }
                        Estrellas(o.estrellas, tamano = 16.dp)
                    }
                }
            }
        }
    }
}
