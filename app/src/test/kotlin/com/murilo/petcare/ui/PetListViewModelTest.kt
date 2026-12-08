package com.murilo.petcare.ui

import com.murilo.petcare.MainDispatcherRule
import com.murilo.petcare.data.repository.PetRepository
import com.murilo.petcare.ui.pets.PetListViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class PetListViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val repo = mockk<PetRepository> {
        every { myPets } returns emptyFlow()
    }

    @Test
    fun `carrega ao iniciar e termina sem erro`() {
        coEvery { repo.refreshMyPets() } returns Result.success(Unit)

        val vm = PetListViewModel(repo)

        coVerify(exactly = 1) { repo.refreshMyPets() }
        assertFalse(vm.refreshing.value)
        assertNull(vm.error.value)
    }

    @Test
    fun `falha no refresh expoe o erro ate ser limpo`() {
        coEvery { repo.refreshMyPets() } returns Result.failure(Exception("Sem conexão"))

        val vm = PetListViewModel(repo)

        assertEquals("Sem conexão", vm.error.value)
        assertFalse(vm.refreshing.value)
        vm.clearError()
        assertNull(vm.error.value)
    }
}
