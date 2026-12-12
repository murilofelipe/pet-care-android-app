package com.murilo.petcare.reminders

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Chaves (recordId|nextDueDate) já notificadas, para não repetir o aviso todo dia. */
@Singleton
class ReminderStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("petcare_lembretes", Context.MODE_PRIVATE)

    fun notificados(): Set<String> = prefs.getStringSet(KEY, emptySet()).orEmpty().toSet()

    fun salvar(chaves: Set<String>) = prefs.edit().putStringSet(KEY, chaves).apply()

    fun limpar() = prefs.edit().clear().apply()

    private companion object {
        const val KEY = "notificados"
    }
}
