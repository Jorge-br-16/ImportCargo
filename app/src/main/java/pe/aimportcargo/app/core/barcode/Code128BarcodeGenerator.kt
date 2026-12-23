package pe.aimportcargo.app.core.barcode

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Generador estándar ISO/IEC 15417 Code 128 (soporta Start C numérico compacto y Start B ASCII).
 * Produce barras escaneables por lectores láser y ML Kit.
 */
object Code128BarcodeGenerator {

    // Tabla oficial Code 128: cada cadena de 6 dígitos representa anchos alternos [barra, espacio, barra, espacio, barra, espacio]
    // que suman 11 módulos (excepto el código 106 = STOP con 7 elementos que suman 13).
    internal val CODE_128_PATTERNS = arrayOf(
        "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213", // 0-9
        "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132", // 10-19
        "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211", // 20-29
        "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313", // 30-39
        "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331", // 40-49
        "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111", // 50-59
        "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214", // 60-69
        "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111", // 70-79
        "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141", // 80-89
        "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141", // 90-99
        "114131", "311141", "411131", "211412", "211214", "211232", "2331112"                              // 100-106
    )

    private const val START_B = 104
    private const val START_C = 105
    private const val STOP = 106

    fun encodeToModules(rawText: String): BooleanArray {
        val text = rawText.trim().ifBlank { "000000" }
        val symbols = mutableListOf<Int>()

        val canUseCodeC = text.length >= 4 && text.length % 2 == 0 && text.all { it in '0'..'9' }
        if (canUseCodeC) {
            symbols.add(START_C)
            var i = 0
            while (i < text.length) {
                val pairVal = text.substring(i, i + 2).toIntOrNull() ?: 0
                symbols.add(pairVal.coerceIn(0, 99))
                i += 2
            }
        } else {
            symbols.add(START_B)
            for (ch in text) {
                val ascii = ch.code
                val valB = if (ascii in 32..126) ascii - 32 else ('?'.code - 32)
                symbols.add(valB)
            }
        }

        // Cálculo de dígito verificador Code 128 módulo 103
        var checksum = symbols[0]
        for (idx in 1 until symbols.size) {
            checksum += symbols[idx] * idx
        }
        symbols.add(checksum % 103)
        symbols.add(STOP)

        val quietZoneModules = 10
        val modules = ArrayList<Boolean>(quietZoneModules * 2 + symbols.size * 11 + 2)
        repeat(quietZoneModules) { modules.add(false) }

        for (symbol in symbols) {
            val pattern = CODE_128_PATTERNS[symbol]
            var isBar = true
            for (widthChar in pattern) {
                val width = widthChar - '0'
                repeat(width) {
                    modules.add(isBar)
                }
                isBar = !isBar
            }
        }

        repeat(quietZoneModules) { modules.add(false) }
        return modules.toBooleanArray()
    }

    fun renderBarcodeBitmap(
        code: String,
        widthPx: Int = 640,
        heightPx: Int = 180,
        includeText: Boolean = true
    ): Bitmap {
        val modules = encodeToModules(code)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        canvas.drawColor(AndroidColor.WHITE)

        val barPaint = Paint().apply {
            color = AndroidColor.BLACK
            style = Paint.Style.FILL
            isAntiAlias = false
        }

        val textHeight = if (includeText) 34f else 0f
        val topMargin = 10f
        val barBottom = heightPx - textHeight - 8f
        val moduleWidth = widthPx.toFloat() / modules.size.toFloat()

        var i = 0
        while (i < modules.size) {
            if (modules[i]) {
                val start = i
                while (i < modules.size && modules[i]) i++
                val left = start * moduleWidth
                val right = i * moduleWidth
                canvas.drawRect(left, topMargin, right, barBottom, barPaint)
            } else {
                i++
            }
        }

        if (includeText) {
            val textPaint = Paint().apply {
                color = AndroidColor.BLACK
                textSize = 24f
                typeface = Typeface.MONOSPACE
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }
            canvas.drawText(code.trim(), widthPx / 2f, heightPx - 10f, textPaint)
        }

        return bitmap
    }
}

@Composable
fun Code128BarcodeView(
    code: String,
    modifier: Modifier = Modifier,
    barHeight: Dp = 68.dp,
    showCodeLabel: Boolean = true
) {
    val modules = remember(code) { Code128BarcodeGenerator.encodeToModules(code) }

    Surface(
        modifier = modifier,
        color = Color.White,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
            ) {
                val totalModules = modules.size.coerceAtLeast(1)
                val moduleWidth = size.width / totalModules.toFloat()
                var i = 0
                while (i < modules.size) {
                    if (modules[i]) {
                        val start = i
                        while (i < modules.size && modules[i]) i++
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(start * moduleWidth, 0f),
                            size = Size((i - start) * moduleWidth, size.height)
                        )
                    } else {
                        i++
                    }
                }
            }

            if (showCodeLabel) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = code.trim(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
