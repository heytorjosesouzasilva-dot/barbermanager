package com.barbermanager.app

import android.app.Application
import com.barbermanager.app.data.remote.ApiProvider

class BarberApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiProvider.init(this)
    }
}
