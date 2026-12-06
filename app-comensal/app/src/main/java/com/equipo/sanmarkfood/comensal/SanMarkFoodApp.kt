package com.equipo.sanmarkfood.comensal

import android.app.Application
import com.equipo.sanmarkfood.comensal.avisos.crearCanalesDeAvisos
import com.equipo.sanmarkfood.comensal.data.firebase.ActividadActual
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

@HiltAndroidApp
class SanMarkFoodApp : Application() {

    @Inject
    lateinit var actividadActual: ActividadActual

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Firebase.appCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } else {
            Firebase.appCheck.installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        }

        registerActivityLifecycleCallbacks(actividadActual)
        crearCanalesDeAvisos(this)
    }
}
