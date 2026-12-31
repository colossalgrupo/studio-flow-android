package com.colossalgrupo.studioflow.pro

import android.app.Application
import com.colossalgrupo.studioflow.pro.di.AppModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ProApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ProApplication)
            modules(AppModule.module)
        }
    }
}
