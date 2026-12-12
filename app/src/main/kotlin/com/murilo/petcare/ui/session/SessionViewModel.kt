package com.murilo.petcare.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.murilo.petcare.data.auth.Session
import com.murilo.petcare.data.auth.SessionEvents
import com.murilo.petcare.data.repository.AuthRepository
import com.murilo.petcare.reminders.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val session: Session) : SessionState
}

/** Decide entre tela de login e app autenticado, observando o TokenStore. */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    sessionEvents: SessionEvents,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    init {
        // 401 em chamada autenticada: limpa token e cache; o estado vira LoggedOut e mostra o login
        viewModelScope.launch { sessionEvents.expired.collect { authRepository.logout() } }
        // Lembretes de saúde só existem com sessão; cobre login, abertura do app, logout e 401
        viewModelScope.launch {
            authRepository.session.collect { if (it != null) reminderScheduler.agendar() else reminderScheduler.cancelar() }
        }
    }

    val state: StateFlow<SessionState> = authRepository.session
        .map { session ->
            if (session == null) SessionState.LoggedOut else SessionState.LoggedIn(session)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}