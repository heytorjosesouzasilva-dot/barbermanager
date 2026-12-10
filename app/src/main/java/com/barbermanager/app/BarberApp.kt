package com.barbermanager.app

import android.app.Application
import com.barbermanager.app.data.backend.Banco

class BarberApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Dados do PostgreSQL do Aiven, lidos do local.properties na hora de compilar
        Banco.configurar(
            host = BuildConfig.DB_HOST,
            porta = BuildConfig.DB_PORT,
            usuario = BuildConfig.DB_USER,
            senha = BuildConfig.DB_PASS,
            nome = BuildConfig.DB_NAME
        )
    }
}
