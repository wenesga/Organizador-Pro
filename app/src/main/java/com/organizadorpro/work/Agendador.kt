package com.organizadorpro.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.organizadorpro.MainActivity
import com.organizadorpro.R
import com.organizadorpro.data.Configuracao
import com.organizadorpro.data.Organizador
import com.organizadorpro.data.Repositorio
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val TRABALHO = "organizar_diario"
private const val CANAL = "organizacao"

object Agendador {
    /** Marca a próxima execução no horário escolhido, ou cancela se o automático estiver desligado. */
    fun atualizar(contexto: Context, c: Configuracao) {
        val wm = WorkManager.getInstance(contexto)
        if (!c.automatico) {
            wm.cancelUniqueWork(TRABALHO)
            return
        }
        val agora = Calendar.getInstance()
        val alvo = (agora.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, c.hora); set(Calendar.MINUTE, c.minuto)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (!after(agora)) add(Calendar.DAY_OF_MONTH, 1)
        }
        val pedido = OneTimeWorkRequestBuilder<TrabalhoOrganizar>()
            .setInitialDelay(alvo.timeInMillis - agora.timeInMillis, TimeUnit.MILLISECONDS)
            .build()
        wm.enqueueUniqueWork(TRABALHO, ExistingWorkPolicy.REPLACE, pedido)
    }
}

class TrabalhoOrganizar(contexto: Context, params: WorkerParameters) : CoroutineWorker(contexto, params) {
    override suspend fun doWork(): Result {
        val repo = Repositorio(applicationContext)
        val config = repo.config()
        if (Environment.isExternalStorageManager()) {
            val r = Organizador(applicationContext).organizar(config)
            repo.salvarResultado(r)
            if (config.notificar && r.total > 0) notificar(applicationContext, r.total)
        }
        Agendador.atualizar(applicationContext, config)
        return Result.success()
    }
}

fun notificar(contexto: Context, total: Int) {
    if (ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
    val nm = contexto.getSystemService(NotificationManager::class.java)
    nm.createNotificationChannel(NotificationChannel(CANAL, "Organização", NotificationManager.IMPORTANCE_LOW))
    val abrir = PendingIntent.getActivity(
        contexto, 0, Intent(contexto, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
    )
    val texto = if (total == 1) "1 arquivo organizado" else "$total arquivos organizados"
    val n = NotificationCompat.Builder(contexto, CANAL)
        .setSmallIcon(R.drawable.ic_notificacao)
        .setContentTitle(texto)
        .setContentIntent(abrir)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(contexto).notify(1, n)
}
