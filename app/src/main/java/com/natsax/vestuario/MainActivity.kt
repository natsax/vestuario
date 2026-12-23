package com.natsax.vestuario

import androidx.lifecycle.lifecycleScope
import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import com.natsax.vestuario.avisos.Avisos
import com.natsax.vestuario.ui.calendario.AhorroPantalla
import com.natsax.vestuario.ui.calendario.CalendarioPantalla
import com.natsax.vestuario.ui.calendario.OlvidadasPantalla
import com.natsax.vestuario.ui.listas.ListasPantalla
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
import com.natsax.vestuario.ui.biblioteca.BasicoPantalla
import com.natsax.vestuario.data.Basicos
import com.natsax.vestuario.ui.biblioteca.InspiracionPantalla
import com.natsax.vestuario.ui.biblioteca.copiarFotoInspiracion
import com.natsax.vestuario.ui.detalle.SugerenciasPantalla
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
    /** Pantalla a abrir cuando se toca un aviso. */
    private val abrir = mutableStateOf<String?>(null)

    private val pedirPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VestuarioApp
        abrir.value = intent?.getStringExtra(Avisos.EXTRA_ABRIR)
        if (!app.preferencias.mayusculasListas) {
            lifecycleScope.launch { app.closet.ponerMayusculas(); app.preferencias.mayusculasListas = true }
        }
        if (Build.VERSION.SDK_INT >= 33 && !app.preferencias.pidioPermisoAvisos) {
            app.preferencias.pidioPermisoAvisos = true
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            VestuarioTema {
                val colores by app.closet.colores.collectAsStateWithLifecycle(Opciones.colores)
                CompositionLocalProvider(LocalColores provides colores) {
                    Navegacion(app, abrir.value) { abrir.value = null }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        abrir.value = intent.getStringExtra(Avisos.EXTRA_ABRIR)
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
private fun Navegacion(app: VestuarioApp, abrir: String?, alAbrir: () -> Unit) {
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
    val usos by app.closet.usos.collectAsStateWithLifecycle(emptyList())
    val agenda by app.closet.agenda.collectAsStateWithLifecycle(emptyList())
    val compras by app.closet.compras.collectAsStateWithLifecycle(emptyList())
    val meses by app.preferencias.mesesOlvidada.collectAsStateWithLifecycle()
    val descartadas by app.preferencias.descartadas.collectAsStateWithLifecycle()
    val ocultos by app.preferencias.basicosOcultos.collectAsStateWithLifecycle()
    val inspiraciones by app.closet.inspiraciones.collectAsStateWithLifecycle(emptyList())
    val tipos by app.closet.tipos.collectAsStateWithLifecycle(Opciones.tipos)
    val olvidadas = app.closet.olvidadas(todas, meses)
    LaunchedEffect(abrir) {
        when (abrir) {
            Avisos.ABRIR_OLVIDADAS -> nav.navigate("olvidadas")
            Avisos.ABRIR_CALENDARIO -> irA(Pestana.CALENDARIO.ruta)
        }
        if (abrir != null) alAbrir()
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
                    OutfitPantalla(
                        outfitVm, todas, outfits,
                        descartadas = descartadas,
                        alDescartar = { app.preferencias.descartar(it) },
                        alIrAlCloset = { irA(Pestana.CLOSET.ruta) },
                    )
                }
                composable(Pestana.CLOSET.ruta) {
                    ClosetPantalla(
                        todas = todas,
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
                        alAbrirBasico = { id -> nav.navigate("basico/$id") },
                        ocultos = ocultos,
                        inspiraciones = inspiraciones,
                        alSubirInspiracion = { uri ->
                            alcance.launch {
                                runCatching {
                                    val foto = copiarFotoInspiracion(app, uri)
                                    app.closet.agregarInspiracion(foto, "Inspiración ${inspiraciones.size + 1}")
                                }.onSuccess { id -> nav.navigate("inspiracion/$id") }
                            }
                        },
                        alAbrirInspiracion = { id -> nav.navigate("inspiracion/$id") },
                    )
                }
                composable(Pestana.CALENDARIO.ruta) {
                    CalendarioPantalla(
                        closet = app.closet, todas = todas, outfits = outfits, usos = usos, agenda = agenda,
                        olvidadas = olvidadas.size,
                        alSortear = { outfitVm.sortear(todas); irA(Pestana.OUTFIT.ruta) },
                        alAhorro = { nav.navigate("ahorro") },
                        alOlvidadas = { nav.navigate("olvidadas") },
                    )
                }
                composable(Pestana.LISTAS.ruta) {
                    ListasPantalla(
                        closet = app.closet, compras = compras, todas = todas,
                        alDarDeAlta = { nav.navigate("agregar") },
                        alAbrirPrenda = { id -> nav.navigate("prenda/$id") },
                    )
                }
                composable("olvidadas") {
                    OlvidadasPantalla(
                        olvidadas = olvidadas, meses = meses, closet = app.closet,
                        alArmar = { p ->
                            outfitVm.empezarDeCero(todas)
                            outfitVm.agregar(p, todas)
                            irA(Pestana.OUTFIT.ruta)
                        },
                        alVolver = { nav.popBackStack() },
                    )
                }
                composable(
                    "basico/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { e ->
                    val b = Basicos.porId(e.arguments?.getString("id").orEmpty())
                    if (b == null) {
                        LaunchedEffect(Unit) { nav.popBackStack() }
                    } else {
                        BasicoPantalla(
                            basico = b, todas = todas, compras = compras, closet = app.closet,
                            oculto = b.id in ocultos,
                            alOcultar = { si -> app.preferencias.ocultarBasico(b.id, si); if (si) nav.popBackStack() },
                            alArmar = { prendas ->
                                outfitVm.cargarPrendas(prendas, todas)
                                irA(Pestana.OUTFIT.ruta)
                            },
                            alVolver = { nav.popBackStack() },
                        )
                    }
                }
                composable(
                    "sugerir/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { e ->
                    val id = e.arguments?.getLong("id") ?: 0L
                    val p = todas.firstOrNull { it.id == id }
                    if (p != null) {
                        SugerenciasPantalla(
                            prenda = p, todas = todas,
                            descartadas = descartadas,
                            alDescartar = { app.preferencias.descartar(it) },
                            alArmar = { combo ->
                                outfitVm.cargarPrendas(combo, todas)
                                irA(Pestana.OUTFIT.ruta)
                            },
                            alAbrirBasico = { bid -> nav.navigate("basico/$bid") },
                            alVolver = { nav.popBackStack() },
                        )
                    }
                }
                composable(
                    "inspiracion/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.LongType }),
                ) { e ->
                    val id = e.arguments?.getLong("id") ?: 0L
                    inspiraciones.firstOrNull { it.id == id }?.let { ins ->
                        InspiracionPantalla(
                            inspiracion = ins, todas = todas, tipos = tipos, compras = compras, closet = app.closet,
                            alArmar = { prendas ->
                                outfitVm.cargarPrendas(prendas, todas)
                                irA(Pestana.OUTFIT.ruta)
                            },
                            alVolver = { nav.popBackStack() },
                        )
                    }
                }
                composable("ahorro") {
                    AhorroPantalla(todas, app.closet, alVolver = { nav.popBackStack() })
                }
                composable("ajustes") {
                    AjustesPantalla(app.closet, app.respaldo, app.preferencias, alVolver = { nav.popBackStack() })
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
                    DetallePantalla(
                        prenda, app.closet, alVolver = { nav.popBackStack() }, alAbrirOutfit = { abrirOutfit(it) },
                        alSugerir = { pid -> nav.navigate("sugerir/$pid") },
                    )
                }
            }
        }
    }
}
