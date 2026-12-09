package com.barbermanager.app.data.model

/** Resposta de salvar/excluir (igual ao ok() do PHP): mensagem + id do registro. */
data class Resposta(val mensagem: String = "", val id: Int? = null)

data class Dashboard(
    val clientes: Int,
    val funcionarios: Int,
    val servicosAtivos: Int,
    val agendamentosHoje: Int,
    val faturamentoMes: Double
)

/* ----------------------------------------------------------------- clientes */
data class Cliente(
    val id: Int,
    val nome: String,
    val telefone: String,
    val email: String?,
    val cpf: String?,
    val dataNascimento: String?,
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
    val dataNascimento: String?
)

/* ----------------------------------------------------------------- serviços */
data class Servico(
    val id: Int,
    val nome: String,
    val precoBase: Double,
    val duracaoMinutos: Int,
    val ativo: Boolean
)

data class ServicoInput(
    val nome: String,
    val precoBase: Double,
    val duracaoMinutos: Int,
    val ativo: Boolean
)

/* ------------------------------------------------------------ funcionários */
data class Funcionario(
    val id: Int,
    val nome: String,
    val telefone: String,
    val email: String?,
    val especialidade: String?,
    val percentualComissao: Double
)

data class FuncionarioInput(
    val nome: String,
    val telefone: String,
    val email: String?,
    val especialidade: String,
    val percentualComissao: Double
)

/* ------------------------------------------------------------ agendamentos */
data class ServicoItem(
    val id: Int,
    val nome: String,
    val precoBase: Double,
    val duracaoMinutos: Int
)

data class Agendamento(
    val id: Int,
    val dataHora: String,
    val status: String,
    val idCliente: Int,
    val idBarbeiro: Int,
    val cliente: String,
    val barbeiro: String,
    val servicos: List<ServicoItem>,
    val total: Double,
    val duracaoTotal: Int,
    val pago: Boolean
)

data class AgendamentoInput(
    val idCliente: Int,
    val idBarbeiro: Int,
    val dataHora: String,
    val status: String,
    val servicos: List<Int>
)

data class AgendamentoPendente(val id: Int, val rotulo: String, val total: Double)

/* -------------------------------------------------------------- financeiro */
data class Resumo(val receita: Double, val comissoes: Double, val despesas: Double, val lucro: Double)

data class Comissao(
    val nome: String,
    val percentualComissao: Double,
    val atendimentos: Int,
    val receita: Double,
    val comissao: Double
)

data class Pagamento(
    val id: Int,
    val idAgendamento: Int,
    val agendamento: String,
    val cliente: String,
    val barbeiro: String,
    val formaPagamento: String,
    val valorPago: Double,
    val dataPagamento: String
)

data class PagamentoInput(
    val idAgendamento: Int?,
    val formaPagamento: String,
    val valorPago: Double,
    val dataPagamento: String
)

data class Despesa(
    val id: Int,
    val descricao: String,
    val valor: Double,
    val dataRegistro: String,
    val tipoDespesa: String
)

data class DespesaInput(
    val descricao: String,
    val valor: Double,
    val dataRegistro: String,
    val tipoDespesa: String
)
