package pe.aimportcargo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dagger.hilt.android.AndroidEntryPoint
import pe.aimportcargo.app.core.firebase.FirebaseBootstrap
import pe.aimportcargo.app.core.navigation.AppNavigation
import pe.aimportcargo.app.ui.theme.AImportCargoTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AImportCargoTheme {
                AppNavigation(firebaseConfigured = FirebaseBootstrap.isConfigured())
            }
        }
    }
}
