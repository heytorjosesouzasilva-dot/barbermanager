package com.barbermanager.app.ui.servicos

import com.barbermanager.app.data.model.Servico
import com.barbermanager.app.data.model.ServicoInput
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.CrudViewModel

class ServicosViewModel : CrudViewModel<Servico>() {
    override suspend fun fetch() = Repository.servicos()

    fun salvar(id: Int?, input: ServicoInput) = mutate {
        if (id == null) Repository.criarServico(input) else Repository.atualizarServico(id, input)
    }

    fun excluir(id: Int) = mutate { Repository.excluirServico(id) }
}
