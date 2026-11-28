package ru.arckontyr.rampractice

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin
import ru.arckontyr.core.coreModule
import ru.arckontyr.profile.profileModule
import ru.arckontyr.rampractice.di.characterModule
import ru.arckontyr.core.di.networkModule

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                networkModule,
                characterModule,
                profileModule,
                coreModule
            )
        }
    }
}