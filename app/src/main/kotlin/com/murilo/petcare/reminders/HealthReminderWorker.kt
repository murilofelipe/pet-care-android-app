package com.murilo.petcare.reminders

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.murilo.petcare.data.auth.TokenStore
import com.murilo.petcare.data.repository.PetRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

/**
 * Roda uma vez por dia: busca as próximas doses e notifica as vencidas ou que vencem
 * em até [ANTECEDENCIA_DIAS], uma única vez por (registro + data).
 */
@HiltWorker
class HealthReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val tokenStore: TokenStore,
    private val petRepository: PetRepository,
    private val store: ReminderStore,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Sem sessão não há o que consultar; terminar com sucesso evita retentativas inúteis
        if (tokenStore.currentToken() == null) return Result.success()

        val items = petRepository.listUpcomingHealth().getOrNull() ?: return Result.retry()

        val anteriores = store.notificados()
        // Se o usuário desligou as notificações, não consome os avisos: aparecem quando religar
        val novos = if (ReminderNotifier.podeNotificar(applicationContext)) {
            selecionar(items, LocalDate.now(), anteriores).also { lista ->
                lista.forEach { ReminderNotifier.notificar(applicationContext, it) }
            }
        } else {
            emptyList()
        }
        store.salvar(atualizarNotificados(anteriores, items, novos))
        return Result.success()
    }
}
