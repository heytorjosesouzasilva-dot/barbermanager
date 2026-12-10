package com.barbermanager.app.data.backend

import java.sql.Connection
import java.sql.DriverManager

/*
 * Conexão com o MySQL do Aiven (equivalente ao db() do lib.php).
 * Os dados de acesso vêm do local.properties (veja o README), que não vai para o GitHub.
 */
object Banco {
    private var host = ""
    private var porta = 3306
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
        Class.forName("com.mysql.jdbc.Driver")
        // SSL obrigatório (o Aiven exige). Sem o ca.pem a conexão é criptografada, mas sem verificar o servidor,
        // igual ao MYSQLI_CLIENT_SSL_DONT_VERIFY_SERVER_CERT do PHP.
        val url = "jdbc:mysql://$host:$porta/$nome" +
            "?useSSL=true&requireSSL=true&verifyServerCertificate=false&enabledTLSProtocols=TLSv1.2" +
            "&useUnicode=true&characterEncoding=UTF-8&tinyInt1isBit=false" +
            "&connectTimeout=15000&socketTimeout=30000"
        val nova = DriverManager.getConnection(url, usuario, senha)
        nova.createStatement().use { it.execute("SET time_zone = '-03:00'") } // CURDATE() no horário de Brasília
        con = nova
        return nova
    }
}
