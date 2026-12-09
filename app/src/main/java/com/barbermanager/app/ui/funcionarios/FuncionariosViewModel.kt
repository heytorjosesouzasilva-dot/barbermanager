package com.barbermanager.app.ui.funcionarios

import com.barbermanager.app.data.model.Funcionario
import com.barbermanager.app.data.model.FuncionarioInput
import com.barbermanager.app.data.repository.Repository
import com.barbermanager.app.ui.common.CrudViewModel

class FuncionariosViewModel : CrudViewModel<Funcionario>() {
    override suspend fun fetch() = Repository.funcionarios()

    fun salvar(id: Int?, input: FuncionarioInput) = mutate {
        if (id == null) Repository.criarFuncionario(input) else Repository.atualizarFuncionario(id, input)
    }

    fun excluir(id: Int) = mutate { Repository.excluirFuncionario(id) }
}
