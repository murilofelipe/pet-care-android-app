package com.murilo.petcare.reminders

import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LembreteSaudeTest {
    private val hoje = LocalDate.of(2026, 7, 10)

    private fun item(id: String, due: String, type: String = "VACINA", pet: String? = "Rex") =
        UpcomingHealthDto(recordId = id, petId = "p1", petName = pet, type = type, description = "V10", nextDueDate = due)

    @Test
    fun `texto de vencimento futuro e passado`() {
        assertEquals("Vacina de Rex: vence em 15/07", textoDo(item("a", "2026-07-15"), hoje))
        assertEquals("Vacina de Rex: vence em 10/07", textoDo(item("a", "2026-07-10"), hoje))
        assertEquals("Vacina de Rex: venceu em 05/07", textoDo(item("a", "2026-07-05"), hoje))
        assertEquals("Medicação de seu pet: vence em 11/07", textoDo(item("a", "2026-07-11", "MEDICACAO", null), hoje))
        assertNull(textoDo(item("a", "lixo"), hoje))
    }

    @Test
    fun `seleciona vencidos e ate 3 dias, ignora o que esta longe e data ilegivel`() {
        val itens = listOf(
            item("vencida", "2026-06-01"),
            item("limite", "2026-07-13"), // +3
            item("longe", "2026-07-14"), // +4
            item("ruim", "lixo"),
        )

        val r = selecionar(itens, hoje, emptySet())

        assertEquals(listOf("vencida|2026-06-01", "limite|2026-07-13"), r.map { it.chave })
    }

    @Test
    fun `nao repete quem ja foi notificado, mas remarcar a dose gera novo aviso`() {
        val ja = setOf("a|2026-07-11")

        assertTrue(selecionar(listOf(item("a", "2026-07-11")), hoje, ja).isEmpty())
        assertEquals(1, selecionar(listOf(item("a", "2026-07-12")), hoje, ja).size)
    }

    @Test
    fun `limpa notificados que sairam da lista e acrescenta os novos`() {
        val itens = listOf(item("a", "2026-07-11"), item("b", "2026-07-12"))
        val novos = selecionar(itens, hoje, setOf("a|2026-07-11"))

        val salvos = atualizarNotificados(setOf("a|2026-07-11", "velho|2026-01-01"), itens, novos)

        assertEquals(setOf("a|2026-07-11", "b|2026-07-12"), salvos)
    }
}
