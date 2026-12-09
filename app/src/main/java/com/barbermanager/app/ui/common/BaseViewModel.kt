package com.barbermanager.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbermanager.app.data.model.ApiMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado de uma tela de lista: carregando / erro / itens (vazio = "nenhum registro"). */
data class ListState<T>(
    val loading: Boolean = true,
    val items: List<T> = emptyList(),
    val error: String? = null
)

/** Resultado de uma operação de escrita (salvar/excluir), consumido uma única vez pela tela. */
data class UiEvent(val message: String, val success: Boolean)

/** Parte comum: indicador "salvando", eventos de sucesso/erro e execução de operações que alteram dados. */
abstract class BaseViewModel : ViewModel() {
    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    /** Recarrega os dados da tela depois de uma alteração bem-sucedida. */
    protected abstract fun refresh()

    protected fun mutate(block: suspend () -> Result<ApiMessage>) {
        viewModelScope.launch {
            _saving.value = true
            val r = block()
            _saving.value = false
            r.fold(
                onSuccess = {
                    _events.send(UiEvent(it.mensagem.ifBlank { "Operação concluída." }, true))
                    refresh()
                },
                onFailure = { _events.send(UiEvent(it.message ?: "Erro inesperado.", false)) }
            )
        }
    }
}

/** ViewModel de uma lista simples (clientes, serviços, funcionários, agendamentos). */
abstract class CrudViewModel<T> : BaseViewModel() {
    private val _state = MutableStateFlow(ListState<T>())
    val state: StateFlow<ListState<T>> = _state.asStateFlow()
    private var loadJob: Job? = null

    protected abstract suspend fun fetch(): Result<List<T>>

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            fetch().fold(
                onSuccess = { _state.value = ListState(false, it, null) },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message ?: "Erro inesperado.") } }
            )
        }
    }

    override fun refresh() = load()
}
