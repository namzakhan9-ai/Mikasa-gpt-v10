package com.sirdeku.mikasa

import android.app.Application
import com.sirdeku.mikasa.di.ServiceLocator

class MikasaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
