package com.natsax.vestuario.ui.biblioteca

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.natsax.vestuario.data.Inspiracion
import java.io.File
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Coincidencias
import com.natsax.vestuario.data.Outfit
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.Estrellas
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.comun.Proximamente
import com.natsax.vestuario.ui.outfit.Lienzo
import com.natsax.vestuario.ui.outfit.PROPORCION_LIENZO
import com.natsax.vestuario.ui.outfit.fondoAutomatico

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibliotecaPantalla(
    outfits: List<Outfit>,
    todas: List<Prenda>,
    alAbrir: (Outfit) -> Unit,
    alBorrar: (Outfit) -> Unit,
    alAbrirBasico: (String) -> Unit,
    ocultos: Set<String>,
    inspiraciones: List<Inspiracion>,
    alSubirInspiracion: (Uri) -> Unit,
    alAbrirInspiracion: (Long) -> Unit,
) {
    var pestana by rememberSaveable { mutableStateOf(0) }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) alSubirInspiracion(uri)
    }
    var estilo by rememberSaveable { mutableStateOf<String?>(null) }
    var favoritos by rememberSaveable { mutableStateOf(false) }
    var borrar by rememberSaveable { mutableStateOf<Long?>(null) }
    val porId = todas.associateBy { it.id }
    val colores = LocalColores.current

    Scaffold(topBar = {
        Column {
            TopAppBar(title = { Text("Biblioteca") })
            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Mis outfits") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Básicos") })
                Tab(selected = pestana == 2, onClick = { pestana = 2 }, text = { Text("Inspiración") })
            }
        }
    }, floatingActionButton = {
        if (pestana == 2) {
            ExtendedFloatingActionButton(
                onClick = { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                icon = { Icon(Icons.Default.AddPhotoAlternate, null) },
                text = { Text("Subir inspiración") },
            )
        }
    }) { margen ->
        if (pestana == 2) {
            Inspiraciones(inspiraciones, todas, Modifier.padding(margen), alAbrirInspiracion)
            return@Scaffold
        }
        if (pestana == 1) {
            Basicos(todas, ocultos, Modifier.padding(margen), alAbrirBasico)
            return@Scaffold
        }
        if (outfits.isEmpty()) {
            Column(Modifier.padding(margen)) {
                Proximamente(
                    Icons.Default.Collections, "Todavía no guardas outfits",
                    "Arma uno en “Arma tu outfit” y tócale “Guardar outfit”. Aquí los verás por estilo y los mejor calificados. Mientras, mira la pestaña Básicos.",
                )
            }
            return@Scaffold
        }
        val visibles = outfits
            .filter { (estilo == null || it.estilo == estilo) && (!favoritos || esFavorito(it)) }
            .let { l -> if (favoritos) l.sortedByDescending { it.estrellas } else l }

        Column(Modifier.padding(margen).fillMaxSize()) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = favoritos, onClick = { favoritos = !favoritos }, label = { Text("Favoritos") }) }
                item { FilterChip(selected = estilo == null, onClick = { estilo = null }, label = { Text("Todos los estilos") }) }
                items(outfits.map { it.estilo }.distinct().sorted()) { e ->
                    FilterChip(selected = estilo == e, onClick = { estilo = if (estilo == e) null else e }, label = { Text(e) })
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visibles, key = { it.id }) { o ->
                    val prendas = o.idsPrendas.mapNotNull { porId[it] }
                    TarjetaOutfit(
                        alTocar = { alAbrir(o) },
                        dibujo = { m -> Lienzo(prendas = prendas, espalda = false, fondo = fondoAutomatico(prendas, colores), modifier = m) },
                        nombre = o.nombre,
                        detalle = o.estilo,
                        estrellas = o.estrellas,
                        favorito = esFavorito(o),
                        alBorrar = { borrar = o.id },
                    )
                }
            }
        }
    }

    outfits.firstOrNull { it.id == borrar }?.let { o ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Borrar “${o.nombre}”?") },
            text = { Text("Se borra el outfit; tus prendas se quedan en el clóset.") },
            confirmButton = { TextButton(onClick = { alBorrar(o); borrar = null }) { Text("Borrar") } },
            dismissButton = { TextButton(onClick = { borrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Basicos(todas: List<Prenda>, ocultos: Set<String>, modifier: Modifier, alAbrir: (String) -> Unit) {
    var coleccion by rememberSaveable { mutableStateOf<String?>(null) }
    val colores = LocalColores.current
    val visibles = com.natsax.vestuario.data.Basicos.todos.filter { (coleccion == null || it.coleccion == coleccion) && it.id !in ocultos }
    Column(modifier.fillMaxSize()) {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = coleccion == null, onClick = { coleccion = null }, label = { Text("Todas") }) }
            items(com.natsax.vestuario.data.Basicos.colecciones) { c ->
                FilterChip(selected = coleccion == c, onClick = { coleccion = if (coleccion == c) null else c }, label = { Text(c) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(visibles, key = { it.id }) { b ->
                val tienes = Coincidencias.buscar(b, todas, colores).count { it.prenda != null }
                TarjetaOutfit(
                    alTocar = { alAbrir(b.id) },
                    dibujo = { m -> IlustracionBasico(b, m) },
                    nombre = b.nombre,
                    detalle = "${b.coleccion} · tienes $tienes de ${b.piezas.size}",
                )
            }
        }
    }
}

/** Favoritos = los marcados antes con corazón y los de 4 o 5 estrellas. */
private fun esFavorito(o: Outfit) = o.favorito || o.estrellas >= 4

/** Tarjeta con marco delgado y el nombre encima del dibujo, abajo. */
@Composable
fun TarjetaOutfit(
    alTocar: () -> Unit,
    dibujo: @Composable (Modifier) -> Unit,
    nombre: String,
    detalle: String,
    estrellas: Int = 0,
    favorito: Boolean = false,
    alBorrar: (() -> Unit)? = null,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(PROPORCION_LIENZO)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .clickable(onClick = alTocar),
    ) {
        dibujo(Modifier.fillMaxSize())
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC2A1A20))))
                .padding(start = 10.dp, end = 10.dp, top = 22.dp, bottom = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (favorito) Icon(Icons.Default.Favorite, "Favorito", Modifier.size(14.dp).padding(end = 2.dp), tint = Color(0xFFE6B7C6))
                Text(nombre, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(detalle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFEDE4D9), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (estrellas > 0) Estrellas(estrellas, tamano = 12.dp)
        }
        if (alBorrar != null) {
            IconButton(
                onClick = alBorrar,
                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(32.dp)
                    .background(Color(0x66000000), RoundedCornerShape(16.dp)),
            ) { Icon(Icons.Default.Delete, contentDescription = "Borrar outfit", tint = Color.White, modifier = Modifier.size(18.dp)) }
        }
    }
}

@Composable
private fun Inspiraciones(lista: List<Inspiracion>, todas: List<Prenda>, modifier: Modifier, alAbrir: (Long) -> Unit) {
    val colores = LocalColores.current
    if (lista.isEmpty()) {
        Column(modifier) {
            Proximamente(
                Icons.Default.AddPhotoAlternate, "Sube fotos de outfits que te gusten",
                "Una captura de Pinterest, una foto de revista o de una amiga. Luego marcas sus piezas y te digo cuáles tienes en tu clóset y cuáles te faltan.",
            )
        }
        return
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(lista, key = { it.id }) { ins ->
            val piezas = ins.listaPiezas
            val tienes = if (piezas.isEmpty()) 0 else Coincidencias.buscar(piezas, todas, colores).count { it.prenda != null }
            TarjetaOutfit(
                alTocar = { alAbrir(ins.id) },
                dibujo = { m -> AsyncImage(File(ins.foto), ins.nombre, contentScale = ContentScale.Crop, modifier = m) },
                nombre = ins.nombre,
                detalle = if (piezas.isEmpty()) "Toca para marcar sus piezas" else "Tienes $tienes de ${piezas.size}",
            )
        }
    }
}
