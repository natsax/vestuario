package com.natsax.vestuario.ui.detalle

import com.natsax.vestuario.data.conMayuscula
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.data.Tipo
import com.natsax.vestuario.ui.comun.FichaDatos
import com.natsax.vestuario.ui.comun.FichaFormulario
import com.natsax.vestuario.ui.comun.FondoCuadritos
import com.natsax.vestuario.ui.comun.MuestraColor
import com.natsax.vestuario.ui.comun.Estrellas
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natsax.vestuario.ui.comun.Proximamente
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePantalla(
    prenda: Prenda?,
    closet: Closet,
    alVolver: () -> Unit,
    alAbrirOutfit: (com.natsax.vestuario.data.Outfit) -> Unit,
    alSugerir: (Long) -> Unit,
) {
    var verEspalda by rememberSaveable { mutableStateOf(false) }
    var pestana by rememberSaveable { mutableIntStateOf(0) }
    var editando by rememberSaveable { mutableStateOf(false) }
    var confirmarBorrar by remember { mutableStateOf(false) }
    val alcance = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(prenda?.clave ?: "") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    if (prenda != null && !editando) {
                        IconButton(onClick = { editando = true; pestana = 0 }) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar ficha")
                        }
                        IconButton(onClick = { confirmarBorrar = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar prenda")
                        }
                    }
                },
            )
        },
    ) { margen ->
        if (prenda == null) return@Scaffold
        Column(Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState())) {
            FondoCuadritos(Modifier.fillMaxWidth().aspectRatio(1f)) {
                AsyncImage(
                    model = File(if (verEspalda) prenda.fotoEspalda else prenda.fotoFrente),
                    contentDescription = if (verEspalda) "Espalda" else "Frente",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                OutlinedButton(onClick = { verEspalda = !verEspalda }) {
                    Icon(Icons.Default.Flip, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (verEspalda) "Ver frente" else "Ver espalda")
                }
            }

            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Ficha") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Bitácora") })
            }

            if (pestana == 0) {
                if (editando) {
                    EditarFicha(prenda, closet) { cambiada ->
                        if (cambiada != null) alcance.launch { closet.actualizar(cambiada) }
                        editando = false
                    }
                } else {
                    if (prenda.activa) {
                        Button(
                            onClick = { alSugerir(prenda.id) },
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Sugerir outfits con esta prenda")
                        }
                        Cuidados(prenda, closet)
                    }
                    VerFicha(prenda)
                    Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (prenda.activa) {
                            OutlinedButton(onClick = { alcance.launch { closet.mandarALimpieza(prenda) } }) { Text("Mandar a Limpieza") }
                        } else {
                            OutlinedButton(onClick = { alcance.launch { closet.regresarAlCloset(prenda) } }) { Text("Regresar al clóset") }
                        }
                    }
                    Spacer(Modifier.size(24.dp))
                }
            } else {
                BitacoraPrenda(prenda, closet, alAbrirOutfit)
            }
        }
    }

    if (confirmarBorrar && prenda != null) {
        AlertDialog(
            onDismissRequest = { confirmarBorrar = false },
            title = { Text("¿Eliminar ${prenda.clave}?") },
            text = { Text("Se borran sus fotos y su ficha del teléfono. Esto no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrar = false
                    alcance.launch {
                        closet.borrar(prenda)
                        alVolver()
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrar = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun VerFicha(prenda: Prenda) {
    val fecha = SimpleDateFormat("d MMM yyyy", Locale("es", "MX")).format(Date(prenda.fechaRegistro))
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Dato("Clave", prenda.clave)
        Dato("Tipo", prenda.tipo)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Color", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(140.dp))
            MuestraColor(prenda.color)
            Spacer(Modifier.size(8.dp))
            Text(prenda.color)
        }
        Dato("Clima", prenda.listaClimas.joinToString(", "))
        Dato("Etiquetas", prenda.listaEtiquetas.joinToString(", ").ifEmpty { "—" })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ajuste", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(140.dp))
            if (prenda.ajuste > 0) Estrellas(prenda.ajuste, tamano = 20.dp) else Text("Sin calificar")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Comodidad", style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(140.dp))
            if (prenda.comodidad > 0) Estrellas(prenda.comodidad, tamano = 20.dp) else Text("Sin calificar")
        }
        HorizontalDivider()
        Dato("Registrada", fecha)
        Dato("Capa en el maniquí", prenda.capa)
        Dato("Estado", prenda.estado)
    }
}

@Composable
private fun Dato(nombre: String, valor: String) {
    Row {
        Text(nombre, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(140.dp))
        Text(valor)
    }
}

@Composable
private fun EditarFicha(prenda: Prenda, closet: Closet, alTerminar: (Prenda?) -> Unit) {
    val colores by closet.colores.collectAsStateWithLifecycle(emptyList())
    var datos by remember(prenda.id) {
        mutableStateOf(
            FichaDatos(
                tipo = Tipo(prenda.tipo, prenda.clave.substringBefore('-'), prenda.capa),
                ajuste = prenda.ajuste,
                comodidad = prenda.comodidad,
                color = prenda.color,
                climas = prenda.listaClimas.toSet(),
                etiquetas = (prenda.listaEtiquetas + listOf("", "", "")).take(3),
            ),
        )
    }
    var usadas by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) { usadas = closet.etiquetasUsadas() }

    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FichaFormulario(
            datos = datos,
            onCambio = { datos = it },
            tipos = listOfNotNull(datos.tipo),
            colores = colores,
            etiquetasUsadas = usadas,
            clave = prenda.clave,
            tipoEditable = false,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { alTerminar(null) }, modifier = Modifier.weight(1f)) { Text("Cancelar") }
            Button(
                enabled = datos.completa,
                onClick = {
                    alTerminar(
                        prenda.copy(
                            color = datos.color ?: prenda.color,
                            climas = datos.climas.joinToString(","),
                            etiquetas = datos.etiquetas.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(","),
                            ajuste = datos.ajuste,
                            comodidad = datos.comodidad,
                        ),
                    )
                },
                modifier = Modifier.weight(1f),
            ) { Text("Guardar") }
        }
    }
}

/** Reparación y tintorería, a la vista en la ficha. */
@Composable
private fun Cuidados(prenda: Prenda, closet: Closet) {
    val alcance = rememberCoroutineScope()
    var pedirNota by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Cuidados", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = prenda.necesitaReparacion,
                onClick = {
                    if (prenda.necesitaReparacion) alcance.launch { closet.cambiarReparacion(prenda, false, "") } else pedirNota = true
                },
                label = { Text("Necesita reparación") },
                leadingIcon = { Icon(Icons.Default.Build, contentDescription = null, Modifier.size(18.dp)) },
            )
            FilterChip(
                selected = prenda.enTintoreria,
                onClick = {
                    alcance.launch { if (prenda.enTintoreria) closet.regresarAlCloset(prenda) else closet.mandarATintoreria(prenda) }
                },
                label = { Text("En tintorería") },
                leadingIcon = { Icon(Icons.Default.LocalLaundryService, contentDescription = null, Modifier.size(18.dp)) },
            )
        }
        if (prenda.necesitaReparacion && prenda.reparacionNota.isNotBlank()) {
            Text("Qué arreglar: ${prenda.reparacionNota}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        if (prenda.necesitaReparacion || prenda.enTintoreria) {
            Text(
                "No aparece en el sorteo ni en las sugerencias hasta que regrese. La ves en Listas › Arreglos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
    if (pedirNota) {
        var nota by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pedirNota = false },
            title = { Text("¿Qué hay que arreglar?") },
            text = { OutlinedTextField(nota, { nota = it.conMayuscula() }, label = { Text("Ej. botón suelto, bastilla (opcional)") }) },
            confirmButton = {
                TextButton(onClick = {
                    alcance.launch { closet.cambiarReparacion(prenda, true, nota) }
                    pedirNota = false
                }) { Text("Listo") }
            },
            dismissButton = { TextButton(onClick = { pedirNota = false }) { Text("Cancelar") } },
        )
    }
}
