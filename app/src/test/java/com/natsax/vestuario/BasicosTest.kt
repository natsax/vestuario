package com.natsax.vestuario

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.natsax.vestuario.data.Basicos
import com.natsax.vestuario.data.Opciones
import com.natsax.vestuario.ui.biblioteca.dibujarBasico
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Revisa que los básicos usen tipos y colores que existen, y dibuja cada uno a PNG. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BasicosTest {

    @Test
    fun tiposYColoresExisten() {
        val tipos = Opciones.tipos.map { it.nombre }.toSet()
        val colores = Opciones.colores.map { it.nombre }.toSet()
        Basicos.todos.forEach { b ->
            b.piezas.forEach { p ->
                assertTrue("${b.id}: tipo ${p.tipo}", p.tipo in tipos)
                assertTrue("${b.id}: color ${p.color}", p.color in colores)
            }
        }
        assertTrue(Basicos.todos.map { it.id }.toSet().size == Basicos.todos.size)
    }

    @Test
    fun dibujarTodos() {
        val dir = File("build/basicos").apply { mkdirs() }
        // Hoja con todos en miniatura, para revisarlos de un vistazo
        val cols = 6
        val w = 240
        val h = 300
        val filas = (Basicos.todos.size + cols - 1) / cols
        val hoja = ImageBitmap(w * cols, h * filas)
        val lienzoHoja = Canvas(hoja)
        Basicos.todos.forEachIndexed { i, b ->
            lienzoHoja.save()
            lienzoHoja.translate(((i % cols) * w).toFloat(), ((i / cols) * h).toFloat())
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, lienzoHoja, Size(w.toFloat(), h.toFloat())) {
                dibujarBasico(b, Opciones.colores)
            }
            lienzoHoja.restore()
        }
        File(dir, "hoja.png").outputStream().use {
            hoja.asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
        }
        Basicos.todos.forEach { b ->
            val img = ImageBitmap(480, 600)
            CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(img), Size(480f, 600f)) {
                dibujarBasico(b, Opciones.colores)
            }
            File(dir, "${b.id}.png").outputStream().use {
                img.asAndroidBitmap().compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
