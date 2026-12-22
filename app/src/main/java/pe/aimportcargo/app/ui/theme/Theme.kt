package pe.aimportcargo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AImportCargoColors = lightColorScheme()

@Composable
fun AImportCargoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AImportCargoColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
