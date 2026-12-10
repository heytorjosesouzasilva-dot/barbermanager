package com.barbermanager.app.data.backend

import java.sql.Connection
import java.sql.DriverManager

/*
 * Conexão com o PostgreSQL do Aiven (equivalente ao db() do lib.php).
 * Os dados de acesso vêm do local.properties (veja o README), que não vai para o GitHub.
 */
object Banco {
    private var host = ""
    private var porta = 5432
    private var usuario = ""
    private var senha = ""
    private var nome = ""
    private var con: Connection? = null

    fun configurar(host: String, porta: Int, usuario: String, senha: String, nome: String) {
        this.host = host
        this.porta = porta
        this.usuario = usuario
        this.senha = senha
        this.nome = nome
    }

    /** Devolve a conexão aberta (ou abre uma nova, se caiu). */
    fun db(): Connection {
        val atual = con
        if (atual != null && !atual.isClosed && atual.isValid(5)) return atual

        if (host.isBlank() || usuario.isBlank()) {
            fail("Banco não configurado: preencha db.host, db.port, db.user, db.pass e db.name no local.properties e rode o app de novo.")
        }
        Class.forName("org.postgresql.Driver")
        // SSL obrigatório (sslmode=require do Aiven): conexão criptografada, sem verificar o certificado.
        // stringtype=unspecified: o banco entende os textos enviados como data, número etc. (igual ao PHP).
        val url = "jdbc:postgresql://$host:$porta/$nome" +
            "?ssl=true&sslmode=require&sslfactory=org.postgresql.ssl.NonValidatingFactory" +
            "&stringtype=unspecified&connectTimeout=15&socketTimeout=30"
        val nova = DriverManager.getConnection(url, usuario, senha)
        nova.createStatement().use { it.execute("SET TIME ZONE 'America/Sao_Paulo'") } // CURRENT_DATE no horário de Brasília
        con = nova
        return nova
    }
}
