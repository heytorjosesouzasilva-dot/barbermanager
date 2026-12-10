package com.barbermanager.app.data.repository

import android.util.Log
import com.barbermanager.app.data.backend.*
import com.barbermanager.app.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.sql.SQLException

/**
 * Ponte entre as telas e o "backend" em Kotlin (pasta data/backend), que fala com o MySQL do Aiven.
 * Faz o papel do index.php: chama a função certa e transforma erros em mensagens para o usuário.
 */
object Repository {

    private suspend fun <T> call(block: () -> T): Result<T> = withContext(Dispatchers.IO) {
        try {
            // uma operação por vez na mesma conexão (igual a uma requisição do PHP)
            Result.success(synchronized(Banco) { block() })
        } catch (e: ErroApp) {
            Result.failure(e)
        } catch (e: SQLException) {
            Log.e("BarberManager", "SQL [${e.errorCode}]: ${e.message}", e)
            Result.failure(ErroApp(mensagemDeErro(e)))
        } catch (e: Exception) {
            Log.e("BarberManager", "ERRO", e)
            Result.failure(ErroApp("Erro inesperado: ${e.javaClass.simpleName}: ${e.message ?: "sem detalhes"}"))
        }
    }

    /** Mesmas mensagens que o index.php devolvia para cada código de erro do MySQL. */
    private fun mensagemDeErro(e: SQLException): String {
        val m = e.message ?: ""
        val c = e.errorCode
        return when {
            c == 1062 && m.contains("cpf", true) -> "Já existe um cliente com este CPF."
            c == 1062 && m.contains("email", true) -> "Já existe um cadastro com este e-mail."
            c == 1062 && m.contains("id_agendamento", true) -> "Este agendamento já possui pagamento."
            c == 1062 -> "Já existe um registro com esses dados."
            c == 1451 -> "Este registro está vinculado a outros dados e não pode ser excluído."
            c == 1452 -> "Cliente, barbeiro ou serviço inválido."
            c == 1045 -> "Usuário ou senha do banco incorretos (confira db.user e db.pass no local.properties)."
            e.sqlState?.startsWith("08") == true ->
                "Sem conexão com o banco do Aiven. Confira a internet do celular/emulador, o db.host/db.port " +
                    "no local.properties e se o serviço está ligado no Aiven.\nDetalhe: ${m.lineSequence().first()}"
            else -> "Erro ao acessar o banco de dados (código $c)."
        }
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
