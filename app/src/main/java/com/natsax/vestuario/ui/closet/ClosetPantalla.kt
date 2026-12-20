package com.natsax.vestuario.ui.closet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.FondoCuadritos
import com.natsax.vestuario.ui.comun.MuestraColor
import com.natsax.vestuario.ui.comun.Proximamente
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosetPantalla(
    todas: List<Prenda>,
    alAgregar: () -> Unit,
    alAbrir: (Long) -> Unit,
    alAjustes: () -> Unit,
) {
    // Las prendas en Limpieza o que ya salieron se ven en Listas › Limpieza
    val prendas = todas.filter { it.activa }
    var tipo by rememberSaveable { mutableStateOf<String?>(null) }
    var busqueda by rememberSaveable { mutableStateOf("") }

    val visibles = prendas.filter { p ->
        (tipo == null || p.tipo == tipo) &&
            (busqueda.isBlank() || p.clave.contains(busqueda.trim(), ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi clóset") },
                actions = {
                    IconButton(onClick = alAjustes) {
                        Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = alAgregar,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Agregar prenda") },
            )
        },
    ) { margen ->
        if (prendas.isEmpty()) {
            Column(Modifier.padding(margen)) {
                Proximamente(
                    Icons.Default.Checkroom,
                    "Tu clóset está vacío",
                    "Toca “Agregar prenda” para tomar la foto del frente y de la espalda de tu primera prenda.",
                )
            }
            return@Scaffold
        }

        Column(Modifier.padding(margen).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                placeholder = { Text("Buscar por clave, por ejemplo BLU-003") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(selected = tipo == null, onClick = { tipo = null }, label = { Text("Todo") })
                }
                items(prendas.map { it.tipo }.distinct().sorted()) { t ->
                    FilterChip(
                        selected = tipo == t,
                        onClick = { tipo = if (tipo == t) null else t },
                        label = { Text(t) },
                    )
                }
            }
            Text(
                "${visibles.size} de ${prendas.size} prendas",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(110.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(visibles, key = { it.id }) { prenda ->
                    TarjetaPrenda(prenda) { alAbrir(prenda.id) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPrenda(prenda: Prenda, alTocar: () -> Unit) {
    Card(Modifier.clickable(onClick = alTocar)) {
        FondoCuadritos(Modifier.fillMaxWidth().aspectRatio(0.8f).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))) {
            AsyncImage(
                model = File(prenda.fotoFrente),
                contentDescription = prenda.clave,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(6.dp),
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MuestraColor(prenda.color)
            Text(prenda.clave, style = MaterialTheme.typography.labelLarge)
            if (prenda.necesitaReparacion) Text("· reparar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            if (prenda.enTintoreria) Text("· tintorería", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}
