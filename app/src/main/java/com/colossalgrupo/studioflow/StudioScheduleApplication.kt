package com.colossalgrupo.studioflow

import android.app.Application
import com.colossalgrupo.studioflow.di.AppModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class StudioScheduleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@StudioScheduleApplication)
            modules(AppModule.module)
        }
    }
}
