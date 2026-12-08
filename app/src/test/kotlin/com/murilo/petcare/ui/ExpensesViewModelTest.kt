package com.murilo.petcare.ui

import com.murilo.petcare.MainDispatcherRule
import com.murilo.petcare.data.local.ExpenseEntity
import com.murilo.petcare.data.remote.dto.ExpenseRequest
import com.murilo.petcare.data.repository.ExpenseRepository
import com.murilo.petcare.data.repository.PetRepository
import com.murilo.petcare.ui.expenses.ExpensesViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class ExpensesViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private fun expense(id: String, date: LocalDate, amount: Double) =
        ExpenseEntity(id, null, null, "d$id", amount, "FOOD", date.toString(), false)

    private val pets = mockk<PetRepository> { every { myPets } returns emptyFlow() }

    private fun repo(list: List<ExpenseEntity> = emptyList()) = mockk<ExpenseRepository> {
        every { expenses } returns flowOf(list)
        coEvery { refresh() } returns Result.success(Unit)
    }

    @Test
    fun `total do mes soma so gastos do mes corrente`() = runTest {
        val today = LocalDate.now()
        val repo = repo(
            listOf(
                expense("1", today, 10.0),
                expense("2", today, 5.5),
                expense("3", today.minusMonths(1), 100.0),
            ),
        )

        val vm = ExpensesViewModel(repo, pets)

        assertEquals(15.5, vm.monthTotal.first { it > 0 }, 0.001)
    }

    @Test
    fun `falha ao criar expoe o erro e libera o busy`() {
        val repo = repo()
        coEvery { repo.create(any()) } returns Result.failure(Exception("Erro no servidor (HTTP 500)"))
        val vm = ExpensesViewModel(repo, pets)

        vm.create(ExpenseRequest("Ração", 10.0, "FOOD", "2026-01-01"))

        assertEquals("Erro no servidor (HTTP 500)", vm.error.value)
        assertEquals(false, vm.busy.value)
    }

    @Test
    fun `excluir delega ao repositorio`() {
        val repo = repo()
        coEvery { repo.delete("9") } returns Result.success(Unit)
        val vm = ExpensesViewModel(repo, pets)

        vm.delete("9")

        coVerify(exactly = 1) { repo.delete("9") }
    }
}
