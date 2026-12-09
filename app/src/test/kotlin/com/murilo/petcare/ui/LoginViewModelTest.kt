package com.murilo.petcare.ui

import com.murilo.petcare.MainDispatcherRule
import com.murilo.petcare.data.auth.Session
import com.murilo.petcare.data.repository.AuthRepository
import com.murilo.petcare.ui.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()

    private val auth = mockk<AuthRepository>()
    private val vm = LoginViewModel(auth)

    @Test
    fun `campos vazios nao chamam a API e mostram erro`() {
        vm.login()

        assertEquals("Informe e-mail/usuário e senha", vm.uiState.value.error)
        coVerify(exactly = 0) { auth.login(any(), any()) }
    }

    @Test
    fun `falha de login expoe a mensagem e encerra o loading`() {
        coEvery { auth.login("a@b.com", "x") } returns Result.failure(Exception("Credenciais inválidas"))
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("x")

        vm.login()

        assertEquals("Credenciais inválidas", vm.uiState.value.error)
        assertFalse(vm.uiState.value.loading)
    }

    @Test
    fun `login com sucesso nao deixa erro`() {
        coEvery { auth.login("a@b.com", "x") } returns
            Result.success(Session("t", "1", "Ana", "a@b.com", "USER"))
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("x")

        vm.login()

        assertNull(vm.uiState.value.error)
        coVerify(exactly = 1) { auth.login("a@b.com", "x") }
    }
}
