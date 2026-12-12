package com.murilo.petcare.ui.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.murilo.petcare.data.remote.dto.UpcomingHealthDto
import com.murilo.petcare.data.repository.PetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpcomingViewModel @Inject constructor(
    private val petRepository: PetRepository,
) : ViewModel() {

    private val _items = MutableStateFlow<List<UpcomingHealthDto>>(emptyList())
    val items: StateFlow<List<UpcomingHealthDto>> = _items.asStateFlow()

    private val _refreshing = MutableStateFlow(false)
    val refreshing: StateFlow<Boolean> = _refreshing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _refreshing.value = true
            petRepository.listUpcomingHealth()
                .onSuccess { _items.value = it.ordenadasPorVencimento() }
                .onFailure { _error.value = it.message }
            _refreshing.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
