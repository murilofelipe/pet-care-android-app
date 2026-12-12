package com.murilo.petcare.reminders

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val store: ReminderStore,
) {
    /** Idempotente (KEEP): chamar a cada abertura do app não reinicia o relógio do trabalho. */
    fun agendar() {
        val pedido = PeriodicWorkRequestBuilder<HealthReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, pedido)
    }

    /** Logout: para o trabalho e esquece o que foi avisado (o próximo usuário começa do zero). */
    fun cancelar() {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        store.limpar()
    }

    private companion object {
        const val WORK_NAME = "lembretes-saude"
    }
}
