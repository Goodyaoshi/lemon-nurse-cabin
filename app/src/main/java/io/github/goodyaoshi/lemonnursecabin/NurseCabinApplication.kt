package io.github.goodyaoshi.lemonnursecabin

import android.app.Application
import io.github.goodyaoshi.lemonnursecabin.di.AppContainer

class NurseCabinApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
