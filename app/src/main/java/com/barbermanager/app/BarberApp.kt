package com.barbermanager.app

import android.app.Application
import com.barbermanager.app.data.backend.Banco

class BarberApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Banco.init(this) // banco SQLite local (substitui a API PHP + MySQL)
    }
}
