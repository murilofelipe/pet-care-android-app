package com.murilo.petcare.reminders

import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import com.murilo.petcare.ui.common.Labels
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/*
 * Lógica pura dos lembretes locais (testada na JVM). A data de referência é
 * sempre passada; nada aqui conhece Android.
 */

/** Notifica o que já venceu ou vence em até este número de dias. */
const val ANTECEDENCIA_DIAS = 3L

private val DIA_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

data class Lembrete(val chave: String, val notificationId: Int, val texto: String)

/** Identidade da notificação: remarcar a próxima dose gera uma chave nova (e portanto um novo aviso). */
fun chaveDe(item: UpcomingHealthDto): String = "${item.recordId}|${item.nextDueDate}"

/** "Vacina de Rex: vence em 15/07" / "venceu em 05/07"; null se a data não puder ser lida. */
fun textoDo(item: UpcomingHealthDto, hoje: LocalDate): String? {
    val due = runCatching { LocalDate.parse(item.nextDueDate.trim()) }.getOrNull() ?: return null
    val verbo = if (due.isBefore(hoje)) "venceu" else "vence"
    return "${Labels.healthType(item.type)} de ${item.petName ?: "seu pet"}: $verbo em ${due.format(DIA_MES)}"
}

/** O que notificar agora: vencidos ou até [ANTECEDENCIA_DIAS], ainda não avisados. */
fun selecionar(items: List<UpcomingHealthDto>, hoje: LocalDate, jaNotificados: Set<String>): List<Lembrete> =
    items.mapNotNull { item ->
        val due = runCatching { LocalDate.parse(item.nextDueDate.trim()) }.getOrNull() ?: return@mapNotNull null
        val chave = chaveDe(item)
        if (ChronoUnit.DAYS.between(hoje, due) > ANTECEDENCIA_DIAS || chave in jaNotificados) return@mapNotNull null
        Lembrete(chave, chave.hashCode(), textoDo(item, hoje) ?: return@mapNotNull null)
    }

/** Guarda só o que ainda consta na lista do servidor (+ o recém-avisado): entradas antigas somem. */
fun atualizarNotificados(
    anteriores: Set<String>,
    items: List<UpcomingHealthDto>,
    novos: List<Lembrete>,
): Set<String> {
    val atuais = items.map(::chaveDe).toSet()
    return (anteriores intersect atuais) + novos.map { it.chave }
}
