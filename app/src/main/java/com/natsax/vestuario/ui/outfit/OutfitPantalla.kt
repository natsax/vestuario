package com.natsax.vestuario.ui.outfit

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.NombresOutfit
import androidx.compose.material3.AssistChip
import com.natsax.vestuario.data.Outfit
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.Estrellas
import com.natsax.vestuario.ui.comun.FondoCuadritos
import com.natsax.vestuario.ui.comun.LocalColores
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitPantalla(
    vm: OutfitViewModel,
    todas: List<Prenda>,
    outfits: List<Outfit>,
    descartadas: Set<String>,
    alDescartar: (List<Long>) -> Unit,
    alIrAlCloset: () -> Unit,
) {
    val context = LocalContext.current
    val puestas = vm.prendasPuestas(todas)
    val colores = LocalColores.current
    val fondo = vm.fondoElegido ?: fondoAutomatico(puestas, colores)
    var elegir by remember { mutableStateOf(false) }
    var guardar by remember { mutableStateOf(false) }
    var menuFondo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(vm.outfitActual?.nombre ?: "Arma tu outfit") },
                actions = {
                    IconButton(onClick = {
                        if (todas.isEmpty()) alIrAlCloset() else vm.sortear(todas, descartadas)
                    }) { Icon(Icons.Default.Casino, contentDescription = "Sortéame un outfit") }
                    IconButton(onClick = { vm.espalda = !vm.espalda }) {
                        Icon(Icons.Default.Flip, contentDescription = if (vm.espalda) "Ver frente" else "Ver espalda")
                    }
                    Box {
                        IconButton(onClick = { menuFondo = true }) {
                            Icon(Icons.Default.Wallpaper, contentDescription = "Cambiar fondo")
                        }
                        DropdownMenu(expanded = menuFondo, onDismissRequest = { menuFondo = false }) {
                            DropdownMenuItem(
                                text = { Text("Automático según la ropa") },
                                leadingIcon = { if (vm.fondoElegido == null) Icon(Icons.Default.Check, null) },
                                onClick = { vm.fondoElegido = null; menuFondo = false },
                            )
                            Fondo.entries.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f.nombre) },
                                    leadingIcon = { if (vm.fondoElegido == f) Icon(Icons.Default.Check, null) },
                                    onClick = { vm.fondoElegido = f; menuFondo = false },
                                )
                            }
                        }
                    }
                    IconButton(onClick = { vm.empezarDeCero(todas) }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Empezar de cero")
                    }
                },
            )
        },
        floatingActionButton = {
            if (vm.seleccion == null) {
                ExtendedFloatingActionButton(
                    onClick = { if (todas.isEmpty()) alIrAlCloset() else elegir = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Agregar prenda") },
                )
            }
        },
    ) { margen ->
        Column(
            Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Lienzo(
                prendas = puestas,
                espalda = vm.espalda,
                fondo = fondo,
                seleccion = vm.seleccion,
                interactivo = true,
                alTocar = { vm.tocar(it, todas) },
                alTransformar = { id, dx, dy, z -> vm.transformar(id, dx, dy, z, todas) },
                modifier = Modifier.fillMaxWidth().aspectRatio(PROPORCION_LIENZO).clip(RoundedCornerShape(12.dp)),
                vacio = {
                    Text(
                        if (todas.isEmpty()) "Primero agrega prendas en tu Clóset."
                        else "Toca “Agregar prenda” o el dado para que te sortee uno.",
                        color = if (fondo == Fondo.MARMOL) Color.White else Color(0xFF3A2E26),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp),
                    )
                },
            )
            Spacer(Modifier.height(12.dp))
            val sel = puestas.firstOrNull { it.id == vm.seleccion }
            if (sel != null) {
                Text(
                    "${sel.clave}: muévela con un dedo y agrándala o achícala con dos.",
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.quitar(sel.id, todas) }) { Text("Quitar") }
                    OutlinedButton(onClick = { vm.centrar(sel.id) }) { Text("Acomodo original") }
                    Button(onClick = { vm.listo(todas) }) { Text("Listo") }
                }
            } else if (puestas.isNotEmpty()) {
                Text(
                    "Toca una prenda para moverla, cambiarle el tamaño o quitarla. Fondo: ${fondo.nombre}.",
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { guardar = true }) { Text("Guardar outfit") }
                    OutlinedButton(onClick = {
                        vm.usarHoy(todas) { Toast.makeText(context, "Anotado: lo usaste hoy", Toast.LENGTH_SHORT).show() }
                    }) { Text("Lo usé hoy") }
                }
                if (vm.deSorteo) {
                    TextButton(onClick = {
                        alDescartar(vm.puestas.toList())
                        vm.sortear(todas, descartadas + com.natsax.vestuario.data.Preferencias.claveCombo(vm.puestas.toList()))
                        Toast.makeText(context, "No te lo vuelvo a sugerir", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.ThumbDown, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("No me lo vuelvas a sugerir")
                    }
                }
            }
            Spacer(Modifier.height(96.dp))
        }
    }

    if (elegir) {
        ModalBottomSheet(onDismissRequest = { elegir = false }) {
            ElegirPrenda(todas.filter { it.activa }) { p ->
                vm.agregar(p, todas)
                elegir = false
            }
        }
    }
    if (guardar) {
        DialogoGuardar(
            actual = vm.outfitActual,
            estilosUsados = outfits.map { it.estilo },
            nombresUsados = outfits.map { it.nombre },
            alCerrar = { guardar = false },
            alGuardar = { nombre, estilo, estrellas, favorito, comoNuevo ->
                vm.guardar(nombre, estilo, estrellas, favorito, comoNuevo, todas) {
                    guardar = false
                    Toast.makeText(context, "Guardado en tu Biblioteca", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}

@Composable
fun ElegirPrenda(prendas: List<Prenda>, alElegir: (Prenda) -> Unit) {
    var capa by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxWidth().height(520.dp)) {
        Text("Elige una prenda", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = capa == null, onClick = { capa = null }, label = { Text("Todo") }) }
            items(Opciones.capas.filter { c -> prendas.any { it.capa == c } }) { c ->
                FilterChip(selected = capa == c, onClick = { capa = if (capa == c) null else c }, label = { Text(c) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(96.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(prendas.filter { capa == null || it.capa == capa }, key = { it.id }) { p ->
                Card(Modifier.clickable { alElegir(p) }) {
                    FondoCuadritos(Modifier.fillMaxWidth().aspectRatio(0.8f)) {
                        AsyncImage(
                            model = File(p.fotoFrente), contentDescription = p.clave,
                            contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(4.dp),
                        )
                    }
                    Text(
                        p.clave + (if (p.necesitaReparacion) " · reparar" else "") + (if (p.enTintoreria) " · tintorería" else ""),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(6.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoGuardar(
    actual: Outfit?,
    estilosUsados: List<String>,
    nombresUsados: List<String>,
    alCerrar: () -> Unit,
    alGuardar: (nombre: String, estilo: String, estrellas: Int, favorito: Boolean, comoNuevo: Boolean) -> Unit,
) {
    // Nombre sugerido automáticamente (flores, piedras, aromas…); se puede escribir otro
    var nombre by remember { mutableStateOf(actual?.nombre ?: NombresOutfit.sugerir(nombresUsados)) }
    var estilo by remember { mutableStateOf(actual?.estilo ?: Outfit.estilosBase.first()) }
    var otro by remember { mutableStateOf("") }
    var estrellas by remember { mutableIntStateOf(actual?.estrellas ?: 0) }
    var favorito by remember { mutableStateOf(actual?.favorito ?: false) }
    val estilos = (Outfit.estilosBase + estilosUsados + listOfNotNull(actual?.estilo)).filter { it.isNotBlank() }.distinct()
    val estiloFinal = otro.trim().ifEmpty { estilo }

    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text(if (actual != null) "Guardar cambios" else "Guardar outfit") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { nombre = NombresOutfit.sugerir(nombresUsados, excepto = nombre) }) {
                            Icon(Icons.Default.Casino, contentDescription = "Sugerir otro nombre")
                        }
                    },
                    supportingText = { Text("Toca el dado para otra sugerencia, o escribe el tuyo.") },
                )
                val escrito = nombre.trim().lowercase()
                if (escrito.isNotEmpty() && NombresOutfit.todos.none { it.lowercase() == escrito }) {
                    val parecidos = NombresOutfit.todos.filter { it.lowercase().startsWith(escrito) }.take(6)
                    if (parecidos.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            parecidos.forEach { n -> AssistChip(onClick = { nombre = n }, label = { Text(n) }) }
                        }
                    }
                }
                Text("Estilo", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    estilos.forEach { e ->
                        FilterChip(selected = otro.isBlank() && estilo == e, onClick = { estilo = e; otro = "" }, label = { Text(e) })
                    }
                }
                OutlinedTextField(value = otro, onValueChange = { otro = it }, label = { Text("Otro estilo") }, singleLine = true)
                Text("Calificación", style = MaterialTheme.typography.labelLarge)
                Estrellas(estrellas, alCambiar = { estrellas = it })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Favorito", modifier = Modifier.weight(1f))
                    Switch(checked = favorito, onCheckedChange = { favorito = it })
                }
            }
        },
        confirmButton = {
            TextButton(enabled = nombre.isNotBlank(), onClick = { alGuardar(nombre, estiloFinal, estrellas, favorito, false) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Row {
                if (actual != null) {
                    TextButton(enabled = nombre.isNotBlank(), onClick = { alGuardar(nombre, estiloFinal, estrellas, favorito, true) }) {
                        Text("Como nuevo")
                    }
                }
                TextButton(onClick = alCerrar) { Text("Cancelar") }
            }
        },
    )
}
