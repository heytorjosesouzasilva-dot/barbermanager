package com.barbermanager.app.ui.agendamentos

import androidx.lifecycle.viewModelScope
import com.barbermanager.app.data.model.Agendamento
import com.barbermanager.app.data.model.AgendamentoInput
import com.barbermanager.app.data.model.Cliente
import com.barbermanager.app.data.model.Funcionario
import com.barbermanager.app.data.model.Servico
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.CrudViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Dados que alimentam os campos do formulário (clientes, barbeiros e serviços vindos do banco). */
data class Lookups(
    val loading: Boolean = true,
    val clientes: List<Cliente> = emptyList(),
    val funcionarios: List<Funcionario> = emptyList(),
    val servicos: List<Servico> = emptyList(),
    val error: String? = null
)

class AgendamentosViewModel : CrudViewModel<Agendamento>() {
    private val _data = MutableStateFlow<LocalDate?>(null)
    val data: StateFlow<LocalDate?> = _data.asStateFlow()

    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status.asStateFlow()

    private val _lookups = MutableStateFlow(Lookups())
    val lookups: StateFlow<Lookups> = _lookups.asStateFlow()

    override suspend fun fetch() = Repository.agendamentos(_data.value?.toString(), _status.value)

    fun filtrarData(d: LocalDate?) { _data.value = d; load() }
    fun filtrarStatus(s: String?) { _status.value = s; load() }

    fun loadLookups() {
        viewModelScope.launch {
            _lookups.value = Lookups(loading = true)
            coroutineScope {
                val c = async { Repository.clientes(null) }
                val f = async { Repository.funcionarios() }
                val s = async { Repository.servicos() }
                val rc = c.await()
                val rf = f.await()
                val rs = s.await()
                val erro = listOf(rc, rf, rs).firstOrNull { it.isFailure }?.exceptionOrNull()?.message
                _lookups.value = Lookups(
                    loading = false,
                    clientes = rc.getOrNull() ?: emptyList(),
                    funcionarios = rf.getOrNull() ?: emptyList(),
                    servicos = rs.getOrNull() ?: emptyList(),
                    error = erro
                )
            }
        }
    }

    fun salvar(id: Int?, input: AgendamentoInput) = mutate {
        if (id == null) Repository.criarAgendamento(input) else Repository.atualizarAgendamento(id, input)
    }

    /** Troca só o status (ex.: Confirmar, Cancelar), reaproveitando os demais dados do agendamento. */
    fun alterarStatus(a: Agendamento, novoStatus: String) = mutate {
        Repository.atualizarAgendamento(
            a.id,
            AgendamentoInput(a.idCliente, a.idBarbeiro, a.dataHora.take(16), novoStatus, a.servicos.map { it.id })
        )
    }

    fun excluir(id: Int) = mutate { Repository.excluirAgendamento(id) }
}
