package com.barbermanager.app.ui.login

import com.barbermanager.app.BuildConfig

/**
 * Login do app. O usuário e a senha ficam no local.properties (app.user / app.pass),
 * fora do GitHub, igual aos dados do banco.
 */
object Sessao {
    var usuario: String? = null
        private set

    fun entrar(usuario: String, senha: String): Boolean {
        val ok = usuario.trim() == BuildConfig.APP_USER && senha == BuildConfig.APP_PASS
        if (ok) this.usuario = usuario.trim()
        return ok
    }

    fun sair() {
        usuario = null
    }
}
