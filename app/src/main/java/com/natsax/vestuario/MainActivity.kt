package com.natsax.vestuario

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.natsax.vestuario.ui.agregar.AgregarPantalla
import com.natsax.vestuario.ui.biblioteca.BibliotecaPantalla
import com.natsax.vestuario.ui.outfit.OutfitPantalla
import com.natsax.vestuario.ui.outfit.OutfitViewModel
import com.natsax.vestuario.data.Outfit
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.natsax.vestuario.ui.ajustes.AjustesPantalla
import com.natsax.vestuario.ui.comun.LocalColores
import com.natsax.vestuario.data.Opciones
import androidx.compose.runtime.CompositionLocalProvider
import com.natsax.vestuario.ui.agregar.AgregarViewModel
import com.natsax.vestuario.ui.closet.ClosetPantalla
import com.natsax.vestuario.ui.comun.Proximamente
import com.natsax.vestuario.ui.detalle.DetallePantalla
import com.natsax.vestuario.ui.theme.VestuarioTema

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VestuarioApp
        setContent {
            VestuarioTema {
                val colores by app.closet.colores.collectAsStateWithLifecycle(Opciones.colores)
                CompositionLocalProvider(LocalColores provides colores) { Navegacion(app) }
            }
        }
    }
}

private enum class Pestana(val ruta: String, val titulo: String, val icono: ImageVector) {
    OUTFIT("outfit", "Arma tu outfit", Icons.Default.AutoAwesome),
    CLOSET("closet", "Clóset", Icons.Default.Checkroom),
    BIBLIOTECA("biblioteca", "Biblioteca", Icons.Default.Collections),
    CALENDARIO("calendario", "Calendario", Icons.Default.CalendarMonth),
    LISTAS("listas", "Listas", Icons.Default.Checklist),
}

@Composable
private fun Navegacion(app: VestuarioApp) {
    val nav = rememberNavController()
    val outfitVm: OutfitViewModel = viewModel(
        factory = viewModelFactory { initializer { OutfitViewModel(app.closet) } },
    )
    val todas by app.closet.prendas.collectAsStateWithLifecycle(emptyList())
    val outfits by app.closet.outfits.collectAsStateWithLifecycle(emptyList())
    val alcance = rememberCoroutineScope()
    fun irA(ruta: String) {
        nav.navigate(ruta) {
            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    fun abrirOutfit(o: Outfit) {
        outfitVm.cargar(o, todas)
        irA(Pestana.OUTFIT.ruta)
    }
    val entrada by nav.currentBackStackEntryAsState()
    val destino = entrada?.destination
    val mostrarBarra = Pestana.entries.any { p -> destino?.hierarchy?.any { it.route == p.ruta } == true }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    Pestana.entries.forEach { p ->
                        NavigationBarItem(
                            selected = destino?.hierarchy?.any { it.route == p.ruta } == true,
                            onClick = { irA(p.ruta) },
                            icon = { Icon(p.icono, contentDescription = null) },
                            label = { Text(p.titulo, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        },
    ) { margen ->
        val contenido = if (mostrarBarra) {
            Modifier.fillMaxSize().padding(margen).consumeWindowInsets(WindowInsets.navigationBars)
        } else {
            Modifier.fillMaxSize()
        }
        Box(contenido) {
            NavHost(nav, startDestination = Pestana.OUTFIT.ruta) {
                composable(Pestana.OUTFIT.ruta) {
                    OutfitPantalla(outfitVm, todas, outfits, alIrAlCloset = { irA(Pestana.CLOSET.ruta) })
                }
                composable(Pestana.CLOSET.ruta) {
                    ClosetPantalla(
                        prendas = todas,
                        alAgregar = { nav.navigate("agregar") },
                        alAbrir = { id -> nav.navigate("prenda/$id") },
                        alAjustes = { nav.navigate("ajustes") },
                    )
                }
                composable(Pestana.BIBLIOTECA.ruta) {
                    BibliotecaPantalla(
                        outfits = outfits,
                        todas = todas,
                        alAbrir = { abrirOutfit(it) },
                        alBorrar = { o -> alcance.launch { app.closet.borrarOutfit(o.id) } },
                    )
                }
                composable(Pestana.CALENDARIO.ruta) {
                    Proximamente(
                        Pestana.CALENDARIO.icono, "Calendario",
                        "Aquí verás lo que usaste cada día, agendarás outfits, harás el sorteo y el plan de Ahorro de prendas.",
                    )
                }
                composable(Pestana.LISTAS.ruta) {
                    Proximamente(
                        Pestana.LISTAS.icono, "Listas",
                        "Aquí estarán tu lista de Compras y tu lista de Limpieza.",
                    )
                }
                composable("ajustes") {
                    AjustesPantalla(app.closet, app.respaldo, alVolver = { nav.popBackStack() })
                }
                composable("agregar") {
                    val vm: AgregarViewModel = viewModel(
                        factory = viewModelFactory { initializer { AgregarViewModel(app.closet, app.quitarFondo) } },
                    )
                    AgregarPantalla(vm, alSalir = { nav.popBackStack() })
                }
                composable(
                    "prenda/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { e ->
                    val id = e.arguments?.getLong("id") ?: 0L
                    val flujo = remember(id) { app.closet.prenda(id) }
                    val prenda by flujo.collectAsStateWithLifecycle(null)
                    DetallePantalla(prenda, app.closet, alVolver = { nav.popBackStack() }, alAbrirOutfit = { abrirOutfit(it) })
                }
            }
        }
    }
}
