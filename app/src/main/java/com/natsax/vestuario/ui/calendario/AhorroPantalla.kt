package com.natsax.vestuario.ui.calendario

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Ahorro
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Fechas
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.outfit.Lienzo
import com.natsax.vestuario.ui.outfit.PROPORCION_LIENZO
import com.natsax.vestuario.ui.outfit.fondoAutomatico
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AhorroPantalla(todas: List<Prenda>, closet: Closet, alVolver: () -> Unit) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    val colores = LocalColores.current
    var cuantos by remember { mutableIntStateOf(5) }
    var clima by remember { mutableStateOf<String?>(null) }
    var palabra by remember { mutableStateOf<String?>(null) }
    var empiezaLunes by remember { mutableStateOf(true) }
    var semilla by remember { mutableIntStateOf((System.currentTimeMillis() % 100000).toInt()) }
    var propuesta by remember { mutableStateOf<Ahorro.Propuesta?>(null) }
    val palabras = todas.flatMap { it.listaEtiquetas }.distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
    val inicio = if (empiezaLunes) Fechas.proximoLunes() else Fechas.sumarDias(Fechas.inicioDelDia(), 1)
    val fmtDia = SimpleDateFormat("EEE d", Locale("es", "MX"))

    fun proponer() { propuesta = Ahorro.proponer(todas, cuantos, clima, palabra, semilla) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ahorro de prendas") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás") } },
            )
        },
    ) { margen ->
        Column(Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Arma los outfits de la semana con la menor cantidad de prendas.", color = MaterialTheme.colorScheme.secondary)
            Text("¿Cuántos outfits?", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (3..7).forEach { n -> FilterChip(selected = cuantos == n, onClick = { cuantos = n }, label = { Text("$n") }) }
            }
            Text("Clima (opcional)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Opciones.climas.forEach { c -> FilterChip(selected = clima == c, onClick = { clima = if (clima == c) null else c }, label = { Text(c) }) }
            }
            if (palabras.isNotEmpty()) {
                Text("Palabra clave (opcional)", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    palabras.forEach { w -> FilterChip(selected = palabra == w, onClick = { palabra = if (palabra == w) null else w }, label = { Text(w) }) }
                }
            }
            Text("Empieza", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = empiezaLunes, onClick = { empiezaLunes = true }, label = { Text("El lunes") })
                FilterChip(selected = !empiezaLunes, onClick = { empiezaLunes = false }, label = { Text("Mañana") })
            }
            Button(onClick = { proponer() }) { Text(if (propuesta == null) "Proponer semana" else "Volver a proponer con estos filtros") }

            propuesta?.let { p ->
                if (p.outfits.isNotEmpty()) {
                    Text("${p.outfits.size} outfits con ${p.prendas.size} prendas", style = MaterialTheme.typography.titleMedium)
                }
                p.aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    p.outfits.forEachIndexed { i, ropa ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Lienzo(ropa, false, fondoAutomatico(ropa, colores), Modifier.width(100.dp).aspectRatio(PROPORCION_LIENZO).clip(RoundedCornerShape(8.dp)))
                            Text(fmtDia.format(Date(Fechas.sumarDias(inicio, i))), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                if (p.outfits.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { semilla += 1; proponer() }) { Text("Otra propuesta") }
                        Button(onClick = {
                            alcance.launch {
                                p.outfits.forEachIndexed { i, ropa ->
                                    val dia = Fechas.sumarDias(inicio, i)
                                    closet.agendar(dia, "Ahorro · ${fmtDia.format(Date(dia))}", ropa.map { it.id })
                                }
                                Toast.makeText(context, "Agendado en tu calendario", Toast.LENGTH_SHORT).show()
                                alVolver()
                            }
                        }) { Text("Agendar") }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
