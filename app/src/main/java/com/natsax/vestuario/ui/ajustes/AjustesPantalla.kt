package com.natsax.vestuario.ui.ajustes

import com.natsax.vestuario.data.conMayuscula
import com.natsax.vestuario.data.Etiquetas
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.Respaldo
import com.natsax.vestuario.data.Preferencias
import com.natsax.vestuario.data.prefijoSugerido
import com.natsax.vestuario.ui.comun.MuestraArgb
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AjustesPantalla(closet: Closet, respaldo: Respaldo, preferencias: Preferencias, alVolver: () -> Unit) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    val tipos by closet.tipos.collectAsStateWithLifecycle(emptyList())
    val colores by closet.colores.collectAsStateWithLifecycle(emptyList())
    var dialogoTipo by remember { mutableStateOf(false) }
    var dialogoColor by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }
    var resumen by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }

    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        ocupado = true
        alcance.launch {
            aviso = try {
                val n = respaldo.exportar(uri)
                "Respaldo guardado con $n prendas. Guárdalo en Drive o mándatelo para no perderlo."
            } catch (e: Exception) {
                "No se pudo guardar el respaldo: ${e.message}"
            }
            ocupado = false
        }
    }
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        ocupado = true
        alcance.launch {
            aviso = try {
                val r = respaldo.importar(uri)
                buildString {
                    append("Listo: se agregaron ${r.prendasNuevas} prendas")
                    if (r.tipos + r.colores > 0) append(", ${r.tipos} tipos y ${r.colores} colores propios")
                    append(".")
                    if (r.prendasRepetidas > 0) append(" ${r.prendasRepetidas} ya estaban en tu clóset y se dejaron como estaban.")
                }
            } catch (e: Exception) {
                "No se pudo leer el respaldo. ¿Es un archivo .zip hecho con Vestuario?"
            }
            ocupado = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
            )
        },
    ) { margen ->
        Column(
            Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Tipos
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Tipos de prenda", style = MaterialTheme.typography.titleMedium)
                Text(
                    "La app ya trae ${Opciones.tipos.size} tipos. Aquí agregas los tuyos; " +
                        "para borrar uno, ninguna prenda debe usarlo.",
                    color = MaterialTheme.colorScheme.secondary,
                )
                val propios = tipos.filter { it.propio }
                if (propios.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        propios.forEach { t ->
                            InputChip(
                                selected = false,
                                onClick = {},
                                label = { Text("${t.nombre} · ${t.prefijo}") },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close, contentDescription = "Borrar ${t.nombre}",
                                        Modifier.size(18.dp).clickable {
                                            alcance.launch { aviso = closet.borrarTipo(t.nombre) }
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
                OutlinedButton(onClick = { dialogoTipo = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar tipo")
                }
            }
            HorizontalDivider()

            // Colores
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Colores", style = MaterialTheme.typography.titleMedium)
                Text(
                    "La app ya trae ${Opciones.colores.size} colores. Aquí agregas los tuyos.",
                    color = MaterialTheme.colorScheme.secondary,
                )
                val propios = colores.filter { it.propio }
                if (propios.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        propios.forEach { c ->
                            InputChip(
                                selected = false,
                                onClick = {},
                                label = { Text(c.nombre) },
                                leadingIcon = { MuestraArgb(c.argb) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close, contentDescription = "Borrar ${c.nombre}",
                                        Modifier.size(18.dp).clickable {
                                            alcance.launch { aviso = closet.borrarColor(c.nombre) }
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
                OutlinedButton(onClick = { dialogoColor = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar color")
                }
            }
            HorizontalDivider()

            // Alarma de prendas olvidadas
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val meses by preferencias.mesesOlvidada.collectAsStateWithLifecycle()
                Text("Alarma de prendas olvidadas", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Te aviso cuando una prenda lleve este tiempo sin usarse (como máximo un aviso por semana, con todas juntas).",
                    color = MaterialTheme.colorScheme.secondary,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Preferencias.opcionesMeses.forEach { m ->
                        FilterChip(
                            selected = meses == m,
                            onClick = { preferencias.cambiarMesesOlvidada(m) },
                            label = { Text(if (m == 12) "1 año" else if (m == 24) "2 años" else "$m meses") },
                        )
                    }
                }
            }
            HorizontalDivider()

            // Etiquetas escritas de varias formas
            UnificarEtiquetas(closet, preferencias)
            HorizontalDivider()

            // Sugerencias descartadas
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val descartadas by preferencias.descartadas.collectAsStateWithLifecycle()
                val ocultos by preferencias.basicosOcultos.collectAsStateWithLifecycle()
                Text("Sugerencias descartadas", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Descartaste ${descartadas.size} combinaciones y ocultaste ${ocultos.size} básicos. No te los vuelvo a sugerir.",
                    color = MaterialTheme.colorScheme.secondary,
                )
                OutlinedButton(
                    enabled = descartadas.isNotEmpty() || ocultos.isNotEmpty(),
                    onClick = { preferencias.restaurarSugerencias() },
                ) { Text("Volver a sugerirlos todos") }
            }
            HorizontalDivider()

            // Resumen para IA
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resumen para la IA", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Crea un texto con todas tus prendas y sus fichas para pegarlo en Claude, ChatGPT o Gemini " +
                        "y pedirle ideas. No incluye fotos.",
                    color = MaterialTheme.colorScheme.secondary,
                )
                Button(onClick = { alcance.launch { resumen = respaldo.resumenParaIA() } }) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Crear resumen")
                }
            }
            HorizontalDivider()

            // Respaldo
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Respaldo", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Guarda tu clóset completo (fichas y fotos) en un archivo .zip. Con él lo pasas a otro " +
                        "teléfono o a una versión nueva de la app con “Cargar respaldo”. Al cargar, las prendas " +
                        "que ya tienes no se duplican.",
                    color = MaterialTheme.colorScheme.secondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        enabled = !ocupado,
                        onClick = {
                            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            exportar.launch("Vestuario-respaldo-$hoy.zip")
                        },
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Guardar respaldo")
                    }
                    OutlinedButton(
                        enabled = !ocupado,
                        onClick = { importar.launch(arrayOf("application/zip", "application/octet-stream", "application/x-zip-compressed")) },
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Cargar")
                    }
                }
                if (ocupado) Text("Trabajando…", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }

    if (dialogoTipo) {
        DialogoTipo(
            prefijosUsados = tipos.map { it.prefijo }.toSet(),
            alCerrar = { dialogoTipo = false },
            alGuardar = { nombre, prefijo, capa, error ->
                alcance.launch {
                    val msg = closet.agregarTipo(nombre, prefijo, capa)
                    if (msg == null) dialogoTipo = false else error(msg)
                }
            },
        )
    }
    if (dialogoColor) {
        DialogoColor(
            alCerrar = { dialogoColor = false },
            alGuardar = { nombre, argb, error ->
                alcance.launch {
                    val msg = closet.agregarColor(nombre, argb)
                    if (msg == null) dialogoColor = false else error(msg)
                }
            },
        )
    }
    aviso?.let { texto ->
        AlertDialog(
            onDismissRequest = { aviso = null },
            text = { Text(texto) },
            confirmButton = { TextButton(onClick = { aviso = null }) { Text("Entendido") } },
        )
    }
    resumen?.let { texto ->
        AlertDialog(
            onDismissRequest = { resumen = null },
            title = { Text("Resumen listo") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(texto, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    compartir(context, texto)
                    resumen = null
                }) { Text("Compartir") }
            },
            dismissButton = {
                TextButton(onClick = {
                    copiar(context, texto)
                    resumen = null
                }) { Text("Copiar") }
            },
        )
    }
}

private fun compartir(context: Context, texto: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Mi clóset")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    context.startActivity(Intent.createChooser(intent, "Compartir resumen"))
}

private fun copiar(context: Context, texto: String) {
    val portapapeles = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    portapapeles.setPrimaryClip(ClipData.newPlainText("Mi clóset", texto))
    Toast.makeText(context, "Resumen copiado", Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoTipo(
    prefijosUsados: Set<String>,
    alCerrar: () -> Unit,
    alGuardar: (nombre: String, prefijo: String, capa: String, error: (String) -> Unit) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var prefijo by remember { mutableStateOf("") }
    var prefijoTocado by remember { mutableStateOf(false) }
    var capa by remember { mutableStateOf(Opciones.capas.first()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text("Nuevo tipo de prenda") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it.conMayuscula()
                        if (!prefijoTocado) prefijo = prefijoSugerido(it, prefijosUsados)
                    },
                    label = { Text("Nombre, por ejemplo Kimono") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = prefijo,
                    onValueChange = { prefijo = it.uppercase().filter { c -> c in 'A'..'Z' }.take(4); prefijoTocado = true },
                    label = { Text("Letras de la clave") },
                    supportingText = { Text("Las claves serán ${prefijo.ifEmpty { "XXX" }}-001, ${prefijo.ifEmpty { "XXX" }}-002…") },
                    singleLine = true,
                )
                Text("Dónde va en el maniquí", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Opciones.capas.forEach { c ->
                        FilterChip(selected = capa == c, onClick = { capa = c }, label = { Text(c) })
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = { alGuardar(nombre, prefijo, capa) { error = it } }) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = alCerrar) { Text("Cancelar") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoColor(
    alCerrar: () -> Unit,
    alGuardar: (nombre: String, argb: Long, error: (String) -> Unit) -> Unit,
) {
    var nombre by remember { mutableStateOf("") }
    var elegido by remember { mutableStateOf(Opciones.paleta.first()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text("Nuevo color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.conMayuscula() },
                    label = { Text("Nombre, por ejemplo Durazno") },
                    singleLine = true,
                )
                Text("Elige la muestra más parecida", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Opciones.paleta.forEach { argb ->
                        val sel = argb == elegido
                        MuestraArgb(
                            argb,
                            Modifier
                                .size(32.dp)
                                .then(
                                    if (sel) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                    else Modifier,
                                )
                                .clip(CircleShape)
                                .clickable { elegido = argb },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Muestra con estampado: ")
                    MuestraArgb(
                        0L,
                        Modifier.size(32.dp)
                            .then(if (elegido == 0L) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape) else Modifier)
                            .clip(CircleShape)
                            .clickable { elegido = 0L },
                    )
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = { alGuardar(nombre, elegido) { error = it } }) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = alCerrar) { Text("Cancelar") } },
    )
}

/** Propone juntar etiquetas parecidas (clásico, clasic, clásica) en la que se guardó primero. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnificarEtiquetas(closet: Closet, preferencias: Preferencias) {
    val alcance = rememberCoroutineScope()
    var version by remember { mutableIntStateOf(0) }
    var grupos by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(version) {
        val distintas = preferencias.etiquetasDistintas
        grupos = Etiquetas.grupos(closet.etiquetasUsadas())
            .filter { it.size > 1 && it.joinToString("|") { e -> e.lowercase() } !in distintas }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Etiquetas repetidas", style = MaterialTheme.typography.titleMedium)
        Text(
            if (grupos.isEmpty()) "No encontré etiquetas escritas de varias formas."
            else "Estas parecen la misma etiqueta escrita distinto. Elige con cuál se quedan todas (te marco la primera que guardaste) y toca Unificar.",
            color = MaterialTheme.colorScheme.secondary,
        )
        mensaje?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
        grupos.forEach { grupo ->
            var queda by remember(grupo) { mutableStateOf(grupo.first()) }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        grupo.forEach { e ->
                            FilterChip(selected = e == queda, onClick = { queda = e }, label = { Text(e) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            alcance.launch {
                                val n = closet.unificarEtiquetas(queda, grupo.filter { it != queda })
                                mensaje = "Listo: $n prendas ahora dicen “$queda”."
                                version++
                            }
                        }) { Text("Unificar en “$queda”") }
                        TextButton(onClick = {
                            preferencias.etiquetasDistintas = preferencias.etiquetasDistintas + grupo.joinToString("|") { it.lowercase() }
                            version++
                        }) { Text("Son distintas") }
                    }
                }
            }
        }
    }
}
