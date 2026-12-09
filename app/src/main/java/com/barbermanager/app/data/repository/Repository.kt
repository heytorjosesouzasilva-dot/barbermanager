package com.barbermanager.app.data.repository

import android.database.sqlite.SQLiteConstraintException
import android.util.Log
import com.barbermanager.app.data.backend.*
import com.barbermanager.app.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Ponte entre as telas e o "backend" em Kotlin (pasta data/backend).
 * Faz o papel do index.php: chama a função certa e transforma erros em mensagens para o usuário.
 */
object Repository {

    private suspend fun <T> call(block: () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            Result.success(block())
        } catch (e: ErroApp) {
            Result.failure(e)
        } catch (e: SQLiteConstraintException) {
            Log.e("BarberManager", "SQL: ${e.message}")
            Result.failure(ErroApp(mensagemDeRestricao(e.message ?: "")))
        } catch (e: Exception) {
            Log.e("BarberManager", "ERRO", e)
            Result.failure(ErroApp("Erro ao acessar o banco de dados."))
        }
    }

    /** Mesmas mensagens que o index.php devolvia para os erros 1062 / 1452 do MySQL. */
    private fun mensagemDeRestricao(m: String): String = when {
        m.contains("UNIQUE") && m.contains("cpf") -> "Já existe um cliente com este CPF."
        m.contains("UNIQUE") && m.contains("email") -> "Já existe um cadastro com este e-mail."
        m.contains("UNIQUE") && m.contains("pagamento.id_agendamento") -> "Este agendamento já possui pagamento."
        m.contains("UNIQUE") -> "Já existe um registro com esses dados."
        m.contains("FOREIGN KEY") -> "Cliente, barbeiro ou serviço inválido."
        else -> "Erro ao acessar o banco de dados."
    }

    suspend fun dashboard() = call { dashboardGet() }

    // Clientes
    suspend fun clientes(busca: String?) = call { clientesGet(busca) }
    suspend fun criarCliente(b: ClienteInput) = call { clientesPost(b) }
    suspend fun atualizarCliente(id: Int, b: ClienteInput) = call { clientesPut(id, b) }
    suspend fun excluirCliente(id: Int) = call { clientesDelete(id) }

    // Serviços
    suspend fun servicos() = call { servicosGet() }
    suspend fun criarServico(b: ServicoInput) = call { servicosPost(b) }
    suspend fun atualizarServico(id: Int, b: ServicoInput) = call { servicosPut(id, b) }
    suspend fun excluirServico(id: Int) = call { servicosDelete(id) }

    // Funcionários
    suspend fun funcionarios() = call { funcionariosGet() }
    suspend fun criarFuncionario(b: FuncionarioInput) = call { funcionariosPost(b) }
    suspend fun atualizarFuncionario(id: Int, b: FuncionarioInput) = call { funcionariosPut(id, b) }
    suspend fun excluirFuncionario(id: Int) = call { funcionariosDelete(id) }

    // Agendamentos
    suspend fun agendamentos(data: String?, status: String?) = call { agendamentosGet(data, status) }
    suspend fun agendamentosPendentes() = call { agendamentosPendentesGet() }
    suspend fun criarAgendamento(b: AgendamentoInput) = call { agendamentosPost(b) }
    suspend fun atualizarAgendamento(id: Int, b: AgendamentoInput) = call { agendamentosPut(id, b) }
    suspend fun excluirAgendamento(id: Int) = call { agendamentosDelete(id) }

    // Financeiro
    suspend fun resumo(mes: String) = call { resumoGet(mes) }
    suspend fun comissoes(mes: String) = call { comissoesGet(mes) }
    suspend fun pagamentos(mes: String) = call { pagamentosGet(mes) }
    suspend fun criarPagamento(b: PagamentoInput) = call { pagamentosPost(b) }
    suspend fun atualizarPagamento(id: Int, b: PagamentoInput) = call { pagamentosPut(id, b) }
    suspend fun excluirPagamento(id: Int) = call { pagamentosDelete(id) }
    suspend fun despesas(mes: String) = call { despesasGet(mes) }
    suspend fun criarDespesa(b: DespesaInput) = call { despesasPost(b) }
    suspend fun atualizarDespesa(id: Int, b: DespesaInput) = call { despesasPut(id, b) }
    suspend fun excluirDespesa(id: Int) = call { despesasDelete(id) }
}
