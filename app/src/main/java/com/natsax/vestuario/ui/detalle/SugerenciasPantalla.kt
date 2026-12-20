package com.natsax.vestuario.ui.detalle

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Basicos
import com.natsax.vestuario.data.Coincidencias
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.data.Sugerencias
import com.natsax.vestuario.ui.biblioteca.IlustracionBasico
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.outfit.Lienzo
import com.natsax.vestuario.ui.outfit.PROPORCION_LIENZO
import com.natsax.vestuario.ui.outfit.fondoAutomatico
import kotlin.random.Random

/** Outfits armados alrededor de una prenda, y básicos donde esa prenda encaja. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SugerenciasPantalla(
    prenda: Prenda,
    todas: List<Prenda>,
    alArmar: (List<Prenda>) -> Unit,
    alAbrirBasico: (String) -> Unit,
    alVolver: () -> Unit,
) {
    val colores = LocalColores.current
    var semilla by rememberSaveable { mutableIntStateOf(Random.nextInt()) }
    val ideas = remember(semilla, prenda.id, todas) { Sugerencias.sugerir(prenda, todas, azar = Random(semilla)) }
    val basicos = remember(prenda.id, todas, colores) {
        Basicos.todos.filter { b -> Coincidencias.buscar(b, todas, colores).any { it.prenda?.id == prenda.id } }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ideas con ${prenda.clave}") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar") } },
                actions = {
                    TextButton(onClick = { semilla = Random.nextInt() }) {
                        Icon(Icons.Default.Casino, contentDescription = null)
                        Text("  Otras ideas")
                    }
                },
            )
        },
    ) { margen ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            modifier = Modifier.padding(margen).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    if (ideas.isEmpty()) "Todavía no hay suficientes prendas disponibles para combinar con esta. Agrega más al clóset."
                    else "Toca una idea para abrirla en Arma tu outfit y ajustarla.",
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            items(ideas.size) { i ->
                val combo = ideas[i]
                Card(Modifier.clickable { alArmar(combo) }) {
                    Lienzo(
                        prendas = combo,
                        espalda = false,
                        fondo = fondoAutomatico(combo, colores),
                        modifier = Modifier.fillMaxWidth().aspectRatio(PROPORCION_LIENZO),
                    )
                    Text(
                        combo.joinToString(" · ") { it.clave },
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
            if (basicos.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Básicos donde va", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                }
                items(basicos, key = { it.id }) { b ->
                    Card(Modifier.clickable { alAbrirBasico(b.id) }) {
                        IlustracionBasico(b, Modifier.fillMaxWidth().aspectRatio(PROPORCION_LIENZO))
                        Column(Modifier.padding(10.dp)) {
                            Text(b.nombre, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(b.coleccion, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}
