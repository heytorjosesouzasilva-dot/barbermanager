package com.barbermanager.app.ui.clientes

import androidx.lifecycle.viewModelScope
import com.barbermanager.app.data.model.Cliente
import com.barbermanager.app.data.model.ClienteInput
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.CrudViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ClientesViewModel : CrudViewModel<Cliente>() {
    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca.asStateFlow()
    private var buscaJob: Job? = null

    override suspend fun fetch() = Repository.clientes(_busca.value.trim().ifEmpty { null })

    /** Busca em tempo real: espera 300 ms depois da última tecla (igual ao clientes.php). */
    fun onBusca(texto: String) {
        _busca.value = texto
        buscaJob?.cancel()
        buscaJob = viewModelScope.launch {
            delay(300)
            load()
        }
    }

    fun salvar(id: Int?, input: ClienteInput) = mutate {
        if (id == null) Repository.criarCliente(input) else Repository.atualizarCliente(id, input)
    }

    fun excluir(id: Int) = mutate { Repository.excluirCliente(id) }
}
