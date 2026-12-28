package com.natsax.vestuario.ui.calendario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.natsax.vestuario.data.Closet
import com.natsax.vestuario.data.Prenda
import com.natsax.vestuario.ui.listas.Miniatura
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OlvidadasPantalla(
    olvidadas: List<Prenda>,
    meses: Int,
    closet: Closet,
    alArmar: (Prenda) -> Unit,
    alVolver: () -> Unit,
) {
    val alcance = rememberCoroutineScope()
    val fmt = SimpleDateFormat("d MMM yyyy", Locale("es", "MX"))
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prendas olvidadas") },
                navigationIcon = { IconButton(onClick = alVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás") } },
            )
        },
    ) { margen ->
        LazyColumn(Modifier.padding(margen).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(
                    if (olvidadas.isEmpty()) "Ninguna prenda lleva más de $meses meses sin usarse. ¡Bien!"
                    else "Llevan más de $meses meses sin usarse. Puedes cambiar el plazo en Ajustes.",
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            items(olvidadas, key = { it.id }) { p ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Miniatura(p)
                            Column(Modifier.padding(start = 12.dp)) {
                                Text(p.clave, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    if (p.ultimoUso > 0) "Última vez: ${fmt.format(Date(p.ultimoUso))}"
                                    else "Nunca usada desde el ${fmt.format(Date(p.fechaRegistro))}",
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { alArmar(p) }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Armar outfit") }
                            OutlinedButton(onClick = { alcance.launch { closet.mandarALimpieza(p) } }, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("A Limpieza") }
                        }
                        TextButton(onClick = { alcance.launch { closet.posponerAlarma(p, 3) } }) { Text("Avisarme en 3 meses") }
                    }
                }
            }
        }
    }
}
