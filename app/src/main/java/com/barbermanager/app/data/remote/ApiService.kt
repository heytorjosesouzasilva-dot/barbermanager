package com.barbermanager.app.data.remote

import com.barbermanager.app.data.model.*
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints da API PHP (backend/). Todos devolvem JSON. */
interface ApiService {

    @GET("api/ping") suspend fun ping(): ApiMessage
    @GET("api/dashboard") suspend fun dashboard(): Dashboard

    // Clientes
    @GET("api/clientes") suspend fun clientes(@Query("busca") busca: String?): List<Cliente>
    @POST("api/clientes") suspend fun criarCliente(@Body body: ClienteInput): ApiMessage
    @PUT("api/clientes/{id}") suspend fun atualizarCliente(@Path("id") id: Int, @Body body: ClienteInput): ApiMessage
    @DELETE("api/clientes/{id}") suspend fun excluirCliente(@Path("id") id: Int): ApiMessage

    // Serviços
    @GET("api/servicos") suspend fun servicos(): List<Servico>
    @POST("api/servicos") suspend fun criarServico(@Body body: ServicoInput): ApiMessage
    @PUT("api/servicos/{id}") suspend fun atualizarServico(@Path("id") id: Int, @Body body: ServicoInput): ApiMessage
    @DELETE("api/servicos/{id}") suspend fun excluirServico(@Path("id") id: Int): ApiMessage

    // Funcionários (barbeiros)
    @GET("api/funcionarios") suspend fun funcionarios(): List<Funcionario>
    @POST("api/funcionarios") suspend fun criarFuncionario(@Body body: FuncionarioInput): ApiMessage
    @PUT("api/funcionarios/{id}") suspend fun atualizarFuncionario(@Path("id") id: Int, @Body body: FuncionarioInput): ApiMessage
    @DELETE("api/funcionarios/{id}") suspend fun excluirFuncionario(@Path("id") id: Int): ApiMessage

    // Agendamentos
    @GET("api/agendamentos")
    suspend fun agendamentos(@Query("data") data: String?, @Query("status") status: String?): List<Agendamento>
    @GET("api/agendamentos-pendentes") suspend fun agendamentosPendentes(): List<AgendamentoPendente>
    @POST("api/agendamentos") suspend fun criarAgendamento(@Body body: AgendamentoInput): ApiMessage
    @PUT("api/agendamentos/{id}") suspend fun atualizarAgendamento(@Path("id") id: Int, @Body body: AgendamentoInput): ApiMessage
    @DELETE("api/agendamentos/{id}") suspend fun excluirAgendamento(@Path("id") id: Int): ApiMessage

    // Financeiro
    @GET("api/resumo") suspend fun resumo(@Query("mes") mes: String): Resumo
    @GET("api/comissoes") suspend fun comissoes(@Query("mes") mes: String): List<Comissao>
    @GET("api/pagamentos") suspend fun pagamentos(@Query("mes") mes: String): List<Pagamento>
    @POST("api/pagamentos") suspend fun criarPagamento(@Body body: PagamentoInput): ApiMessage
    @PUT("api/pagamentos/{id}") suspend fun atualizarPagamento(@Path("id") id: Int, @Body body: PagamentoInput): ApiMessage
    @DELETE("api/pagamentos/{id}") suspend fun excluirPagamento(@Path("id") id: Int): ApiMessage

    @GET("api/despesas") suspend fun despesas(@Query("mes") mes: String): List<Despesa>
    @POST("api/despesas") suspend fun criarDespesa(@Body body: DespesaInput): ApiMessage
    @PUT("api/despesas/{id}") suspend fun atualizarDespesa(@Path("id") id: Int, @Body body: DespesaInput): ApiMessage
    @DELETE("api/despesas/{id}") suspend fun excluirDespesa(@Path("id") id: Int): ApiMessage
}
