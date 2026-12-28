package com.natsax.vestuario.ui.listas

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Compra
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.FondoCuadritos
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListasPantalla(
    closet: Closet,
    compras: List<Compra>,
    todas: List<Prenda>,
    alDarDeAlta: () -> Unit,
    alAbrirPrenda: (Long) -> Unit,
) {
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    var nueva by remember { mutableStateOf(false) }
    var ofrecerAlta by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Listas") }) },
        floatingActionButton = {
            if (pestana == 0) {
                ExtendedFloatingActionButton(
                    onClick = { nueva = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Agregar") },
                )
            }
        },
    ) { margen ->
        Column(Modifier.padding(margen).fillMaxSize()) {
            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Compras") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Limpieza") })
                Tab(selected = pestana == 2, onClick = { pestana = 2 }, text = { Text("Arreglos") })
            }
            if (pestana == 0) {
                Compras(
                    compras,
                    alMarcar = { c, si ->
                        alcance.launch { closet.marcarComprada(c, si) }
                        if (si) ofrecerAlta = true
                    },
                    alBorrar = { c -> alcance.launch { closet.borrarCompra(c.id) } },
                )
            } else if (pestana == 1) {
                Limpieza(todas, compras, closet, alAbrirPrenda)
            } else {
                Arreglos(todas, closet, alAbrirPrenda)
            }
        }
    }

    if (nueva) {
        var texto by remember { mutableStateOf("") }
        var nota by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { nueva = false },
            title = { Text("Agregar a compras") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(texto, { texto = it.conMayuscula() }, label = { Text("¿Qué te falta? Ej. blazer beige") }, singleLine = true)
                    OutlinedTextField(nota, { nota = it.conMayuscula() }, label = { Text("Nota (opcional): talla, precio máximo…") })
                }
            },
            confirmButton = {
                TextButton(enabled = texto.isNotBlank(), onClick = {
                    alcance.launch { closet.agregarCompra(texto, nota) }
                    nueva = false
                }) { Text("Agregar") }
            },
            dismissButton = { TextButton(onClick = { nueva = false }) { Text("Cancelar") } },
        )
    }
    if (ofrecerAlta) {
        AlertDialog(
            onDismissRequest = { ofrecerAlta = false },
            title = { Text("¡Comprada!") },
            text = { Text("¿Quieres darla de alta en tu clóset tomándole sus fotos?") },
            confirmButton = { TextButton(onClick = { ofrecerAlta = false; alDarDeAlta() }) { Text("Sí, ahora") } },
            dismissButton = { TextButton(onClick = { ofrecerAlta = false }) { Text("Después") } },
        )
    }
}

@Composable
private fun Compras(compras: List<Compra>, alMarcar: (Compra, Boolean) -> Unit, alBorrar: (Compra) -> Unit) {
    if (compras.isEmpty()) {
        Text(
            "Tu lista de compras está vacía. Toca “Agregar” para anotar lo que te falta.",
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(compras, key = { it.id }) { c ->
            Card(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = c.comprada, onCheckedChange = { alMarcar(c, it) })
                    Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
                        Text(
                            c.texto,
                            style = MaterialTheme.typography.titleSmall,
                            textDecoration = if (c.comprada) TextDecoration.LineThrough else null,
                        )
                        if (c.nota.isNotBlank()) Text(c.nota)
                        Text(c.origen, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = { alBorrar(c) }) { Icon(Icons.Default.Delete, "Borrar") }
                }
            }
        }
    }
}

@Composable
private fun Limpieza(todas: List<Prenda>, compras: List<Compra>, closet: Closet, alAbrirPrenda: (Long) -> Unit) {
    val alcance = rememberCoroutineScope()
    val enLimpieza = todas.filter { it.estado == Prenda.ESTADO_LIMPIEZA }
    val salieron = todas.filter { it.estado in Prenda.salidas }
    var verHistorial by rememberSaveable { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text(
                if (enLimpieza.isEmpty()) "No hay prendas en Limpieza. Puedes mandar una desde su ficha o desde el aviso de prendas olvidadas."
                else "Prendas que vas a sacar en tu próxima limpieza. No aparecen en el clóset ni en el sorteo.",
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        items(enLimpieza, key = { it.id }) { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { alAbrirPrenda(p.id) }) {
                        Miniatura(p)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(p.clave, style = MaterialTheme.typography.titleSmall)
                            Text("${p.tipo} · ${p.color}", color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Prenda.salidas.forEach { destino ->
                            OutlinedButton(onClick = { alcance.launch { closet.darSalida(p, destino) } }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                                Text(destino)
                            }
                        }
                    }
                    val origen = "Reemplazo de ${p.clave}"
                    val yaEnCompras = compras.any { it.origen == origen && !it.comprada }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (yaEnCompras) {
                            Text("✓ Ya está en Compras para reemplazarla", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        } else {
                            Button(onClick = {
                                alcance.launch { closet.agregarCompra("${p.tipo} ${p.color.lowercase()}", "Para reemplazar ${p.clave}", origen) }
                            }) { Text("Resurtir o reemplazar") }
                        }
                        TextButton(onClick = { alcance.launch { closet.regresarAlCloset(p) } }) { Text("Regresar al clóset") }
                    }
                }
            }
        }
        if (salieron.isNotEmpty()) {
            item {
                TextButton(onClick = { verHistorial = !verHistorial }) {
                    Text(if (verHistorial) "Ocultar historial" else "Ver historial (${salieron.size} prendas que ya salieron)")
                }
            }
            if (verHistorial) {
                items(salieron, key = { it.id }) { p ->
                    Row(Modifier.fillMaxWidth().clickable { alAbrirPrenda(p.id) }, verticalAlignment = Alignment.CenterVertically) {
                        Miniatura(p)
                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                            Text(p.clave, style = MaterialTheme.typography.titleSmall)
                            Text(p.estado, color = MaterialTheme.colorScheme.secondary)
                        }
                        TextButton(onClick = { alcance.launch { closet.regresarAlCloset(p) } }) { Text("Regresar") }
                    }
                }
            }
        }
    }
}

/** Prendas que necesitan reparación o están en la tintorería. */
@Composable
private fun Arreglos(todas: List<Prenda>, closet: Closet, alAbrirPrenda: (Long) -> Unit) {
    val alcance = rememberCoroutineScope()
    val pendientes = todas.filter { it.activa && (it.necesitaReparacion || it.enTintoreria) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Text(
                if (pendientes.isEmpty()) "Nada pendiente. Marca una prenda desde su ficha con “Necesita reparación” o “En tintorería”."
                else "Prendas por arreglar o en la tintorería. No salen en el sorteo ni en las sugerencias hasta que regresen.",
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        items(pendientes, key = { it.id }) { p ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { alAbrirPrenda(p.id) }) {
                        Miniatura(p)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(p.clave, style = MaterialTheme.typography.titleSmall)
                            Text("${p.tipo} · ${p.color}", color = MaterialTheme.colorScheme.secondary)
                            if (p.necesitaReparacion) {
                                Text(
                                    "Reparar" + if (p.reparacionNota.isNotBlank()) ": ${p.reparacionNota}" else "",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (p.enTintoreria) Text("En tintorería", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (p.necesitaReparacion) {
                            OutlinedButton(onClick = { alcance.launch { closet.cambiarReparacion(p, false, "") } }) { Text("Ya está reparada") }
                        }
                        if (p.enTintoreria) {
                            OutlinedButton(onClick = { alcance.launch { closet.regresarAlCloset(p) } }) { Text("Ya regresó") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Miniatura(p: Prenda) {
    FondoCuadritos(Modifier.size(56.dp).aspectRatio(0.8f)) {
        AsyncImage(File(p.fotoFrente), p.clave, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(2.dp))
    }
}
