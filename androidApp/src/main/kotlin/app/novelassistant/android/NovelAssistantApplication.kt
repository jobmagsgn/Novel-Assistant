package app.novelassistant.android

import android.app.Application
import app.novelassistant.di.sharedModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NovelAssistantApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NovelAssistantApplication)
            modules(sharedModules())
        }
    }
}
