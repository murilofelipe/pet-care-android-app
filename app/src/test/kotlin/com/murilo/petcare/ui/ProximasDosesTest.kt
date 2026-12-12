package com.murilo.petcare.ui

import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import com.murilo.petcare.ui.upcoming.Urgencia
import com.murilo.petcare.ui.upcoming.classificar
import com.murilo.petcare.ui.upcoming.ordenadasPorVencimento
import com.murilo.petcare.ui.upcoming.rotuloPrazo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ProximasDosesTest {
    private val hoje = LocalDate.of(2026, 7, 10)

    @Test
    fun `classifica vencida, proxima e futura nas bordas`() {
        assertEquals(Urgencia.VENCIDA, classificar("2026-07-09", hoje))
        assertEquals(Urgencia.PROXIMA, classificar("2026-07-10", hoje))
        assertEquals(Urgencia.PROXIMA, classificar("2026-07-17", hoje)) // +7 dias
        assertEquals(Urgencia.FUTURA, classificar("2026-07-18", hoje)) // +8 dias
    }

    @Test
    fun `data ilegivel nao alarma`() {
        assertEquals(Urgencia.FUTURA, classificar("lixo", hoje))
        assertNull(rotuloPrazo("lixo", hoje))
    }

    @Test
    fun `rotulo em texto para vencida e proximos 7 dias`() {
        assertEquals("Vencida", rotuloPrazo("2026-07-09", hoje))
        assertEquals("Vence hoje", rotuloPrazo("2026-07-10", hoje))
        assertEquals("Vence em 1 dia", rotuloPrazo("2026-07-11", hoje))
        assertEquals("Vence em 7 dias", rotuloPrazo("2026-07-17", hoje))
        assertNull(rotuloPrazo("2026-07-18", hoje))
    }

    @Test
    fun `ordena por vencimento com data ilegivel no fim`() {
        fun item(id: String, due: String) =
            UpcomingHealthDto(recordId = id, petId = "p", type = "VACINA", description = "V10", nextDueDate = due)

        val ordem = listOf(item("c", "2026-09-01"), item("x", "lixo"), item("a", "2026-06-01"), item("b", "2026-07-20"))
            .ordenadasPorVencimento().map { it.recordId }

        assertEquals(listOf("a", "b", "c", "x"), ordem)
    }
}
