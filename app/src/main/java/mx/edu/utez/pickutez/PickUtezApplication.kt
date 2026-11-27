package mx.edu.utez.pickutez

import android.app.Application

class PickUtezApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
