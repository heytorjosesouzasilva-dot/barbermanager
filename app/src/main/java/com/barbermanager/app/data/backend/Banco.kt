package com.barbermanager.app.data.backend

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/*
 * Banco de dados do BarberManager (SQLite, salvo no próprio celular).
 * As tabelas e colunas são as mesmas do MySQL usado pelo sistema em PHP.
 */
object Banco {
    private lateinit var helper: SQLiteOpenHelper

    fun init(context: Context) {
        helper = object : SQLiteOpenHelper(context.applicationContext, "barbermanager.db", null, 1) {
            override fun onConfigure(db: SQLiteDatabase) {
                db.setForeignKeyConstraintsEnabled(true) // igual às FOREIGN KEY do MySQL
            }

            override fun onCreate(db: SQLiteDatabase) {
                SCHEMA.forEach { db.execSQL(it) }
            }

            override fun onUpgrade(db: SQLiteDatabase, antiga: Int, nova: Int) {}
        }
    }

    val db: SQLiteDatabase get() = helper.writableDatabase

    private val SCHEMA = listOf(
        """CREATE TABLE pessoa (
             id_pessoa INTEGER PRIMARY KEY AUTOINCREMENT,
             nome      TEXT NOT NULL,
             telefone  TEXT NOT NULL,
             email     TEXT NULL UNIQUE
           )""",
        """CREATE TABLE cliente (
             id              INTEGER PRIMARY KEY,
             cpf             TEXT NULL UNIQUE,
             data_nascimento TEXT NULL,
             FOREIGN KEY (id) REFERENCES pessoa(id_pessoa)
           )""",
        """CREATE TABLE barbeiro (
             id                  INTEGER PRIMARY KEY,
             percentual_comissao REAL NOT NULL DEFAULT 0,
             especialidade       TEXT NOT NULL DEFAULT '',
             FOREIGN KEY (id) REFERENCES pessoa(id_pessoa)
           )""",
        """CREATE TABLE servico (
             id_servico      INTEGER PRIMARY KEY AUTOINCREMENT,
             nome            TEXT NOT NULL,
             preco_base      REAL NOT NULL,
             duracao_minutos INTEGER NOT NULL DEFAULT 30,
             ativo           INTEGER NOT NULL DEFAULT 1
           )""",
        """CREATE TABLE agendamento (
             id_agendamento INTEGER PRIMARY KEY AUTOINCREMENT,
             data_hora      TEXT NOT NULL,
             status         TEXT NOT NULL DEFAULT 'agendado',
             id_cliente     INTEGER NOT NULL,
             id_barbeiro    INTEGER NOT NULL,
             CHECK (status IN ('agendado','confirmado','concluido','cancelado','faltou')),
             FOREIGN KEY (id_cliente)  REFERENCES cliente(id),
             FOREIGN KEY (id_barbeiro) REFERENCES barbeiro(id)
           )""",
        """CREATE TABLE agendamento_servico (
             id_agendamento INTEGER NOT NULL,
             id_servico     INTEGER NOT NULL,
             PRIMARY KEY (id_agendamento, id_servico),
             FOREIGN KEY (id_agendamento) REFERENCES agendamento(id_agendamento) ON DELETE CASCADE,
             FOREIGN KEY (id_servico)     REFERENCES servico(id_servico)
           )""",
        """CREATE TABLE pagamento (
             id_pagamento    INTEGER PRIMARY KEY AUTOINCREMENT,
             id_agendamento  INTEGER NOT NULL UNIQUE,
             forma_pagamento TEXT NOT NULL,
             valor_pago      REAL NOT NULL,
             data_pagamento  TEXT NOT NULL,
             CHECK (forma_pagamento IN ('dinheiro','pix','cartao_debito','cartao_credito')),
             FOREIGN KEY (id_agendamento) REFERENCES agendamento(id_agendamento)
           )""",
        """CREATE TABLE despesa (
             id_despesa    INTEGER PRIMARY KEY AUTOINCREMENT,
             descricao     TEXT NOT NULL,
             valor         REAL NOT NULL,
             data_registro TEXT NOT NULL,
             tipo_despesa  TEXT NOT NULL
           )"""
    )
}
