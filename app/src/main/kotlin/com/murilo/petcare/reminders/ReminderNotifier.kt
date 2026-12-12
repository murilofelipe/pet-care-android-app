package com.murilo.petcare.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.murilo.petcare.MainActivity
import com.murilo.petcare.R

/** Canal e publicação das notificações de lembrete de saúde. */
object ReminderNotifier {
    const val CHANNEL_ID = "lembretes_saude"
    const val EXTRA_ABRIR_PROXIMAS = "abrir_proximas_doses"

    /** minSdk 26: canais sempre existem. Chamado no Application. */
    fun criarCanal(context: Context) {
        val canal = NotificationChannel(CHANNEL_ID, "Lembretes de saúde", NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = "Vacinas e retornos vencidos ou prestes a vencer" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    /** false quando o usuário negou a permissão (Android 13+) ou desligou as notificações do app. */
    fun podeNotificar(context: Context): Boolean {
        val permitido = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permitido && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun notificar(context: Context, lembrete: Lembrete) {
        if (!podeNotificar(context)) return
        val abrir = Intent(context, MainActivity::class.java)
            .putExtra(EXTRA_ABRIR_PROXIMAS, true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendente = PendingIntent.getActivity(
            context, lembrete.notificationId, abrir,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notificacao = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lembrete)
            .setContentTitle("Lembrete de saúde")
            .setContentText(lembrete.texto)
            .setContentIntent(pendente)
            .setAutoCancel(true)
            .build()
        // Permissão já conferida em podeNotificar
        @Suppress("MissingPermission")
        NotificationManagerCompat.from(context).notify(lembrete.notificationId, notificacao)
    }
}
