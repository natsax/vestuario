package com.natsax.vestuario.ui.biblioteca

import com.natsax.vestuario.data.conMayuscula
import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Coincidencias
import com.natsax.vestuario.data.Compra
import com.natsax.vestuario.data.Forma
import com.natsax.vestuario.data.Inspiracion
import com.natsax.vestuario.data.Nivel
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.PiezaBasica
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.data.Tipo
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.comun.MuestraArgb
import com.natsax.vestuario.ui.comun.MuestraColor
import com.natsax.vestuario.ui.listas.Miniatura
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Copia la foto elegida a la carpeta de la app, para que no dependa de la galería. */
suspend fun copiarFotoInspiracion(context: Context, uri: Uri): File = withContext(Dispatchers.IO) {
    val carpeta = File(context.filesDir, "inspiraciones").apply { mkdirs() }
    val destino = File(carpeta, "${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri).use { entrada ->
        requireNotNull(entrada) { "No se pudo abrir la foto" }
        destino.outputStream().use { entrada.copyTo(it) }
    }
    destino
}

/** Una inspiración: su foto, las piezas que marcaste y qué tienes de cada una. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspiracionPantalla(
    inspiracion: Inspiracion,
    todas: List<Prenda>,
    tipos: List<Tipo>,
    compras: List<Compra>,
    closet: Closet,
    alArmar: (List<Prenda>) -> Unit,
    alVolver: () -> Unit,
) {
    val colores = LocalColores.current
    val piezas = inspiracion.listaPiezas
    val lista = Coincidencias.buscar(piezas, todas, colores)
    val faltan = lista.filter { it.prenda == null }
    val pendientes = faltan.filter { f -> compras.none { !it.comprada && it.texto.equals(f.pieza.texto, ignoreCase = true) } }
    val aviso = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    var agregar by remember { mutableStateOf(false) }
    var renombrar by remember { mutableStateOf(false) }
    var borrar by remember { mutableStateOf(false) }

    fun guardarPiezas(nuevas: List<PiezaBasica>) {
        alcance.launch { closet.actualizarInspiracion(inspiracion.copy(piezas = Inspiracion.codificar(nuevas))) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(inspiracion.nombre) },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") } },
                actions = {
                    IconButton(onClick = { renombrar = true }) { Icon(Icons.Default.Edit, "Cambiar nombre") }
                    IconButton(onClick = { borrar = true }) { Icon(Icons.Default.Delete, "Borrar inspiración") }
                },
            )
        },
        snackbarHost = { SnackbarHost(aviso) },
    ) { margen ->
        Column(
            Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = File(inspiracion.foto),
                contentDescription = inspiracion.nombre,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
            )
            Text(
                when {
                    piezas.isEmpty() -> "Marca las piezas que ves en la foto con “Agregar pieza” y te digo cuáles tienes."
                    faltan.isEmpty() -> "Tienes todo para este outfit."
                    else -> "Tienes ${lista.size - faltan.size} de ${lista.size} piezas."
                },
                style = MaterialTheme.typography.titleMedium,
            )
            lista.forEachIndexed { i, c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (c.prenda != null) {
                        Miniatura(c.prenda)
                    } else {
                        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) { MuestraColor(c.pieza.color, Modifier.size(28.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.pieza.texto.replaceFirstChar { it.uppercase() })
                        Text(
                            when (c.nivel) {
                                Nivel.IGUAL -> "La tienes: ${c.prenda?.clave}"
                                Nivel.PARECIDA -> "Parecida: ${c.prenda?.clave} (${c.prenda?.tipo?.lowercase()} ${c.prenda?.color?.lowercase()})"
                                Nivel.FALTA -> "Te falta"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = when (c.nivel) {
                                Nivel.IGUAL -> Color(0xFF2E7D32)
                                Nivel.PARECIDA -> Color(0xFF9A6B00)
                                Nivel.FALTA -> MaterialTheme.colorScheme.error
                            },
                        )
                    }
                    IconButton(onClick = { guardarPiezas(piezas.filterIndexed { j, _ -> j != i }) }) {
                        Icon(Icons.Default.Close, contentDescription = "Quitar pieza")
                    }
                }
            }
            OutlinedButton(onClick = { agregar = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar pieza")
            }
            if (lista.any { it.prenda != null }) {
                Button(onClick = { alArmar(lista.mapNotNull { it.prenda }) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Checkroom, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Armarlo con mis prendas")
                }
            }
            if (faltan.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        alcance.launch {
                            pendientes.forEach { closet.agregarCompra(it.pieza.texto.replaceFirstChar { c -> c.uppercase() }, "", "Inspiración: ${inspiracion.nombre}") }
                            aviso.showSnackbar(if (pendientes.isEmpty()) "Ya estaban en tu lista de Compras." else "Agregué ${pendientes.size} a tu lista de Compras.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.AddShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mandar lo que falta a Compras")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (agregar) {
        DialogoPieza(tipos, alCerrar = { agregar = false }) { p ->
            guardarPiezas(piezas + p)
            agregar = false
        }
    }
    if (renombrar) {
        var nombre by remember { mutableStateOf(inspiracion.nombre) }
        AlertDialog(
            onDismissRequest = { renombrar = false },
            title = { Text("Nombre de la inspiración") },
            text = { OutlinedTextField(nombre, { nombre = it.conMayuscula() }, singleLine = true) },
            confirmButton = {
                TextButton(enabled = nombre.isNotBlank(), onClick = {
                    alcance.launch { closet.actualizarInspiracion(inspiracion.copy(nombre = nombre.trim())) }
                    renombrar = false
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { renombrar = false }) { Text("Cancelar") } },
        )
    }
    if (borrar) {
        AlertDialog(
            onDismissRequest = { borrar = false },
            title = { Text("¿Borrar “${inspiracion.nombre}”?") },
            text = { Text("Se borra la foto de la app; tus prendas no cambian.") },
            confirmButton = {
                TextButton(onClick = {
                    borrar = false
                    alcance.launch { closet.borrarInspiracion(inspiracion); alVolver() }
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { borrar = false }) { Text("Cancelar") } },
        )
    }
}

/** Elegir tipo y color de una pieza que se ve en la foto. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoPieza(tipos: List<Tipo>, alCerrar: () -> Unit, alAgregar: (PiezaBasica) -> Unit) {
    val colores = LocalColores.current
    var tipo by remember { mutableStateOf<Tipo?>(null) }
    var color by remember { mutableStateOf<String?>(null) }
    var abrirTipo by remember { mutableStateOf(false) }
    var abrirColor by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text("Agregar pieza") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(expanded = abrirTipo, onExpandedChange = { abrirTipo = it }) {
                    OutlinedTextField(
                        value = tipo?.nombre ?: "", onValueChange = {}, readOnly = true,
                        label = { Text("Tipo") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abrirTipo) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = abrirTipo, onDismissRequest = { abrirTipo = false }) {
                        Opciones.capas.forEach { capa ->
                            val deCapa = tipos.filter { it.capa == capa }
                            if (deCapa.isNotEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(capa, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary) },
                                    onClick = {}, enabled = false,
                                )
                                deCapa.forEach { t ->
                                    DropdownMenuItem(text = { Text(t.nombre) }, onClick = { tipo = t; abrirTipo = false })
                                }
                            }
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = abrirColor, onExpandedChange = { abrirColor = it }) {
                    OutlinedTextField(
                        value = color ?: "", onValueChange = {}, readOnly = true,
                        label = { Text("Color") },
                        leadingIcon = color?.let { c -> { MuestraColor(c, Modifier.size(20.dp)) } },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abrirColor) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = abrirColor, onDismissRequest = { abrirColor = false }) {
                        colores.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.nombre) },
                                leadingIcon = { MuestraArgb(c.argb, Modifier.size(20.dp)) },
                                onClick = { color = c.nombre; abrirColor = false },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = tipo != null && color != null, onClick = {
                alAgregar(PiezaBasica(tipo!!.nombre, color!!, Forma.PLAYERA))
            }) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = alCerrar) { Text("Cancelar") } },
    )
}
