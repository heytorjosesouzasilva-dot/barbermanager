package com.barbermanager.app.ui.financeiro

import androidx.lifecycle.viewModelScope
import com.barbermanager.app.data.model.AgendamentoPendente
import com.barbermanager.app.data.model.Comissao
import com.barbermanager.app.data.model.Despesa
import com.barbermanager.app.data.model.DespesaInput
import com.barbermanager.app.data.model.Pagamento
import com.barbermanager.app.data.model.PagamentoInput
import com.barbermanager.app.data.model.Resumo
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth

data class FinanceiroState(
    val loading: Boolean = true,
    val error: String? = null,
    val resumo: Resumo? = null,
    val comissoes: List<Comissao> = emptyList(),
    val pagamentos: List<Pagamento> = emptyList(),
    val despesas: List<Despesa> = emptyList()
)

class FinanceiroViewModel : BaseViewModel() {
    private val _mes = MutableStateFlow(YearMonth.now())
    val mes: StateFlow<YearMonth> = _mes.asStateFlow()

    private val _state = MutableStateFlow(FinanceiroState())
    val state: StateFlow<FinanceiroState> = _state.asStateFlow()

    private val _pendentes = MutableStateFlow<List<AgendamentoPendente>>(emptyList())
    val pendentes: StateFlow<List<AgendamentoPendente>> = _pendentes.asStateFlow()

    private var loadJob: Job? = null

    fun mesAnterior() { _mes.value = _mes.value.minusMonths(1); load() }
    fun mesSeguinte() { _mes.value = _mes.value.plusMonths(1); load() }

    override fun refresh() {
        load()
        loadPendentes()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val m = _mes.value.toString() // AAAA-MM
            coroutineScope {
                val r = async { Repository.resumo(m) }
                val c = async { Repository.comissoes(m) }
                val p = async { Repository.pagamentos(m) }
                val d = async { Repository.despesas(m) }
                val rr = r.await()
                val rc = c.await()
                val rp = p.await()
                val rd = d.await()
                val erro = listOf(rr, rc, rp, rd).firstOrNull { it.isFailure }?.exceptionOrNull()?.message
                if (erro != null) {
                    _state.update { it.copy(loading = false, error = erro) }
                } else {
                    _state.value = FinanceiroState(
                        loading = false,
                        resumo = rr.getOrNull(),
                        comissoes = rc.getOrNull() ?: emptyList(),
                        pagamentos = rp.getOrNull() ?: emptyList(),
                        despesas = rd.getOrNull() ?: emptyList()
                    )
                }
            }
        }
    }

    /** Agendamentos ainda sem pagamento (opções do formulário de pagamento). */
    fun loadPendentes() {
        viewModelScope.launch {
            Repository.agendamentosPendentes().onSuccess { _pendentes.value = it }
        }
    }

    fun salvarPagamento(id: Int?, input: PagamentoInput) = mutate {
        if (id == null) Repository.criarPagamento(input) else Repository.atualizarPagamento(id, input)
    }

    fun excluirPagamento(id: Int) = mutate { Repository.excluirPagamento(id) }

    fun salvarDespesa(id: Int?, input: DespesaInput) = mutate {
        if (id == null) Repository.criarDespesa(input) else Repository.atualizarDespesa(id, input)
    }

    fun excluirDespesa(id: Int) = mutate { Repository.excluirDespesa(id) }
}
