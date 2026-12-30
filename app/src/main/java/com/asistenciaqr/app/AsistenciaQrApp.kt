package com.asistenciaqr.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AsistenciaQrApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // DP-03: Instala Play Integrity en release y DebugProvider solo en variante debug (src/debug vs src/release)
        runCatching {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                AppCheckInstaller.install(FirebaseAppCheck.getInstance())
            }
        }
    }
}
