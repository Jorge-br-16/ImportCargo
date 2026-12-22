package pe.aimportcargo.app.core.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.storage.FirebaseStorage
import pe.aimportcargo.app.BuildConfig

/** Inicializa Firebase solo cuando existe la configuración de la aplicación. */
object FirebaseBootstrap {
    private const val CACHE_SIZE_BYTES = 100L * 1024L * 1024L
    @Volatile private var configured: Boolean = false

    fun initialize(context: Context): Boolean {
        val app = FirebaseApp.initializeApp(context) ?: run {
            configured = false
            return false
        }

        // App Check se instala antes de utilizar Auth, Firestore, Storage o Functions.
        AppCheckBootstrap.install(app)

        val firestore = FirebaseFirestore.getInstance(app)
        firestore.firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .setCacheSizeBytes(CACHE_SIZE_BYTES)
            .build()

        if (BuildConfig.DEBUG && BuildConfig.USE_FIREBASE_EMULATORS) {
            val host = BuildConfig.FIREBASE_EMULATOR_HOST
            FirebaseAuth.getInstance(app).useEmulator(host, 9099)
            firestore.useEmulator(host, 8080)
            FirebaseStorage.getInstance(app).useEmulator(host, 9199)
            FirebaseFunctions.getInstance(app).useEmulator(host, 5001)
        }

        configured = true
        return true
    }

    fun isConfigured(): Boolean = configured
}
