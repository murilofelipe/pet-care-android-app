package com.murilo.petcare

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.murilo.petcare.reminders.ReminderNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Implementa [Configuration.Provider] para o WorkManager criar workers pelo Hilt
 * (o inicializador automático dele está removido no manifesto).
 */
@HiltAndroidApp
class PetCareApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        ReminderNotifier.criarCanal(this)
    }
}
