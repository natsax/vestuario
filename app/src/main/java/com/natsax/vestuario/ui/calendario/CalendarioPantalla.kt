package com.natsax.vestuario.ui.calendario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.natsax.vestuario.data.Agendado
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Fechas
import com.natsax.vestuario.data.Outfit
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.data.Uso
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.ui.listas.Miniatura
import com.natsax.vestuario.ui.outfit.Lienzo
import com.natsax.vestuario.ui.outfit.PROPORCION_LIENZO
import com.natsax.vestuario.ui.outfit.fondoAutomatico
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val es = Locale("es", "MX")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioPantalla(
    closet: Closet,
    todas: List<Prenda>,
    outfits: List<Outfit>,
    usos: List<Uso>,
    agenda: List<Agendado>,
    olvidadas: Int,
    alSortear: () -> Unit,
    alAhorro: () -> Unit,
    alOlvidadas: () -> Unit,
) {
    var mes by rememberSaveable { mutableLongStateOf(primerDiaDelMes(System.currentTimeMillis())) }
    var diaAbierto by rememberSaveable { mutableStateOf<Long?>(null) }
    val hoy = Fechas.inicioDelDia()
    val diasConUso = usos.map { Fechas.inicioDelDia(it.fecha) }.toSet()
    val diasAgendados = agenda.map { it.dia }.toSet()

    Scaffold(topBar = { TopAppBar(title = { Text("Calendario") }) }) { margen ->
        Column(Modifier.padding(margen).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = alSortear, label = { Text("Sortéame uno") }, leadingIcon = { Icon(Icons.Default.Casino, null) })
                AssistChip(onClick = alAhorro, label = { Text("Ahorro de prendas") }, leadingIcon = { Icon(Icons.Default.Savings, null) })
            }
            AssistChip(
                onClick = alOlvidadas,
                label = { Text(if (olvidadas == 0) "Sin prendas olvidadas" else "Prendas olvidadas: $olvidadas") },
                leadingIcon = { Icon(Icons.Default.HourglassBottom, null) },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { mes = sumarMeses(mes, -1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Mes anterior") }
                Text(
                    SimpleDateFormat("MMMM yyyy", es).format(Date(mes)).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { mes = sumarMeses(mes, 1) }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Mes siguiente") }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }
            val c = Calendar.getInstance().apply { timeInMillis = mes }
            val diasMes = c.getActualMaximum(Calendar.DAY_OF_MONTH)
            val hueco = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7 // lunes = 0
            val celdas = (0 until hueco).map { null } + (1..diasMes).map { Fechas.sumarDias(mes, it - 1) }
            celdas.chunked(7).forEach { semana ->
                Row(Modifier.fillMaxWidth()) {
                    semana.forEach { dia ->
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp), contentAlignment = Alignment.Center) {
                            if (dia != null) {
                                val esHoy = dia == hoy
                                Column(
                                    Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp))
                                        .then(if (esHoy) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)) else Modifier)
                                        .clickable { diaAbierto = dia },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        Calendar.getInstance().apply { timeInMillis = dia }.get(Calendar.DAY_OF_MONTH).toString(),
                                        fontWeight = if (esHoy) FontWeight.Bold else null,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (dia in diasConUso) Punto(Color(0xFF4C8C4A))
                                        if (dia in diasAgendados) Punto(MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                    repeat(7 - semana.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Punto(Color(0xFF4C8C4A)); Text("  Lo que usaste    ", style = MaterialTheme.typography.labelSmall)
                Punto(MaterialTheme.colorScheme.primary); Text("  Outfit agendado", style = MaterialTheme.typography.labelSmall)
            }
            Text(
                "Toca un día para ver lo que usaste o agendar un outfit. El día que tengas uno agendado te llega un recordatorio a las 8 de la mañana.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    diaAbierto?.let { dia ->
        ModalBottomSheet(onDismissRequest = { diaAbierto = null }) {
            Dia(dia, closet, todas, outfits, usos.filter { Fechas.inicioDelDia(it.fecha) == dia }, agenda.filter { it.dia == dia })
        }
    }
}

@Composable
private fun Punto(color: Color) {
    Box(Modifier.size(6.dp).clip(CircleShape).background(color))
}

@Composable
private fun Dia(
    dia: Long,
    closet: Closet,
    todas: List<Prenda>,
    outfits: List<Outfit>,
    usos: List<Uso>,
    agendados: List<Agendado>,
) {
    val alcance = rememberCoroutineScope()
    val hoy = Fechas.inicioDelDia()
    val porId = todas.associateBy { it.id }
    val colores = LocalColores.current
    var elegir by remember { mutableStateOf<String?>(null) } // "agendar" o "anotar"

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            SimpleDateFormat("EEEE d 'de' MMMM", es).format(Date(dia)).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.titleLarge,
        )
        if (agendados.isNotEmpty()) {
            Text("Agendado", style = MaterialTheme.typography.titleSmall)
            agendados.forEach { a ->
                val prendas = a.idsPrendas.mapNotNull { porId[it] }
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Lienzo(prendas, false, fondoAutomatico(prendas, colores), Modifier.width(90.dp).aspectRatio(PROPORCION_LIENZO).clip(RoundedCornerShape(8.dp)))
                        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                            Text(a.nombre, style = MaterialTheme.typography.titleSmall)
                            Text(if (a.usado) "Ya lo usaste" else "${prendas.size} prendas", color = MaterialTheme.colorScheme.secondary)
                            if (!a.usado && dia <= hoy) {
                                Button(onClick = { alcance.launch { closet.confirmarAgendado(a.id) } }) { Text("Lo usé") }
                            }
                        }
                        IconButton(onClick = { alcance.launch { closet.quitarAgendado(a.id) } }) { Icon(Icons.Default.Delete, "Quitar") }
                    }
                }
            }
        }
        if (usos.isNotEmpty()) {
            Text("Lo que usaste", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                usos.mapNotNull { porId[it.prendaId] }.distinctBy { it.id }.take(6).forEach { p ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Miniatura(p)
                        Text(p.clave, fontSize = 10.sp)
                    }
                }
            }
        }
        if (agendados.isEmpty() && usos.isEmpty()) {
            Text("No hay nada este día.", color = MaterialTheme.colorScheme.secondary)
        }
        HorizontalDivider()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (dia >= hoy) Button(onClick = { elegir = "agendar" }) { Text("Agendar outfit") }
            if (dia <= hoy) OutlinedButton(onClick = { elegir = "anotar" }) { Text("Anotar lo que usé") }
        }
        if (elegir != null) {
            Text(
                if (outfits.isEmpty()) "Primero guarda outfits en la Biblioteca." else "Elige un outfit de tu Biblioteca:",
                color = MaterialTheme.colorScheme.secondary,
            )
            outfits.forEach { o ->
                TextButton(onClick = {
                    val accion = elegir
                    elegir = null
                    alcance.launch {
                        if (accion == "agendar") {
                            closet.agendar(dia, o.nombre, o.idsPrendas.filter { it in porId }, o.id)
                        } else {
                            val fecha = if (dia == hoy) System.currentTimeMillis() else dia + 12 * 60 * 60 * 1000
                            closet.registrarUso(o.idsPrendas.mapNotNull { porId[it] }, o.id, fecha)
                        }
                    }
                }) { Text("${o.nombre} · ${o.estilo}") }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

private fun primerDiaDelMes(ms: Long): Long = Calendar.getInstance().apply {
    timeInMillis = Fechas.inicioDelDia(ms); set(Calendar.DAY_OF_MONTH, 1)
}.timeInMillis

private fun sumarMeses(mes: Long, n: Int): Long = Calendar.getInstance().apply {
    timeInMillis = mes; add(Calendar.MONTH, n); set(Calendar.DAY_OF_MONTH, 1)
}.timeInMillis
