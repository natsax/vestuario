package com.natsax.vestuario.ui.agregar

import android.content.Context
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.natsax.vestuario.ui.comun.FichaFormulario
import com.natsax.vestuario.ui.comun.FondoCuadritos
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPantalla(vm: AgregarViewModel, alSalir: () -> Unit) {
    BackHandler { if (!vm.atras()) alSalir() }

    val numero = vm.paso.ordinal + 1
    val titulo = when (vm.paso) {
        Paso.FRENTE -> "Foto del frente"
        Paso.ESPALDA -> "Foto de la espalda"
        Paso.FICHA -> "Ficha de la prenda"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Paso $numero de 3: $titulo") },
                navigationIcon = {
                    IconButton(onClick = { if (!vm.atras()) alSalir() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
            )
        },
    ) { margen ->
        Column(Modifier.padding(margen).fillMaxSize()) {
            LinearProgressIndicator(progress = { numero / 3f }, modifier = Modifier.fillMaxWidth())
            when (vm.paso) {
                Paso.FRENTE -> PasoFoto(vm, Lado.FRENTE)
                Paso.ESPALDA -> PasoFoto(vm, Lado.ESPALDA)
                Paso.FICHA -> PasoFicha(vm, alSalir)
            }
        }
    }
}

private fun nuevaUriCamara(context: Context): Uri {
    val carpeta = File(context.cacheDir, "camara").apply { mkdirs() }
    val archivo = File(carpeta, "${UUID.randomUUID()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fotos", archivo)
}

@Composable
private fun PasoFoto(vm: AgregarViewModel, lado: Lado) {
    val context = LocalContext.current
    var uriPendiente by rememberSaveable(lado) { mutableStateOf<Uri?>(null) }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = uriPendiente
        if (ok && uri != null) vm.procesar(lado, uri)
    }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.procesar(lado, uri)
    }
    val archivos = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.procesar(lado, uri)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (val estado = vm.estado(lado)) {
            FotoEstado.Vacia -> {
                Text(
                    "Foto del ${lado.titulo} de la prenda",
                    style = MaterialTheme.typography.titleMedium,
                )
                // Las dos formas de subir la foto, arriba para que siempre se vean
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val uri = nuevaUriCamara(context)
                            uriPendiente = uri
                            camara.launch(uri)
                        },
                        modifier = Modifier.weight(1f).height(72.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Text("Tomar foto")
                        }
                    }
                    Button(
                        onClick = {
                            galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f).height(72.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Text("Foto del teléfono")
                        }
                    }
                }
                TextButton(onClick = { archivos.launch(arrayOf("image/*")) }) {
                    Text("¿No está ahí? Buscar en archivos o Drive")
                }
                if (lado == Lado.ESPALDA) {
                    OutlinedButton(onClick = { vm.saltarEspalda() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Saltar")
                    }
                    Text(
                        "Si la espalda no tiene nada importante o no se verá en el outfit, se usa la misma foto del frente.",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                Text(
                    "Consejo: extiende la prenda en el piso o cuélgala, sobre un fondo liso que contraste " +
                        "(por ejemplo, una sábana oscura para ropa clara), con buena luz y la prenda completa en la foto.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.secondary,
                )
                FondoCuadritos(
                    Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)),
                ) {
                    Icon(
                        Icons.Default.Checkroom, contentDescription = null,
                        Modifier.size(96.dp), tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            FotoEstado.Procesando -> {
                FondoCuadritos(Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(16.dp))) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text("Quitando el fondo…")
                    }
                }
            }

            is FotoEstado.Lista -> {
                FondoCuadritos(Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(16.dp))) {
                    Image(
                        estado.imagen.asImageBitmap(),
                        contentDescription = "Prenda, ${lado.titulo}",
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
                Text(
                    if (estado.sinFondo) "¿Quedó bien recortada?" else "Se usará la foto con su fondo.",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { vm.repetir(lado) }, modifier = Modifier.weight(1f)) {
                        Text("Repetir")
                    }
                    Button(onClick = { vm.aprobar(lado) }, modifier = Modifier.weight(1f)) {
                        Text("Aprobar")
                    }
                }
            }

            is FotoEstado.Fallo -> {
                FondoCuadritos(Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(16.dp))) {
                    estado.original?.let {
                        Image(
                            it.asImageBitmap(), contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(12.dp), contentScale = ContentScale.Fit,
                        )
                    }
                }
                Text(estado.mensaje, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
                Button(onClick = { vm.repetir(lado) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Repetir la foto")
                }
                if (estado.original != null) {
                    TextButton(onClick = { vm.usarOriginal(lado) }) {
                        Text("Usar la foto sin quitar el fondo")
                    }
                }
            }
        }
    }
}

@Composable
private fun PasoFicha(vm: AgregarViewModel, alSalir: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(vm.frente, vm.espalda).forEach { foto ->
                FondoCuadritos(Modifier.weight(1f).aspectRatio(0.8f).clip(RoundedCornerShape(12.dp))) {
                    (foto as? FotoEstado.Lista)?.let {
                        Image(
                            it.imagen.asImageBitmap(), contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit,
                        )
                    }
                }
            }
        }

        val tipos by vm.tipos.collectAsStateWithLifecycle(emptyList())
        val colores by vm.colores.collectAsStateWithLifecycle(emptyList())
        FichaFormulario(
            datos = vm.ficha,
            onCambio = vm::cambiarFicha,
            tipos = tipos,
            colores = colores,
            etiquetasUsadas = vm.etiquetasUsadas,
            clave = vm.clave,
        )

        if (!vm.ficha.completa) {
            Text(
                "Para guardar elige tipo, color y al menos un clima.",
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Button(
            onClick = { vm.guardar(alSalir) },
            enabled = vm.ficha.completa && !vm.guardando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (vm.guardando) "Guardando…" else "Guardar en mi clóset")
        }
    }
}
