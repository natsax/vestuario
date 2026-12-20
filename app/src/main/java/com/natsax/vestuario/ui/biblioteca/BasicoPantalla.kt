package com.natsax.vestuario.ui.biblioteca

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Coincidencias
import com.natsax.vestuario.data.Compra
import com.natsax.vestuario.data.Nivel
import com.natsax.vestuario.data.OutfitBasico
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.comun.MuestraColor
import com.natsax.vestuario.ui.listas.Miniatura
import com.natsax.vestuario.ui.outfit.PROPORCION_LIENZO
import kotlinx.coroutines.launch

/** Un outfit básico: qué piezas ya tienes en tu clóset y cuáles te faltan. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicoPantalla(
    basico: OutfitBasico,
    todas: List<Prenda>,
    compras: List<Compra>,
    closet: Closet,
    oculto: Boolean,
    alOcultar: (Boolean) -> Unit,
    alArmar: (List<Prenda>) -> Unit,
    alVolver: () -> Unit,
) {
    val colores = LocalColores.current
    val lista = Coincidencias.buscar(basico, todas, colores)
    val faltan = lista.filter { it.prenda == null }
    val origen = "Básico: ${basico.nombre}"
    val pendientes = faltan.filter { f -> compras.none { !it.comprada && it.texto.equals(f.pieza.texto, ignoreCase = true) } }
    val aviso = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(basico.nombre) },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") } },
                actions = {
                    IconButton(onClick = { alOcultar(!oculto) }) {
                        Icon(
                            if (oculto) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (oculto) "Volver a mostrar" else "No me lo vuelvas a sugerir",
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(aviso) },
    ) { margen ->
        Column(
            Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IlustracionBasico(basico, Modifier.fillMaxWidth(0.8f).aspectRatio(PROPORCION_LIENZO))
            }
            Text("${basico.coleccion} · ${basico.estilo} · ${basico.clima}", color = MaterialTheme.colorScheme.secondary)
            Text(
                if (faltan.isEmpty()) "Tienes todo para este outfit." else "Tienes ${lista.size - faltan.size} de ${lista.size} piezas.",
                style = MaterialTheme.typography.titleMedium,
            )
            lista.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (c.prenda != null) {
                        Miniatura(c.prenda)
                    } else {
                        Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                            MuestraColor(c.pieza.color, Modifier.size(28.dp))
                        }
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
                }
            }
            Button(
                onClick = { alArmar(lista.mapNotNull { it.prenda }) },
                enabled = lista.any { it.prenda != null },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.Checkroom, null)
                Spacer(Modifier.width(8.dp))
                Text("Armarlo con mis prendas")
            }
            if (faltan.isNotEmpty()) {
                OutlinedButton(
                    onClick = {
                        alcance.launch {
                            pendientes.forEach { closet.agregarCompra(it.pieza.texto.replaceFirstChar { c -> c.uppercase() }, "", origen) }
                            aviso.showSnackbar(
                                if (pendientes.isEmpty()) "Ya estaban en tu lista de Compras." else "Agregué ${pendientes.size} a tu lista de Compras.",
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.AddShoppingCart, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mandar lo que falta a Compras")
                }
            }
        }
    }
}
