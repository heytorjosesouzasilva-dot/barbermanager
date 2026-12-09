package com.barbermanager.app.data.model

import com.google.gson.annotations.SerializedName

/** Resposta padrão de POST/PUT/DELETE: {"mensagem": "...", "id": 1}. Erros vêm como {"erro": "..."}. */
data class ApiMessage(val mensagem: String = "", val id: Int? = null)

data class Dashboard(
    val clientes: Int,
    val funcionarios: Int,
    @SerializedName("servicos_ativos") val servicosAtivos: Int,
    @SerializedName("agendamentos_hoje") val agendamentosHoje: Int,
    @SerializedName("faturamento_mes") val faturamentoMes: Double
)

/* ----------------------------------------------------------------- clientes */
data class Cliente(
    val id: Int,
    val nome: String,
    val telefone: String,
    val email: String?,
    val cpf: String?,
    @SerializedName("data_nascimento") val dataNascimento: String?,
    val visitas: Int,
    val gasto: Double,
    val pontos: Int,
    val nivel: String
)

data class ClienteInput(
    val nome: String,
    val telefone: String,
    val email: String?,
    val cpf: String?,
    @SerializedName("data_nascimento") val dataNascimento: String?
)

/* ----------------------------------------------------------------- serviços */
data class Servico(
    val id: Int,
    val nome: String,
    @SerializedName("preco_base") val precoBase: Double,
    @SerializedName("duracao_minutos") val duracaoMinutos: Int,
    val ativo: Boolean
)

data class ServicoInput(
    val nome: String,
    @SerializedName("preco_base") val precoBase: Double,
    @SerializedName("duracao_minutos") val duracaoMinutos: Int,
    val ativo: Boolean
)

/* ------------------------------------------------------------ funcionários */
data class Funcionario(
    val id: Int,
    val nome: String,
    val telefone: String,
    val email: String?,
    val especialidade: String?,
    @SerializedName("percentual_comissao") val percentualComissao: Double
)

data class FuncionarioInput(
    val nome: String,
    val telefone: String,
    val email: String?,
    val especialidade: String,
    @SerializedName("percentual_comissao") val percentualComissao: Double
)

/* ------------------------------------------------------------ agendamentos */
data class ServicoItem(
    val id: Int,
    val nome: String,
    @SerializedName("preco_base") val precoBase: Double,
    @SerializedName("duracao_minutos") val duracaoMinutos: Int
)

data class Agendamento(
    val id: Int,
    @SerializedName("data_hora") val dataHora: String,
    val status: String,
    @SerializedName("id_cliente") val idCliente: Int,
    @SerializedName("id_barbeiro") val idBarbeiro: Int,
    val cliente: String,
    val barbeiro: String,
    val servicos: List<ServicoItem>,
    val total: Double,
    @SerializedName("duracao_total") val duracaoTotal: Int,
    val pago: Boolean
)

data class AgendamentoInput(
    @SerializedName("id_cliente") val idCliente: Int,
    @SerializedName("id_barbeiro") val idBarbeiro: Int,
    @SerializedName("data_hora") val dataHora: String,
    val status: String,
    val servicos: List<Int>
)

data class AgendamentoPendente(val id: Int, val rotulo: String, val total: Double)

/* -------------------------------------------------------------- financeiro */
data class Resumo(val receita: Double, val comissoes: Double, val despesas: Double, val lucro: Double)

data class Comissao(
    val nome: String,
    @SerializedName("percentual_comissao") val percentualComissao: Double,
    val atendimentos: Int,
    val receita: Double,
    val comissao: Double
)

data class Pagamento(
    val id: Int,
    @SerializedName("id_agendamento") val idAgendamento: Int,
    val agendamento: String,
    val cliente: String,
    val barbeiro: String,
    @SerializedName("forma_pagamento") val formaPagamento: String,
    @SerializedName("valor_pago") val valorPago: Double,
    @SerializedName("data_pagamento") val dataPagamento: String
)

data class PagamentoInput(
    @SerializedName("id_agendamento") val idAgendamento: Int?,
    @SerializedName("forma_pagamento") val formaPagamento: String,
    @SerializedName("valor_pago") val valorPago: Double,
    @SerializedName("data_pagamento") val dataPagamento: String
)

data class Despesa(
    val id: Int,
    val descricao: String,
    val valor: Double,
    @SerializedName("data_registro") val dataRegistro: String,
    @SerializedName("tipo_despesa") val tipoDespesa: String
)

data class DespesaInput(
    val descricao: String,
    val valor: Double,
    @SerializedName("data_registro") val dataRegistro: String,
    @SerializedName("tipo_despesa") val tipoDespesa: String
)
