package com.natsax.vestuario.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Quita el fondo de las fotos dentro del teléfono con ML Kit (sin internet
 * una vez descargado el modelo) y guarda las fotos en la memoria de la app.
 */
class QuitarFondo(private val context: Context) {

    private val segmentador = SubjectSegmentation.getClient(
        SubjectSegmenterOptions.Builder().enableForegroundBitmap().build()
    )

    private val carpeta: File get() = File(context.filesDir, "prendas").apply { mkdirs() }

    /** Lee la foto, la endereza y la reduce para no llenar la memoria. */
    suspend fun cargar(uri: Uri, ladoMax: Int = 1600): Bitmap = withContext(Dispatchers.IO) {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, limites) }
        var escala = 1
        while (maxOf(limites.outWidth, limites.outHeight) / (escala * 2) >= ladoMax) escala *= 2
        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        val bmp = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: error("No se pudo leer la foto")
        val giro = context.contentResolver.openInputStream(uri).use { input ->
            if (input == null) 0 else ExifInterface(input).rotationDegrees
        }
        if (giro == 0) bmp else Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(giro.toFloat()) }, true)
    }

    /** Devuelve la prenda recortada, sin fondo, o lanza un error. */
    suspend fun recortar(foto: Bitmap): Bitmap {
        val instalador = ModuleInstall.getClient(context)
        val disponible = instalador.areModulesAvailable(segmentador).await().areModulesAvailable()
        if (!disponible) {
            instalador.installModules(
                ModuleInstallRequest.newBuilder().addApi(segmentador).build()
            ).await()
        }
        val resultado = segmentador.process(InputImage.fromBitmap(foto, 0)).await()
        val sinFondo = resultado.foregroundBitmap ?: error("No se encontró la prenda en la foto")
        return withContext(Dispatchers.Default) { recortarBordes(sinFondo) }
    }

    /** Guarda la imagen como PNG (conserva la transparencia) y devuelve su ruta. */
    suspend fun guardar(imagen: Bitmap): String = withContext(Dispatchers.IO) {
        val archivo = File(carpeta, "${UUID.randomUUID()}.png")
        archivo.outputStream().use { imagen.compress(Bitmap.CompressFormat.PNG, 100, it) }
        archivo.absolutePath
    }

    /** Quita las orillas transparentes para que la prenda llene su recuadro. */
    private fun recortarBordes(bmp: Bitmap): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val pixeles = IntArray(w * h)
        bmp.getPixels(pixeles, 0, w, 0, 0, w, h)
        var izq = w; var der = -1; var arr = h; var aba = -1
        for (y in 0 until h) {
            val fila = y * w
            for (x in 0 until w) {
                if ((pixeles[fila + x] ushr 24) > 20) {
                    if (x < izq) izq = x
                    if (x > der) der = x
                    if (y < arr) arr = y
                    if (y > aba) aba = y
                }
            }
        }
        if (der < izq || aba < arr) error("No se encontró la prenda en la foto")
        val margen = 8
        izq = (izq - margen).coerceAtLeast(0)
        arr = (arr - margen).coerceAtLeast(0)
        der = (der + margen).coerceAtMost(w - 1)
        aba = (aba + margen).coerceAtMost(h - 1)
        return Bitmap.createBitmap(bmp, izq, arr, der - izq + 1, aba - arr + 1)
    }
}
