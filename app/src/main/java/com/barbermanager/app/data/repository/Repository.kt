package com.barbermanager.app.data.repository

import com.barbermanager.app.data.model.*
import com.barbermanager.app.data.remote.ApiProvider
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Erro "amigável" já pronto para ser exibido ao usuário. */
class ApiException(message: String) : Exception(message)

/**
 * Camada entre os ViewModels e a API: executa a chamada e converte falhas
 * (sem rede, erro HTTP com {"erro": "..."}) em mensagens legíveis.
 */
object Repository {
    private val api get() = ApiProvider.service

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(ApiException(mensagemDeErro(e)))
    } catch (e: IOException) {
        Result.failure(
            ApiException(
                "Sem conexão com a API (${ApiProvider.baseUrl()}). " +
                    "Confira se o servidor está no ar e a URL em Configurações.\n" +
                    "Detalhe: ${e.javaClass.simpleName}: ${e.message ?: "sem detalhes"}"
            )
        )
    } catch (e: IllegalArgumentException) {
        Result.failure(ApiException("URL da API inválida. Corrija em Configurações."))
    } catch (e: Exception) {
        Result.failure(ApiException(e.message ?: "Erro inesperado."))
    }

    private fun mensagemDeErro(e: HttpException): String {
        val corpo = try { e.response()?.errorBody()?.string() } catch (ex: Exception) { null }
        if (!corpo.isNullOrBlank()) {
            try {
                val obj = JsonParser.parseString(corpo).asJsonObject
                if (obj.has("erro")) return obj.get("erro").asString
            } catch (ex: Exception) { /* corpo não é JSON */ }
        }
        return "Erro ${e.code()} ao falar com a API."
    }

    suspend fun ping() = call { api.ping() }
    suspend fun dashboard() = call { api.dashboard() }

    // Clientes
    suspend fun clientes(busca: String?) = call { api.clientes(busca) }
    suspend fun criarCliente(b: ClienteInput) = call { api.criarCliente(b) }
    suspend fun atualizarCliente(id: Int, b: ClienteInput) = call { api.atualizarCliente(id, b) }
    suspend fun excluirCliente(id: Int) = call { api.excluirCliente(id) }

    // Serviços
    suspend fun servicos() = call { api.servicos() }
    suspend fun criarServico(b: ServicoInput) = call { api.criarServico(b) }
    suspend fun atualizarServico(id: Int, b: ServicoInput) = call { api.atualizarServico(id, b) }
    suspend fun excluirServico(id: Int) = call { api.excluirServico(id) }

    // Funcionários
    suspend fun funcionarios() = call { api.funcionarios() }
    suspend fun criarFuncionario(b: FuncionarioInput) = call { api.criarFuncionario(b) }
    suspend fun atualizarFuncionario(id: Int, b: FuncionarioInput) = call { api.atualizarFuncionario(id, b) }
    suspend fun excluirFuncionario(id: Int) = call { api.excluirFuncionario(id) }

    // Agendamentos
    suspend fun agendamentos(data: String?, status: String?) = call { api.agendamentos(data, status) }
    suspend fun agendamentosPendentes() = call { api.agendamentosPendentes() }
    suspend fun criarAgendamento(b: AgendamentoInput) = call { api.criarAgendamento(b) }
    suspend fun atualizarAgendamento(id: Int, b: AgendamentoInput) = call { api.atualizarAgendamento(id, b) }
    suspend fun excluirAgendamento(id: Int) = call { api.excluirAgendamento(id) }

    // Financeiro
    suspend fun resumo(mes: String) = call { api.resumo(mes) }
    suspend fun comissoes(mes: String) = call { api.comissoes(mes) }
    suspend fun pagamentos(mes: String) = call { api.pagamentos(mes) }
    suspend fun criarPagamento(b: PagamentoInput) = call { api.criarPagamento(b) }
    suspend fun atualizarPagamento(id: Int, b: PagamentoInput) = call { api.atualizarPagamento(id, b) }
    suspend fun excluirPagamento(id: Int) = call { api.excluirPagamento(id) }
    suspend fun despesas(mes: String) = call { api.despesas(mes) }
    suspend fun criarDespesa(b: DespesaInput) = call { api.criarDespesa(b) }
    suspend fun atualizarDespesa(id: Int, b: DespesaInput) = call { api.atualizarDespesa(id, b) }
    suspend fun excluirDespesa(id: Int) = call { api.excluirDespesa(id) }
}
