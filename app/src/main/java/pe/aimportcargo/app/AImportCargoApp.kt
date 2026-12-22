package pe.aimportcargo.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import pe.aimportcargo.app.core.firebase.FirebaseBootstrap

@HiltAndroidApp
class AImportCargoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // En builds debug conecta los SDK al Firebase Emulator Suite local.
        FirebaseBootstrap.initialize(this)
    }
}
