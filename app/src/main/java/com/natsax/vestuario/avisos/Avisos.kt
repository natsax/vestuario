package com.natsax.vestuario.avisos

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.natsax.vestuario.MainActivity
import com.natsax.vestuario.R
import com.natsax.vestuario.VestuarioApp
import com.natsax.vestuario.data.Fechas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Recordatorio de la mañana y alarma de prendas olvidadas. */
object Avisos {
    const val CANAL_MANANA = "manana"
    const val CANAL_OLVIDADAS = "olvidadas"
    const val EXTRA_ABRIR = "abrir"
    const val ABRIR_OLVIDADAS = "olvidadas"
    const val ABRIR_CALENDARIO = "calendario"
    private const val HORA = 8

    fun crearCanales(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CANAL_MANANA, "Outfit del día", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Recordatorio en la mañana del outfit que agendaste"
            },
        )
        nm.createNotificationChannel(
            NotificationChannel(CANAL_OLVIDADAS, "Prendas olvidadas", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Aviso cuando una prenda lleva mucho tiempo sin usarse"
            },
        )
    }

    /** Revisión diaria cerca de las 8 de la mañana. */
    fun programar(context: Context) {
        val ahora = Calendar.getInstance()
        val siguiente = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, HORA); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
            if (before(ahora)) add(Calendar.DAY_OF_MONTH, 1)
        }
        val pedido = PeriodicWorkRequestBuilder<RevisionDiaria>(24, TimeUnit.HOURS)
            .setInitialDelay(siguiente.timeInMillis - ahora.timeInMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("revision_diaria", ExistingPeriodicWorkPolicy.UPDATE, pedido)
    }

    fun puedeAvisar(context: Context) =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun abrirApp(context: Context, destino: String, codigo: Int) = PendingIntent.getActivity(
        context, codigo,
        Intent(context, MainActivity::class.java).putExtra(EXTRA_ABRIR, destino).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    @android.annotation.SuppressLint("MissingPermission")
    suspend fun revisar(context: Context) {
        if (!puedeAvisar(context)) return
        val app = context.applicationContext as VestuarioApp
        val nm = NotificationManagerCompat.from(context)

        // Outfits agendados para hoy
        app.closet.agendaDeHoy().filter { !it.usado }.forEach { a ->
            val usar = PendingIntent.getBroadcast(
                context, a.id.toInt(),
                Intent(context, LoUseReceptor::class.java).putExtra(LoUseReceptor.EXTRA_ID, a.id),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            nm.notify(
                1000 + a.id.toInt(),
                NotificationCompat.Builder(context, CANAL_MANANA)
                    .setSmallIcon(R.drawable.ic_aviso)
                    .setContentTitle("Hoy toca: ${a.nombre}")
                    .setContentText("Tu outfit agendado para hoy. Cuando te lo pongas, toca “Lo usé”.")
                    .setContentIntent(abrirApp(context, ABRIR_CALENDARIO, 1))
                    .addAction(0, "Lo usé", usar)
                    .setAutoCancel(true)
                    .build(),
            )
        }

        // Prendas olvidadas: como máximo un aviso por semana, con todas juntas
        val prefs = app.preferencias
        if (System.currentTimeMillis() - prefs.ultimoAvisoOlvidadas < 7 * Fechas.DIA_MS) return
        val meses = prefs.mesesOlvidada.value
        val olvidadas = app.closet.olvidadas(app.closet.listaPrendas(), meses)
        if (olvidadas.isEmpty()) return
        val plazo = if (meses % 12 == 0) "${meses / 12} año${if (meses > 12) "s" else ""}" else "$meses meses"
        nm.notify(
            2000,
            NotificationCompat.Builder(context, CANAL_OLVIDADAS)
                .setSmallIcon(R.drawable.ic_aviso)
                .setContentTitle(if (olvidadas.size == 1) "1 prenda lleva más de $plazo sin usarse" else "${olvidadas.size} prendas llevan más de $plazo sin usarse")
                .setContentText(olvidadas.take(5).joinToString(", ") { it.clave } + ". Ármales un outfit o mándalas a Limpieza.")
                .setContentIntent(abrirApp(context, ABRIR_OLVIDADAS, 2))
                .setAutoCancel(true)
                .build(),
        )
        prefs.ultimoAvisoOlvidadas = System.currentTimeMillis()
    }
}

class RevisionDiaria(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        Avisos.revisar(applicationContext)
        return Result.success()
    }
}

/** Botón "Lo usé" del recordatorio de la mañana. */
class LoUseReceptor : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0)
        val pendiente = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                (context.applicationContext as VestuarioApp).closet.confirmarAgendado(id)
                NotificationManagerCompat.from(context).cancel(1000 + id.toInt())
            } finally {
                pendiente.finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "agendado"
    }
}
