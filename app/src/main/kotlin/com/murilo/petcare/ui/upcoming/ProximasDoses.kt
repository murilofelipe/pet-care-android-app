package com.murilo.petcare.ui.upcoming

import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/*
 * Lógica pura da tela "Próximas doses". A data de referência é sempre passada
 * (nunca LocalDate.now() aqui dentro) para ser testada na JVM.
 */

/** Janela, em dias, em que um vencimento aparece como "Vence em N dias". */
const val JANELA_PROXIMA_DIAS = 7L

enum class Urgencia { VENCIDA, PROXIMA, FUTURA }

private fun diasAte(nextDueDate: String, hoje: LocalDate): Long? =
    runCatching { ChronoUnit.DAYS.between(hoje, LocalDate.parse(nextDueDate.trim())) }.getOrNull()

/** Data inválida → [Urgencia.FUTURA] (não alarma por um dado que não dá para ler). */
fun classificar(nextDueDate: String, hoje: LocalDate): Urgencia {
    val dias = diasAte(nextDueDate, hoje) ?: return Urgencia.FUTURA
    return when {
        dias < 0 -> Urgencia.VENCIDA
        dias <= JANELA_PROXIMA_DIAS -> Urgencia.PROXIMA
        else -> Urgencia.FUTURA
    }
}

/** Texto do destaque (nunca só cor); null quando o vencimento ainda está longe. */
fun rotuloPrazo(nextDueDate: String, hoje: LocalDate): String? {
    val dias = diasAte(nextDueDate, hoje) ?: return null
    return when {
        dias < 0 -> "Vencida"
        dias == 0L -> "Vence hoje"
        dias == 1L -> "Vence em 1 dia"
        dias <= JANELA_PROXIMA_DIAS -> "Vence em $dias dias"
        else -> null
    }
}

/** Mais urgente primeiro (as vencidas ficam no topo); data ilegível vai para o fim. */
fun List<UpcomingHealthDto>.ordenadasPorVencimento(): List<UpcomingHealthDto> =
    sortedBy { runCatching { LocalDate.parse(it.nextDueDate.trim()) }.getOrNull() ?: LocalDate.MAX }
