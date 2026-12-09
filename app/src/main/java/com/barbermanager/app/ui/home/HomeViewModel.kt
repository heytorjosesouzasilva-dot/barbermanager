package com.barbermanager.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbermanager.app.data.model.Dashboard
import com.barbermanager.app.data.repository.Repository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val loading: Boolean = true,
    val data: Dashboard? = null,
    val error: String? = null
)

class HomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            Repository.dashboard().fold(
                onSuccess = { _state.value = HomeState(false, it, null) },
                onFailure = { e -> _state.update { it.copy(loading = false, data = null, error = e.message) } }
            )
        }
    }
}
