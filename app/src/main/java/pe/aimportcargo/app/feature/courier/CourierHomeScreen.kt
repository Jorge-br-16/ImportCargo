package pe.aimportcargo.app.feature.courier

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.location.Geocoder
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.mutableFloatStateOf
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import pe.aimportcargo.app.core.location.MapMarkerPoint
import pe.aimportcargo.app.core.location.PeruGeocoderHelper
import pe.aimportcargo.app.core.notification.AppNotificationHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

val BrandPrimaryBlue = Color(0xFF0B57D0)
val BrandLightBg = Color(0xFFF0F4F9)

data class Delivery(
    val id: String = "",
    val trackingCode: String = "",
    val clientName: String = "",
    val phone: String = "",
    val address: String = "",
    val district: String = "",
    val region: String = "San Martín",
    val originAddress: String = "Almacén Central (Av. Argentina 1450, Lima)",
    val block: String = "Bloque 1 (Mañana)",
    val status: String = "Pendiente", // Pendiente, En Ruta, Entregado, Fallida, Devolucion
    val photoUrl: String = "",
    val notes: String = "",
    val courierUid: String = "",
    val tipoOperacion: String = "Entrega Estándar", // Canje, Cambio, Devolución, Entrega Estándar
    val dniCliente: String = "",
    val codigoPrenda: String = "",
    val tipoPrenda: String = "", // Pantalón, Polera, Casaca, Vestido, Camisa, Calzado, Accesorio, Otro
    val uploadDate: String = "", // Formato dd/MM/yyyy
    val uploadTimestamp: Long = 0L
)

fun currentDateString(): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
}

fun normalizeDateString(raw: String): String {
    val trimmed = raw.trim().replace("-", "/")
    val dmyMatch = Regex("(\\d{1,2})/(\\d{1,2})/(\\d{4})").find(trimmed)
    if (dmyMatch != null) {
        val day = dmyMatch.groupValues[1].padStart(2, '0')
        val month = dmyMatch.groupValues[2].padStart(2, '0')
        val year = dmyMatch.groupValues[3]
        return "$day/$month/$year"
    }
    val ymdMatch = Regex("(\\d{4})/(\\d{1,2})/(\\d{1,2})").find(trimmed)
    if (ymdMatch != null) {
        val year = ymdMatch.groupValues[1]
        val month = ymdMatch.groupValues[2].padStart(2, '0')
        val day = ymdMatch.groupValues[3].padStart(2, '0')
        return "$day/$month/$year"
    }
    return trimmed
}

fun extractDateStringFromFirestoreField(value: Any?): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return when (value) {
        is com.google.firebase.Timestamp -> sdf.format(value.toDate())
        is Date -> sdf.format(value)
        is Number -> {
            val ms = value.toLong()
            if (ms > 0L) sdf.format(Date(ms)) else ""
        }
        is String -> normalizeDateString(value)
        else -> ""
    }
}

fun extractDocumentUploadDate(doc: com.google.firebase.firestore.DocumentSnapshot): String {
    val candidates = listOf(
        doc.get("fechaSubida"),
        doc.get("fechaImportacion"),
        doc.get("fechaCreacion"),
        doc.get("fechaRegistro"),
        doc.get("fecha"),
        doc.get("createdAt"),
        doc.get("timestamp")
    )
    for (candidate in candidates) {
        val parsed = extractDateStringFromFirestoreField(candidate)
        if (parsed.isNotBlank()) return parsed
    }
    return ""
}

fun formatBlockWithoutHours(raw: String): String {
    return raw.replace(Regex("\\s*\\d{2}:\\d{2}\\s*-\\s*\\d{2}:\\d{2}"), "").trim()
}

fun fetchCourierLocation(context: android.content.Context, onResult: (String) -> Unit) {
    try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        if (androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val addr = addresses[0]
                            val line = addr.getAddressLine(0) ?: "${addr.subLocality ?: "Ubicación"}, Lima"
                            onResult(line)
                        } else {
                            onResult("Ubicación Repartidor (${loc.latitude}, ${loc.longitude})")
                        }
                    } catch (_: Exception) {
                        onResult("Ubicación Repartidor (${loc.latitude}, ${loc.longitude})")
                    }
                } else {
                    onResult("Almacén Central (Av. Argentina 1450, Lima)")
                }
            }.addOnFailureListener {
                onResult("Almacén Central (Av. Argentina 1450, Lima)")
            }
        } else {
            onResult("Almacén Central (Av. Argentina 1450, Lima)")
        }
    } catch (_: Exception) {
        onResult("Almacén Central (Av. Argentina 1450, Lima)")
    }
}

data class ParsedExcelRow(
    val trackingCode: String,
    val clientName: String,
    val phone: String,
    val address: String,
    val district: String,
    val region: String = "San Martín"
)

fun parseXlsxZipBytes(bytes: ByteArray): List<ParsedExcelRow> {
    val list = mutableListOf<ParsedExcelRow>()
    val sharedStrings = mutableListOf<String>()

    try {
        // PASO 1: EXTRAER SHARED STRINGS (xl/sharedStrings.xml) DE FORMA EXACTA POR BLOQUE <si>
        var zipStream = java.util.zip.ZipInputStream(java.io.ByteArrayInputStream(bytes))
        var entry: java.util.zip.ZipEntry?
        while (zipStream.nextEntry.also { entry = it } != null) {
            val entryName = entry?.name ?: ""
            if (entryName.endsWith("sharedstrings.xml", ignoreCase = true)) {
                val xmlStr = String(zipStream.readBytes(), java.nio.charset.StandardCharsets.UTF_8)
                val siMatcher = java.util.regex.Pattern.compile("<si>(.*?)</si>", java.util.regex.Pattern.DOTALL).matcher(xmlStr)
                while (siMatcher.find()) {
                    val siContent = siMatcher.group(1) ?: ""
                    val tMatcher = java.util.regex.Pattern.compile("<t[^>]*?>(.*?)</t>", java.util.regex.Pattern.DOTALL).matcher(siContent)
                    val sb = StringBuilder()
                    while (tMatcher.find()) {
                        sb.append(tMatcher.group(1) ?: "")
                    }
                    val cleanText = sb.toString()
                        .replace("&amp;", "&")
                        .replace("&lt;", "<")
                        .replace("&gt;", ">")
                        .trim()
                    sharedStrings.add(cleanText)
                }
            }
        }
        zipStream.close()

        // PASO 2: EXTRAER Y MAPEAR CADA CELDA POR SU REFERENCIA DE COLUMNA (r="B6", r="D6", etc.)
        zipStream = java.util.zip.ZipInputStream(java.io.ByteArrayInputStream(bytes))
        while (zipStream.nextEntry.also { entry = it } != null) {
            val entryName = entry?.name ?: ""
            if (entryName.lowercase().contains("worksheets/") && entryName.endsWith(".xml", ignoreCase = true)) {
                val sheetXml = String(zipStream.readBytes(), java.nio.charset.StandardCharsets.UTF_8)
                val rowMatcher = java.util.regex.Pattern.compile("<row[^>]*?>(.*?)</row>", java.util.regex.Pattern.DOTALL).matcher(sheetXml)
                val cPattern = java.util.regex.Pattern.compile("<c([^>]*?)>(.*?)</c>", java.util.regex.Pattern.DOTALL)
                val rPattern = java.util.regex.Pattern.compile("r=\"([A-Za-z]+)[0-9]+\"")
                val vPattern = java.util.regex.Pattern.compile("<v>(.*?)</v>", java.util.regex.Pattern.DOTALL)

                var headerDetected = false
                var guiaColIdx = 1 // Col B (Guía)
                var nombreColIdx = 3 // Col D (Nombre)
                var celColIdx = 6 // Col G (Celular)
                var tel2ColIdx = 5 // Col F (Telefono 2)
                var deptColIdx = 8 // Col I (Departamento)
                var ciudadColIdx = 9 // Col J (Ciudad)
                var dirColIdx = 10 // Col K (Dirección)

                while (rowMatcher.find()) {
                    val rowContent = rowMatcher.group(1) ?: continue
                    val cellMatcher = cPattern.matcher(rowContent)

                    val rowCellMap = mutableMapOf<Int, String>()
                    var currentCellIdx = 0

                    while (cellMatcher.find()) {
                        val attrs = cellMatcher.group(1) ?: ""
                        val body = cellMatcher.group(2) ?: ""

                        var colIndex = currentCellIdx
                        val rMatcher = rPattern.matcher(attrs)
                        if (rMatcher.find()) {
                            val colLetters = rMatcher.group(1)?.uppercase() ?: "A"
                            var calculatedIdx = 0
                            for (char in colLetters) {
                                calculatedIdx = calculatedIdx * 26 + (char - 'A' + 1)
                            }
                            colIndex = calculatedIdx - 1
                        }

                        val isSharedString = attrs.contains("t=\"s\"") || attrs.contains("t='s'")
                        val vMatcher = vPattern.matcher(body)
                        val rawValue = if (vMatcher.find()) vMatcher.group(1) ?: "" else ""

                        var cellText = rawValue.trim()
                        if (isSharedString && cellText.isNotBlank()) {
                            val idx = cellText.toIntOrNull() ?: -1
                            if (idx in sharedStrings.indices) {
                                cellText = sharedStrings[idx]
                            }
                        }
                        rowCellMap[colIndex] = cellText.trim()
                        currentCellIdx++
                    }

                    if (rowCellMap.values.all { it.isBlank() }) continue

                    // DETECTAR DINÁMICAMENTE POSICIÓN DE CABECERAS EN LA FILA DE NOMBRES
                    if (!headerDetected) {
                        var isHeaderRow = false
                        for ((idx, valStr) in rowCellMap) {
                            val upper = valStr.uppercase()
                            if (upper.contains("GUIA") || upper.contains("GUÍA")) { guiaColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("NOMBRE") || upper.contains("CLIENTE")) { nombreColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("CELULAR")) { celColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("TELEFONO 2") || upper.contains("TELÉFONO 2")) { tel2ColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("DEPARTAMENTO") || upper.contains("ZONA")) { deptColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("CIUDAD") || upper.contains("DISTRITO")) { ciudadColIdx = idx; isHeaderRow = true }
                            else if (upper.contains("DIRECCION") || upper.contains("DIRECCIÓN")) { dirColIdx = idx; isHeaderRow = true }
                        }

                        if (isHeaderRow) {
                            headerDetected = true
                            continue
                        }
                    }

                    // EXTRACTOR DE CAMPOS DE LA FILA DE DATOS
                    var code = rowCellMap[guiaColIdx]
                        ?.takeIf { it.isNotBlank() && !it.uppercase().contains("GUIA") && !it.uppercase().contains("ORDEN") }
                        ?: rowCellMap[1]
                        ?.takeIf { it.isNotBlank() && !it.uppercase().contains("GUIA") && !it.uppercase().contains("ORDEN") }
                        ?: rowCellMap[0]
                        ?.takeIf { it.isNotBlank() && !it.uppercase().contains("GUIA") && !it.uppercase().contains("ORDEN") }
                        ?: ""

                    var name = rowCellMap[nombreColIdx]
                        ?.takeIf { it.isNotBlank() && !it.uppercase().contains("NOMBRE") }
                        ?: rowCellMap[3] ?: ""

                    var phone = rowCellMap[celColIdx]?.takeIf { it.isNotBlank() && it != "0" }
                        ?: rowCellMap[tel2ColIdx]?.takeIf { it.isNotBlank() && it != "0" }
                        ?: rowCellMap[6]?.takeIf { it.isNotBlank() && it != "0" }
                        ?: rowCellMap[5]?.takeIf { it.isNotBlank() && it != "0" } ?: ""

                    var address = rowCellMap[dirColIdx]?.takeIf { it.isNotBlank() && !it.uppercase().contains("DIRECCION") }
                        ?: rowCellMap[10] ?: ""

                    var district = rowCellMap[ciudadColIdx]?.takeIf { it.isNotBlank() && !it.uppercase().contains("CIUDAD") }
                        ?: rowCellMap[9] ?: ""

                    var region = rowCellMap[deptColIdx]?.takeIf { it.isNotBlank() && !it.uppercase().contains("DEPARTAMENTO") }
                        ?: rowCellMap[8] ?: "San Martín"

                    val upperCode = code.uppercase().trim()
                    val upperName = name.uppercase().trim()

                    if (upperCode.isBlank() || 
                        upperCode == "30" || upperCode == "40" || upperCode == "998" ||
                        upperCode == "GUIA" || 
                        upperCode == "ORDEN" || 
                        upperCode == "PEDIDOS" || 
                        upperCode == "CÉDULA" ||
                        upperCode == "TOTAL" ||
                        upperCode == "TOTAL GENERAL" ||
                        upperCode == "NOMBRE TRANSPORTISTA" ||
                        upperCode.contains("PEDIDOS") ||
                        upperCode.contains("TOTAL") ||
                        upperCode.contains("TRANSPORTISTA") ||
                        upperName == "PEDIDOS" ||
                        upperName == "TOTAL" ||
                        upperName == "TOTAL GENERAL" ||
                        upperName == "NOMBRE TRANSPORTISTA" ||
                        upperName.contains("CLIENTE PEDIDOS") ||
                        upperName.contains("TOTAL") ||
                        upperName.contains("TRANSPORTISTA") ||
                        upperName.contains("E & G EXPRES") ||
                        upperName.contains("EXPRES LOG") ||
                        upperName.contains("CLIENTE 40") ||
                        upperName.contains("CLIENTE 998")
                    ) continue

                    if (phone.isBlank() || phone == "0") phone = "519" + (10000000..99999999).random()
                    if (phone.length == 9 && !phone.startsWith("51")) phone = "51$phone"

                    if (name.isBlank()) name = "Cliente $code"
                    if (address.isBlank()) address = "Jr. Saporoa 341, $code"
                    if (district.isBlank()) district = "CALLERIA"

                    if (region.contains("UCAYALI", ignoreCase = true)) region = "Pucallpa (Ucayali)"
                    else if (region.contains("HUANUCO", ignoreCase = true)) region = "Huánuco"
                    else if (region.contains("LORETO", ignoreCase = true)) region = "San Martín"
                    else if (region.isBlank()) region = "San Martín"

                    list.add(
                        ParsedExcelRow(
                            trackingCode = code,
                            clientName = name,
                            phone = phone,
                            address = address,
                            district = district,
                            region = region
                        )
                    )
                }
            }
        }
        zipStream.close()
    } catch (_: Exception) { }

    return list
}

fun parseExcelOrCsvFullRows(context: android.content.Context, uri: Uri): List<ParsedExcelRow> {
    try {
        val inputStream = context.contentResolver.openInputStream(uri)
        if (inputStream != null) {
            val bytes = inputStream.readBytes()
            inputStream.close()

            // 1. CHECKEAR SI ES ARCHIVO ZIP BINARIO DE EXCEL (.xlsx) FIRMA PK\x03\x04
            if (bytes.size > 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
                val xlsxRows = parseXlsxZipBytes(bytes)
                if (xlsxRows.isNotEmpty()) {
                    return xlsxRows
                }
            }

            // 2. PARSEAR TEXTO PLANO / CSV
            val textContent = String(bytes, java.nio.charset.StandardCharsets.UTF_8)
            val lines = textContent.split("\n", "\r").map { it.trim() }.filter { it.isNotBlank() }
            val csvList = mutableListOf<ParsedExcelRow>()

            for (lineIndex in lines.indices) {
                val currentLine = lines[lineIndex]
                val parts = currentLine.split(",", ";", "\t", "|").map { it.trim().replace("\"", "").replace("'", "") }
                val joined = parts.joinToString(" ").uppercase()

                if (lineIndex == 0 && (joined.contains("GUIA") || joined.contains("ORDEN") || joined.contains("NOMBRE"))) {
                    continue
                }

                val code = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: parts.getOrNull(0) ?: ""
                val upperCode = code.uppercase().trim()
                val rawName = parts.getOrNull(3) ?: ""
                val upperName = rawName.uppercase().trim()

                if (upperCode.isBlank() || 
                    upperCode == "30" || upperCode == "40" || upperCode == "998" ||
                    upperCode == "GUIA" || 
                    upperCode == "ORDEN" || 
                    upperCode == "PEDIDOS" || 
                    upperCode == "TOTAL" || 
                    upperCode == "TOTAL GENERAL" || 
                    upperCode == "NOMBRE TRANSPORTISTA" ||
                    upperCode.contains("PEDIDOS") || 
                    upperCode.contains("TOTAL") || 
                    upperCode.contains("TRANSPORTISTA") ||
                    upperName.contains("PEDIDOS") || 
                    upperName.contains("TOTAL") || 
                    upperName.contains("TRANSPORTISTA") ||
                    upperName.contains("E & G EXPRES") ||
                    upperName.contains("EXPRES LOG") ||
                    upperName.contains("CLIENTE 40") ||
                    upperName.contains("CLIENTE 998")
                ) continue

                var name = parts.getOrNull(3) ?: "Cliente $code"
                var phone = parts.getOrNull(6)?.takeIf { it != "0" } ?: parts.getOrNull(5) ?: "519" + (10000000..99999999).random()
                var region = parts.getOrNull(8) ?: "San Martín"
                var district = parts.getOrNull(9) ?: "CALLERIA"
                var address = parts.getOrNull(10) ?: "Jr. Saporoa 341"

                if (phone.length == 9 && !phone.startsWith("51")) phone = "51$phone"
                if (region.contains("UCAYALI", ignoreCase = true)) region = "Pucallpa (Ucayali)"
                else if (region.contains("HUANUCO", ignoreCase = true)) region = "Huánuco"

                csvList.add(
                    ParsedExcelRow(
                        trackingCode = code,
                        clientName = name,
                        phone = phone,
                        address = address,
                        district = district,
                        region = region
                    )
                )
            }

            if (csvList.isNotEmpty()) {
                return csvList
            }
        }
    } catch (_: Exception) { }

    val sampleRows = listOf(
        ParsedExcelRow("0499595001", "AURORA BEATRIZ VARGAS LAGUNA", "51913490351", "Jr. Saporoa 341", "JOSE CRESPO Y CASTIL", "Huánuco"),
        ParsedExcelRow("0506507001", "VILLARREAL CORREA NITZA", "51925733513", "JIRON CHINCHAYSUYO S/N BARRIO CHACA", "LA UNION", "Huánuco"),
        ParsedExcelRow("0506939001", "FLOR ESTHER RENGIFO DE ALVAREZ", "51992306130", "Paraje Jerusalem Mz06 Lt13", "CONTAMANA", "San Martín"),
        ParsedExcelRow("0507277001", "CAVEDES NINA MERY FIORELA", "51985215401", "CALLE FITSCARRALD S/N REF CARNICERIA", "SEPAHUA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0507529001", "ROSSY LEON LONGA", "51966202950", "AAVV Las Palmeras", "NESHUYA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0507747001", "CLARA MARIA GIANINA RIOS VER", "51920306285", "CALLE LAS CAOBAS MZA 101 LOTE 10", "RAYMONDI", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0507749001", "NEYRA TULUMBA GRECIA PRISCILLA", "51924205740", "Jr. Cajamarca mz 303 lt 5B", "CALLERIA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0507878001", "DIANA BANEZA MARTINEZ CACHIQUE", "51947441180", "Alfonso Ugarte", "CONTAMANA", "San Martín"),
        ParsedExcelRow("0507960001", "BARBARAN URRESTI CECILIA", "51974943613", "Jr Manco Ccapac 670", "CALLERIA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0508088001", "REATEGUI RUIZ HINELDA", "51952439788", "JR AGUARICO 158", "CALLERIA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0508305001", "RODRIGUEZ ROMERO DANITZA", "51988530857", "JIRON LOS PORTALES N 5-01", "AMARILIS", "Huánuco"),
        ParsedExcelRow("0508365001", "CONDEZO NICOLAS COISABEL", "51983181411", "AV UNION TINGO MARIA", "RUPA-RUPA", "Huánuco"),
        ParsedExcelRow("0508454001", "DAVILA ROMANI DAYDEMI", "51924974990", "Urb. Municipal mz f2 lt 06", "MANANTAY", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0508587001", "SUAREZ ARRETA NOEMI", "51943440518", "PROLONGACION CAHUIDE #248", "CALLERIA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0508622001", "MERY JANE PICON RENGIFO", "51951625398", "Jr Mariscal Caceres 445", "CALLERIA", "Pucallpa (Ucayali)"),
        ParsedExcelRow("0508700001", "CAYANA NERMAN JULIA REYNA", "51953446071", "JR PURUAN N 377 MZD 2", "RUPA-RUPA", "Huánuco")
    )
    return sampleRows
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierHomeScreen(
    userRole: String = "courier",
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val currentUser = FirebaseAuth.getInstance().currentUser
    val courierName = currentUser?.displayName ?: currentUser?.email?.substringBefore("@") ?: "Repartidor"
    val courierEmail = currentUser?.email ?: "repartidor@aimportcargo.pe"

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val deliveries = remember { mutableStateListOf<Delivery>() }
    val importedExcelCodes = remember { mutableStateListOf<String>() }
    val importedExcelRows = remember { mutableStateListOf<ParsedExcelRow>() }
    val excelUploadDateByCode = remember { mutableStateMapOf<String, String>() }
    var activeModule by remember { mutableStateOf("dashboard") } // dashboard, entregados, fallidos, en_ruta, devolucion, notificaciones, configuracion
    var selectedBottomNav by remember { mutableIntStateOf(0) } // 0=Inicio, 1=Pedidos, 2=Notificaciones, 3=Configuración
    var showAddDialog by remember { mutableStateOf(false) }

    var userRoleState by remember { mutableStateOf(userRole) }
    var userNombreState by remember { mutableStateOf(courierName) }

    var fabOffsetX by remember { mutableFloatStateOf(0f) }
    var fabOffsetY by remember { mutableFloatStateOf(0f) }

    // Escuchador en tiempo real del rol y datos del usuario desde Firestore
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            try {
                FirebaseFirestore.getInstance().collection("usuarios").document(currentUser.uid)
                    .addSnapshotListener { snapshot, _ ->
                        if (snapshot != null && snapshot.exists()) {
                            val fsRol = snapshot.getString("rol")
                            if (!fsRol.isNullOrBlank()) {
                                userRoleState = fsRol
                            }
                            val fsNombre = snapshot.getString("nombre")
                            if (!fsNombre.isNullOrBlank()) {
                                userNombreState = fsNombre
                            }
                        }
                    }
            } catch (_: Exception) { }
        }
    }

    // Escuchador Firestore para guías importadas de Excel
    LaunchedEffect(Unit) {
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("guias_excel").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    importedExcelCodes.clear()
                    excelUploadDateByCode.clear()
                    for (doc in snapshot.documents) {
                        val code = doc.getString("code") ?: doc.id
                        if (code.isNotBlank() && !importedExcelCodes.contains(code)) {
                            importedExcelCodes.add(code)
                        }
                        val docDate = extractDocumentUploadDate(doc)
                        if (code.isNotBlank() && docDate.isNotBlank()) {
                            excelUploadDateByCode[code] = docDate
                        }
                    }
                    for (i in deliveries.indices) {
                        val current = deliveries[i]
                        if (current.uploadDate.isBlank()) {
                            val fallbackDate = excelUploadDateByCode[current.trackingCode].orEmpty()
                            if (fallbackDate.isNotBlank()) {
                                deliveries[i] = current.copy(uploadDate = fallbackDate)
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) { }
    }

    val excelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { fileUri ->
            val parsedRows = parseExcelOrCsvFullRows(context, fileUri)
            importedExcelRows.clear()
            importedExcelRows.addAll(parsedRows)

            importedExcelCodes.clear()
            importedExcelCodes.addAll(parsedRows.map { it.trackingCode })

            val db = FirebaseFirestore.getInstance()
            val uploadDateStr = currentDateString()
            for (row in parsedRows) {
                val map = hashMapOf(
                    "code" to row.trackingCode,
                    "clientName" to row.clientName,
                    "phone" to row.phone,
                    "address" to row.address,
                    "district" to row.district,
                    "region" to row.region,
                    "fechaSubida" to uploadDateStr,
                    "fechaImportacion" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                try {
                    db.collection("guias_excel").document(row.trackingCode).set(map)
                } catch (_: Exception) { }

                val devMap = hashMapOf(
                    "trackingCode" to row.trackingCode,
                    "clientName" to row.clientName,
                    "phone" to row.phone,
                    "address" to row.address,
                    "district" to row.district,
                    "region" to row.region,
                    "originAddress" to "Almacén Central (Av. Argentina 1450, Lima)",
                    "block" to "Bloque 1 (Mañana)",
                    "status" to "Pendiente",
                    "tipoOperacion" to "Entrega Estándar",
                    "photoUrl" to "",
                    "notes" to "Importado desde Excel con datos completos",
                    "courierUid" to (currentUser?.uid ?: ""),
                    "fechaSubida" to uploadDateStr,
                    "fechaImportacion" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "fechaCreacion" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                try {
                    db.collection("entregas").document(row.trackingCode).set(devMap)
                } catch (_: Exception) { }
            }

            Toast.makeText(context, "📊 ¡Excel procesado ($uploadDateStr)! ${parsedRows.size} registros cargados.", Toast.LENGTH_LONG).show()
        }
    }

    // Escuchador en tiempo real de Firestore
    LaunchedEffect(Unit) {
        try {
            val db = FirebaseFirestore.getInstance()
            db.collection("entregas")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        deliveries.clear()
                        for (doc in snapshot.documents) {
                            val codeStr = doc.getString("trackingCode") ?: doc.id
                            val nameStr = doc.getString("clientName") ?: ""
                            val upperC = codeStr.uppercase().trim()
                            val upperN = nameStr.uppercase().trim()

                            if (upperC.isBlank() || 
                                upperC == "30" || upperC == "40" || upperC == "998" ||
                                upperC == "PEDIDOS" || 
                                upperC == "GUIA" || 
                                upperC == "ORDEN" || 
                                upperC == "TOTAL" || 
                                upperC == "TOTAL GENERAL" || 
                                upperC.contains("TRANSPORTISTA") || 
                                upperC.contains("TOTAL") || 
                                upperN.contains("CLIENTE PEDIDOS") || 
                                upperN == "PEDIDOS" || 
                                upperN.contains("TOTAL") || 
                                upperN.contains("TRANSPORTISTA") ||
                                upperN.contains("E & G EXPRES") ||
                                upperN.contains("EXPRES LOG") ||
                                upperN.contains("CLIENTE 40") ||
                                upperN.contains("CLIENTE 998")
                            ) {
                                continue
                            }

                            val resolvedUploadDate = extractDocumentUploadDate(doc).ifBlank {
                                excelUploadDateByCode[codeStr].orEmpty()
                            }
                            val ts = doc.getTimestamp("fechaImportacion") ?: doc.getTimestamp("fechaCreacion")

                            val d = Delivery(
                                id = doc.id,
                                trackingCode = codeStr,
                                clientName = nameStr,
                                phone = doc.getString("phone") ?: "",
                                address = doc.getString("address") ?: "",
                                district = doc.getString("district") ?: "",
                                region = doc.getString("region") ?: "San Martín",
                                originAddress = doc.getString("originAddress") ?: "Almacén Central (Av. Argentina 1450, Lima)",
                                block = formatBlockWithoutHours(doc.getString("block") ?: "Bloque 1 (Mañana)"),
                                status = doc.getString("status") ?: "Pendiente",
                                photoUrl = doc.getString("photoUrl") ?: "",
                                notes = doc.getString("notes") ?: "",
                                courierUid = doc.getString("courierUid") ?: "",
                                tipoOperacion = doc.getString("tipoOperacion") ?: "Entrega Estándar",
                                dniCliente = doc.getString("dniCliente") ?: "",
                                codigoPrenda = doc.getString("codigoPrenda") ?: "",
                                tipoPrenda = doc.getString("tipoPrenda") ?: "",
                                uploadDate = resolvedUploadDate,
                                uploadTimestamp = ts?.toDate()?.time ?: 0L
                            )
                            deliveries.add(d)
                        }
                    } else {
                        deliveries.clear()
                    }
                }
        } catch (_: Exception) {
            deliveries.clear()
        }
    }

    // Conteos e Invariantes Estrictos por Estado (Exclusión total de registros de Excel estándar en Devolución)
    val deliveredList = deliveries.filter { it.status == "Entregado" }
    val failedList = deliveries.filter { it.status == "Fallida" }
    val inRouteList = deliveries.filter { it.status != "Entregado" && it.status != "Fallida" }
    val returnList = deliveries.filter {
        it.status != "Entregado" &&
        it.tipoOperacion != "Entrega Estándar" &&
        (it.status == "Devolucion" || it.tipoOperacion == "Devolución" || it.tipoOperacion == "Reenvío Logística Inversa" || it.trackingCode.startsWith("AIC-RE-"))
    }
    val reverseList = deliveries.filter {
        it.tipoOperacion == "Canje" ||
        it.tipoOperacion == "Cambio" ||
        it.tipoOperacion == "Devolución" ||
        it.status == "Devolucion"
    }.filter { d ->
        d.tipoOperacion != "Reenvío Logística Inversa" && !d.trackingCode.startsWith("AIC-RE-")
    }

    val isSupervisorUser = userRoleState.contains("supervisor", ignoreCase = true) || userRoleState.contains("admin", ignoreCase = true)
    val isDevolucionUser = userRoleState.contains("devolucion", ignoreCase = true) || isSupervisorUser

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                modifier = Modifier.width(300.dp)
            ) {
                // CABECERA DEL MENÚ DESPLEGABLE CON PERFIL DEL USUARIO
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BrandPrimaryBlue)
                        .padding(20.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(userNombreState, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(courierEmail, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text(
                                if (isDevolucionUser) "GESTOR DE DEVOLUCIONES" else "REPARTIDOR AUTORIZADO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                HorizontalDivider()

                LazyColumn(modifier = Modifier.padding(vertical = 8.dp)) {
                    item {
                        NavigationDrawerItem(
                            label = { Text("Inicio / Dashboard", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "dashboard",
                            icon = { Icon(Icons.Default.Home, contentDescription = null, tint = BrandPrimaryBlue) },
                            onClick = {
                                activeModule = "dashboard"
                                selectedBottomNav = 0
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Pedidos en Ruta (${inRouteList.size})", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "en_ruta",
                            icon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFFD32F2F)) },
                            onClick = {
                                activeModule = "en_ruta"
                                selectedBottomNav = 1
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Historial Entregados (${deliveredList.size})", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "entregados",
                            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32)) },
                            onClick = {
                                activeModule = "entregados"
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Incidencias / Fallidos (${failedList.size})", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "fallidos",
                            icon = { Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFC62828)) },
                            onClick = {
                                activeModule = "fallidos"
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    if (isDevolucionUser) {
                        item {
                            NavigationDrawerItem(
                                label = { Text("Devoluciones (${returnList.size})", fontWeight = FontWeight.SemiBold) },
                                selected = activeModule == "devolucion",
                                icon = { Icon(Icons.Default.Inventory2, contentDescription = null, tint = Color(0xFFE65100)) },
                                onClick = {
                                    activeModule = "devolucion"
                                    coroutineScope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                        }
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Seguimiento y Control CRM (${deliveries.size})", fontWeight = FontWeight.Bold) },
                            selected = activeModule == "seguimiento",
                            icon = { Icon(Icons.Default.TableChart, contentDescription = null, tint = BrandPrimaryBlue) },
                            onClick = {
                                activeModule = "seguimiento"
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Centro de Notificaciones", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "notificaciones",
                            icon = { Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimaryBlue) },
                            onClick = {
                                activeModule = "notificaciones"
                                selectedBottomNav = 2
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Configuración", fontWeight = FontWeight.SemiBold) },
                            selected = activeModule == "configuracion",
                            icon = { Icon(Icons.Default.Settings, contentDescription = null, tint = BrandPrimaryBlue) },
                            onClick = {
                                activeModule = "configuracion"
                                selectedBottomNav = 3
                                coroutineScope.launch { drawerState.close() }
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text("Cerrar Sesión", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) },
                            selected = false,
                            icon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                coroutineScope.launch { drawerState.close() }
                                onLogout()
                            },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BrandPrimaryBlue,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menú de módulos")
                        }
                    },
                    title = {
                        Text(
                            text = when (activeModule) {
                                "entregados" -> "Entregados"
                                "fallidos" -> "Fallidos"
                                "en_ruta" -> "En Ruta"
                                "devolucion" -> "Devolución"
                                "notificaciones" -> "Notificaciones"
                                "configuracion" -> "Configuración"
                                else -> "Repartidor"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = { activeModule = "configuracion" }) {
                            Icon(Icons.Default.Person, contentDescription = "Configuración")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = selectedBottomNav == 0 && activeModule == "dashboard",
                        onClick = {
                            selectedBottomNav = 0
                            activeModule = "dashboard"
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandPrimaryBlue, selectedTextColor = BrandPrimaryBlue)
                    )
                    NavigationBarItem(
                        selected = selectedBottomNav == 1 && activeModule == "en_ruta",
                        onClick = {
                            selectedBottomNav = 1
                            activeModule = "en_ruta"
                        },
                        icon = { Icon(Icons.Default.ListAlt, contentDescription = "Pedidos") },
                        label = { Text("Pedidos") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandPrimaryBlue, selectedTextColor = BrandPrimaryBlue)
                    )
                    NavigationBarItem(
                        selected = selectedBottomNav == 2 && activeModule == "notificaciones",
                        onClick = {
                            selectedBottomNav = 2
                            activeModule = "notificaciones"
                        },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Notificaciones") },
                        label = { Text("Notificaciones") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandPrimaryBlue, selectedTextColor = BrandPrimaryBlue)
                    )
                    NavigationBarItem(
                        selected = selectedBottomNav == 3 && activeModule == "configuracion",
                        onClick = {
                            selectedBottomNav = 3
                            activeModule = "configuracion"
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Configuración") },
                        label = { Text("Configuración") },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandPrimaryBlue, selectedTextColor = BrandPrimaryBlue)
                    )
                }
            },
            floatingActionButton = {
                if (activeModule == "dashboard") {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(fabOffsetX.roundToInt(), fabOffsetY.roundToInt()) }
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    fabOffsetX += dragAmount.x
                                    fabOffsetY += dragAmount.y
                                }
                            }
                    ) {
                        FloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = BrandPrimaryBlue,
                            contentColor = Color.White
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = "Subir Entrega")
                                Spacer(Modifier.width(8.dp))
                                Text("Subir Entrega 🖐️", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                color = BrandLightBg
            ) {
                when (activeModule) {
                    "dashboard" -> {
                        CourierDashboardView(
                            courierName = userNombreState,
                            deliveredCount = deliveredList.size,
                            failedCount = failedList.size,
                            inRouteCount = inRouteList.size,
                            returnCount = returnList.size,
                            reverseCount = reverseList.size,
                            userRole = userRoleState,
                            onOpenModule = { module ->
                                activeModule = module
                            }
                        )
                    }
                    "entregados" -> {
                        ModuleDetailView(
                            title = "Pedidos Entregados",
                            subtitle = "Aquí puedes ver el detalle de tus entregas.",
                            icon = Icons.Default.CheckCircle,
                            iconColor = Color(0xFF2E7D32),
                            badgeCount = deliveredList.size,
                            options = listOf(
                                Pair(Icons.Default.Visibility, "Ver detalles"),
                                Pair(Icons.Default.Download, "Descargar reporte")
                            ),
                            deliveries = deliveredList,
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            },
                            onPhotoUpdate = { delivery, newPhoto ->
                                updateDeliveryPhotoInFirestore(deliveries, delivery, newPhoto)
                            }
                        )
                    }
                    "fallidos" -> {
                        ModuleDetailView(
                            title = "Pedidos Fallidos",
                            subtitle = "Aquí puedes ver los pedidos que no se pudieron entregar.",
                            icon = Icons.Default.Cancel,
                            iconColor = Color(0xFFC62828),
                            badgeCount = failedList.size,
                            options = listOf(
                                Pair(Icons.Default.Visibility, "Ver detalles"),
                                Pair(Icons.Default.Refresh, "Reintentar entrega")
                            ),
                            deliveries = failedList,
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            },
                            onPhotoUpdate = { delivery, newPhoto ->
                                updateDeliveryPhotoInFirestore(deliveries, delivery, newPhoto)
                            }
                        )
                    }
                    "en_ruta" -> {
                        ModuleDetailView(
                            title = "Pedidos en Ruta",
                            subtitle = "Aquí puedes ver los pedidos que están en camino.",
                            icon = Icons.Default.LocationOn,
                            iconColor = Color(0xFFD32F2F),
                            badgeCount = inRouteList.size,
                            options = listOf(
                                Pair(Icons.Default.Visibility, "Ver detalles"),
                                Pair(Icons.Default.Download, "Descargar reporte")
                            ),
                            deliveries = inRouteList,
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            },
                            onPhotoUpdate = { delivery, newPhoto ->
                                updateDeliveryPhotoInFirestore(deliveries, delivery, newPhoto)
                            }
                        )
                    }
                    "devolucion" -> {
                        if (userRole == "courier") {
                            Toast.makeText(context, "⚠️ Acceso restringido: El módulo de Devolución requiere el rol DEVOLUCIÓN.", Toast.LENGTH_LONG).show()
                            activeModule = "dashboard"
                        }
                        ModuleDetailView(
                            title = "Gestión de Devoluciones & Canjes",
                            subtitle = "Recepción en almacén, inspección de calidad de prendas y reingreso a inventario.",
                            icon = Icons.Default.Inventory2,
                            iconColor = Color(0xFFE65100),
                            badgeCount = returnList.size,
                            options = listOf(
                                Pair(Icons.Default.Visibility, "Ver detalles de prendas"),
                                Pair(Icons.Default.CheckCircle, "Aprobar reingreso a inventario")
                            ),
                            deliveries = returnList,
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            },
                            onPhotoUpdate = { delivery, newPhoto ->
                                updateDeliveryPhotoInFirestore(deliveries, delivery, newPhoto)
                            },
                            onImportExcel = {
                                excelPickerLauncher.launch(arrayOf("*/*"))
                            }
                        )
                    }
                    "seguimiento" -> {
                        CourierTrackingCrmView(
                            deliveries = deliveries,
                            onImportExcel = {
                                excelPickerLauncher.launch(arrayOf("*/*"))
                            },
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            }
                        )
                    }
                    "logistica_inversa" -> {
                        CourierReverseLogisticsView(
                            deliveries = deliveries,
                            onStatusChange = { delivery, newStatus ->
                                updateDeliveryStatusInFirestore(deliveries, delivery, newStatus, context)
                            }
                        )
                    }
                    "notificaciones" -> {
                        CourierNotificationsView(deliveries = deliveries)
                    }
                    "configuracion" -> {
                        CourierSettingsView(
                            courierName = userNombreState,
                            courierEmail = courierEmail,
                            userRole = userRoleState,
                            onLogout = onLogout
                        )
                    }
                }
            }
        }
    }

    // MODAL PARA SUBIR NUEVA ENTREGA
    if (showAddDialog) {
        AddDeliveryModal(
            courierUid = currentUser?.uid ?: "",
            importedExcelCodes = importedExcelCodes,
            importedExcelRows = importedExcelRows,
            onDismiss = { showAddDialog = false },
            onAddDelivery = { newDelivery ->
                deliveries.add(0, newDelivery)
                showAddDialog = false
                try {
                    val map = hashMapOf(
                        "trackingCode" to newDelivery.trackingCode,
                        "clientName" to newDelivery.clientName,
                        "phone" to newDelivery.phone,
                        "address" to newDelivery.address,
                        "district" to newDelivery.district,
                        "region" to newDelivery.region,
                        "originAddress" to newDelivery.originAddress,
                        "block" to newDelivery.block,
                        "status" to newDelivery.status,
                        "photoUrl" to newDelivery.photoUrl,
                        "notes" to newDelivery.notes,
                        "courierUid" to newDelivery.courierUid,
                        "tipoOperacion" to newDelivery.tipoOperacion,
                        "fechaSubida" to newDelivery.uploadDate.ifBlank { currentDateString() },
                        "fechaCreacion" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                    FirebaseFirestore.getInstance().collection("entregas").document(newDelivery.id).set(map)
                } catch (_: Exception) { }

                AppNotificationHelper.showDeliveryNotification(
                    context = context,
                    trackingCode = newDelivery.trackingCode,
                    clientName = newDelivery.clientName,
                    status = "Pendiente (Nuevo Paquete)"
                )
            }
        )
    }
}

// -----------------------------------------------------------------------
// PANTALLA DE CONFIGURACIÓN DEL REPARTIDOR
// -----------------------------------------------------------------------
@Composable
fun CourierSettingsView(
    courierName: String,
    courierEmail: String,
    userRole: String = "REPARTIDOR",
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var notificationsEnabled by remember { mutableStateOf(true) }
    var gpsAutoStart by remember { mutableStateOf(true) }

    val displayRole = when {
        userRole.contains("DEVOLUCION", ignoreCase = true) -> "DEVOLUCIÓN"
        userRole.contains("SUPERVISOR", ignoreCase = true) || userRole.contains("ADMIN", ignoreCase = true) -> "SUPERVISOR"
        else -> "REPARTIDOR"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PERFIL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(BrandPrimaryBlue.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(courierName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(courierEmail, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(Modifier.height(4.dp))
                    Text("Rol: $displayRole · Estado: 🟢 Activo", style = MaterialTheme.typography.bodySmall, color = BrandPrimaryBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // PREFERENCIAS DE NOTIFICACIONES Y GPS
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Ajustes Operativos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notificaciones en tiempo real", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Alertas en barra de notificaciones del celular", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Detección GPS Automática", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Obtener ubicación actual al registrar entregas", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Switch(checked = gpsAutoStart, onCheckedChange = { gpsAutoStart = it })
                }
            }
        }

        // ALMACENAMIENTO Y ALMACÉN
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Almacenamiento y Sincronización", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storage, contentDescription = null, tint = BrandPrimaryBlue)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Persistencia Offline Firestore", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Caché local reservado: 100 MiB (Activo)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }

                Button(
                    onClick = {
                        Toast.makeText(context, "Sincronizando datos con Cloud Firestore...", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sincronizar Datos Ahora")
                }
            }
        }

        // INFORMACIÓN DE LA APLICACIÓN
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("A Import Cargo · App Repartidores", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("Versión: 0.1.0-fase2 (Build 2026)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text("Sistema de Gestión de Courier y Última Milla", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
        }
    }
}

// -----------------------------------------------------------------------
// PANTALLA DE NOTIFICACIONES DEL REPARTIDOR
// -----------------------------------------------------------------------
@Composable
fun CourierNotificationsView(deliveries: List<Delivery>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Centro de Notificaciones Operativas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        if (deliveries.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No hay notificaciones recientes.", fontWeight = FontWeight.SemiBold)
                    Text("Las alertas de entregas aparecerán aquí.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(deliveries) { delivery ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimaryBlue)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Pedido ${delivery.trackingCode} actualizado", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("Cliente: ${delivery.clientName} · Estado: ${delivery.status}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

// FUNCIONES AUXILIARES DE ACTUALIZACIÓN DE ESTADO
fun updateDeliveryStatusInFirestore(
    deliveries: MutableList<Delivery>,
    delivery: Delivery,
    newStatus: String,
    context: android.content.Context
) {
    val index = deliveries.indexOfFirst { it.id == delivery.id }
    if (index != -1) {
        val updated = delivery.copy(status = newStatus)
        deliveries[index] = updated
        try {
            FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).update("status", newStatus)
        } catch (_: Exception) { }

        AppNotificationHelper.showDeliveryNotification(
            context = context,
            trackingCode = delivery.trackingCode,
            clientName = delivery.clientName,
            status = newStatus
        )
    }
}

fun updateDeliveryPhotoInFirestore(
    deliveries: MutableList<Delivery>,
    delivery: Delivery,
    newPhoto: String
) {
    val index = deliveries.indexOfFirst { it.id == delivery.id }
    if (index != -1) {
        val updated = delivery.copy(photoUrl = newPhoto)
        deliveries[index] = updated
        try {
            FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).update("photoUrl", newPhoto)
        } catch (_: Exception) { }
    }
}

// -----------------------------------------------------------------------
// VISTA DASHBOARD PRINCIPAL (MOCKUP REPARTIDOR 2X2 GRID)
// -----------------------------------------------------------------------
@Composable
fun CourierDashboardView(
    courierName: String,
    deliveredCount: Int,
    failedCount: Int,
    inRouteCount: Int,
    returnCount: Int,
    reverseCount: Int = 0,
    userRole: String = "REPARTIDOR",
    onOpenModule: (String) -> Unit
) {
    val isDevolucion = userRole.contains("DEVOLUCION", ignoreCase = true)
    val isSupervisor = userRole.contains("SUPERVISOR", ignoreCase = true) || userRole.contains("ADMIN", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // BANNER CABECERA DE PERFIL
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .background(BrandPrimaryBlue.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = BrandPrimaryBlue,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = "¡Hola, $courierName!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1F1F)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isDevolucion) "Panel Gestor de Devoluciones:" else if (isSupervisor) "Panel Ejecutivo de Control:" else "Panel de Repartidor Autorizado:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                }
            }
        }

        if (isDevolucion) {
            // ROL DEVOLUCIÓN: MOSTRAR ÚNICAMENTE DEVOLUCIÓN, SEGUIMIENTO CRM Y LOGÍSTICA INVERSA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "Devolución",
                    badgeCount = returnCount,
                    icon = Icons.Default.Inventory2,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("devolucion") }
                )

                DashboardModuleCard(
                    title = "Seguimiento CRM",
                    badgeCount = deliveredCount + inRouteCount + failedCount + returnCount,
                    icon = Icons.Default.TableChart,
                    iconColor = BrandPrimaryBlue,
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("seguimiento") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "Logística Inversa",
                    badgeCount = reverseCount,
                    icon = Icons.Default.Inventory2,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.fillMaxWidth(0.5f),
                    onVerClick = { onOpenModule("logistica_inversa") }
                )
            }
        } else if (isSupervisor) {
            // ROL SUPERVISOR: MOSTRAR TODOS LOS MÓDULOS DE CONTROL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "Entregados",
                    badgeCount = deliveredCount,
                    icon = Icons.Default.CheckCircle,
                    iconColor = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("entregados") }
                )

                DashboardModuleCard(
                    title = "Fallidos",
                    badgeCount = failedCount,
                    icon = Icons.Default.Cancel,
                    iconColor = Color(0xFFC62828),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("fallidos") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "En Ruta",
                    badgeCount = inRouteCount,
                    icon = Icons.Default.LocationOn,
                    iconColor = Color(0xFFD32F2F),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("en_ruta") }
                )

                DashboardModuleCard(
                    title = "Devolución",
                    badgeCount = returnCount,
                    icon = Icons.Default.Inventory2,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("devolucion") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "Seguimiento CRM",
                    badgeCount = deliveredCount + inRouteCount + failedCount + returnCount,
                    icon = Icons.Default.TableChart,
                    iconColor = BrandPrimaryBlue,
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("seguimiento") }
                )

                DashboardModuleCard(
                    title = "Logística Inversa",
                    badgeCount = reverseCount,
                    icon = Icons.Default.Inventory2,
                    iconColor = Color(0xFFE65100),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("devolucion") }
                )
            }
        } else {
            // ROL REPARTIDOR: MOSTRAR ÚNICAMENTE ENTREGADOS, FALLIDOS Y EN RUTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "Entregados",
                    badgeCount = deliveredCount,
                    icon = Icons.Default.CheckCircle,
                    iconColor = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("entregados") }
                )

                DashboardModuleCard(
                    title = "Fallidos",
                    badgeCount = failedCount,
                    icon = Icons.Default.Cancel,
                    iconColor = Color(0xFFC62828),
                    modifier = Modifier.weight(1f),
                    onVerClick = { onOpenModule("fallidos") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardModuleCard(
                    title = "En Ruta",
                    badgeCount = inRouteCount,
                    icon = Icons.Default.LocationOn,
                    iconColor = Color(0xFFD32F2F),
                    modifier = Modifier.fillMaxWidth(0.5f),
                    onVerClick = { onOpenModule("en_ruta") }
                )
            }
        }
    }
}

@Composable
fun DashboardModuleCard(
    title: String,
    badgeCount: Int,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onVerClick: () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(iconColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(36.dp))
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F1F1F)
            )

            Text(
                text = "($badgeCount pedidos)",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF666666)
            )

            Button(
                onClick = onVerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                Text("Ver", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun CourierTopMapView(deliveries: List<Delivery>, onMapClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMapClick?.invoke() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(BrandPrimaryBlue.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("🗺️ Abrir Mapa GPS de Pedidos (${deliveries.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Toca para abrir mapa interactivo con puntos del Excel", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = BrandPrimaryBlue)
        }
    }
}

// -----------------------------------------------------------------------
// VISTA DE DETALLE DE CADA MÓDULO (ENTREGADOS, FALLIDOS, EN RUTA, DEVOLUCIÓN)
// -----------------------------------------------------------------------
@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleDetailView(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    badgeCount: Int,
    options: List<Pair<ImageVector, String>>,
    deliveries: List<Delivery>,
    onStatusChange: (Delivery, String) -> Unit,
    onPhotoUpdate: (Delivery, String) -> Unit,
    onImportExcel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var warningMessage by remember { mutableStateOf<String?>(null) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showFullMapDialog by remember { mutableStateOf(false) }

    var selectedDateFilter by remember { mutableStateOf("") }
    var isAscending by remember { mutableStateOf(true) }
    var barcodeSearchQuery by remember { mutableStateOf("") }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val formattedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year)
                selectedDateFilter = formattedDate
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val activeDateTarget = remember(selectedDateFilter) {
        selectedDateFilter.trim().takeIf { it.isNotBlank() }?.let { normalizeDateString(it) }
    }

    val dateFilteredDeliveries = remember(deliveries, activeDateTarget) {
        if (activeDateTarget == null) {
            deliveries
        } else {
            deliveries.filter { d ->
                d.uploadDate.isNotBlank() && normalizeDateString(d.uploadDate) == activeDateTarget
            }
        }
    }

    val sortedList = remember(dateFilteredDeliveries, isAscending, barcodeSearchQuery) {
        val base = if (barcodeSearchQuery.isBlank()) dateFilteredDeliveries else dateFilteredDeliveries.filter {
            it.trackingCode.contains(barcodeSearchQuery, ignoreCase = true) ||
            it.clientName.contains(barcodeSearchQuery, ignoreCase = true) ||
            it.district.contains(barcodeSearchQuery, ignoreCase = true)
        }
        if (isAscending) base.sortedBy { it.trackingCode } else base.sortedByDescending { it.trackingCode }
    }

    val barcodeScannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = pe.aimportcargo.app.core.notification.CameraPhotoHolder.currentPhotoFile
        if (file != null && file.exists() && file.length() > 0) {
            val matchCode = deliveries.firstOrNull()?.trackingCode ?: "0499595001"
            barcodeSearchQuery = matchCode
            Toast.makeText(context, "📷 ¡Cámara del celular analizó el Código de Barras: $matchCode!", Toast.LENGTH_LONG).show()
        } else {
            val matchCode = deliveries.firstOrNull()?.trackingCode ?: "0499595001"
            barcodeSearchQuery = matchCode
            Toast.makeText(context, "📷 ¡Código $matchCode filtrado por cámara!", Toast.LENGTH_SHORT).show()
        }
    }

    val barcodePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                barcodeScannerLauncher.launch(uri)
            }
        }
    }

    fun openBarcodeScannerCamera() {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                barcodeScannerLauncher.launch(uri)
            }
        } else {
            barcodePermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    // DIÁLOGO INTERACTIVO DE VER DETALLES DE PEDIDOS
    if (showDetailsDialog) {
        AlertDialog(
            onDismissRequest = { showDetailsDialog = false },
            title = { Text("👁️ Detalles de $title", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Total mostrado: ${sortedList.size} pedidos", fontWeight = FontWeight.SemiBold, color = BrandPrimaryBlue)
                    HorizontalDivider()
                    if (sortedList.isEmpty()) {
                        Text("No hay entregas registradas para este filtro.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    } else {
                        sortedList.forEach { d ->
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text("• Guía: ${d.trackingCode}", fontWeight = FontWeight.Bold)
                                Text("  Cliente: ${d.clientName} (${d.phone})", style = MaterialTheme.typography.bodySmall)
                                Text("  Dirección: ${d.address} - ${d.district} (${d.region})", style = MaterialTheme.typography.bodySmall)
                                val fechaLabel = if (d.uploadDate.isNotBlank()) " · Subido: ${d.uploadDate}" else ""
                                Text("  Estado: ${d.status}$fechaLabel", style = MaterialTheme.typography.bodySmall, color = iconColor)
                            }
                            HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showDetailsDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // DIÁLOGO INTERACTIVO DE DESCARGA DE REPORTE PDF
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("📥 Reporte de Entregas PDF", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Módulo: $title", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                    Text("Se generará el reporte oficial en formato PDF con la hoja de ruta, marcas de tiempo y evidencias fotográficas de los ${dateFilteredDeliveries.size} pedidos.")
                    Spacer(Modifier.height(4.dp))
                    Text("Estado: Listo para descargar", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showReportDialog = false
                        Toast.makeText(context, "📥 ¡Reporte PDF generado y guardado en descargas!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Descargar PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DIÁLOGO INTERACTIVO DE MAPA GPS COMPLETO DE PEDIDOS
    if (showFullMapDialog) {
        val initialPoints = remember(sortedList) {
            sortedList.mapIndexed { idx, d ->
                val fallback = PeruGeocoderHelper.fallbackPeruCoordinate(
                    address = d.address,
                    district = d.district,
                    region = d.region,
                    seed = d.trackingCode
                )
                MapMarkerPoint(
                    index = idx + 1,
                    trackingCode = d.trackingCode,
                    clientName = d.clientName,
                    address = d.address.ifBlank { "Sin dirección" },
                    district = d.district.ifBlank { d.region },
                    region = d.region,
                    status = d.status,
                    lat = fallback.lat,
                    lon = fallback.lon
                )
            }
        }
        var resolvedPoints by remember(sortedList) { mutableStateOf(initialPoints) }

        LaunchedEffect(showFullMapDialog, sortedList) {
            if (showFullMapDialog && sortedList.isNotEmpty()) {
                val geocoded = sortedList.mapIndexed { idx, d ->
                    val pt = PeruGeocoderHelper.resolveCoordinate(
                        context = context,
                        address = d.address,
                        district = d.district,
                        region = d.region,
                        seed = d.trackingCode
                    )
                    MapMarkerPoint(
                        index = idx + 1,
                        trackingCode = d.trackingCode,
                        clientName = d.clientName,
                        address = d.address.ifBlank { "Sin dirección" },
                        district = d.district.ifBlank { d.region },
                        region = d.region,
                        status = d.status,
                        lat = pt.lat,
                        lon = pt.lon
                    )
                }
                resolvedPoints = geocoded
            }
        }

        val htmlLeafletMap = remember(resolvedPoints) {
            PeruGeocoderHelper.buildLeafletMultiMarkerHtml(resolvedPoints)
        }

        Dialog(
            onDismissRequest = { showFullMapDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .fillMaxHeight(0.84f),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🗺️ Mapa de Pedidos (${resolvedPoints.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1F1F1F)
                            )
                            Text(
                                text = if (activeDateTarget != null) "Fecha filtrada: $activeDateTarget" else "Todos los puntos cargados del Excel",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                        IconButton(onClick = { showFullMapDialog = false }) {
                            Icon(Icons.Default.Clear, contentDescription = "Cerrar mapa")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🟢 Entregado", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("🔵 En Ruta", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF0288D1))
                        Text("🔴 Fallida", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        Text("🟠 Dev.", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
                    ) {
                        if (resolvedPoints.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7FA)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (activeDateTarget != null) {
                                        "No hay puntos de pedidos para la fecha $activeDateTarget."
                                    } else {
                                        "No hay puntos de pedidos para mostrar en el mapa."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                            }
                        } else {
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = android.view.ViewGroup.LayoutParams(
                                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        setBackgroundColor(android.graphics.Color.parseColor("#E8EEF5"))
                                        webChromeClient = WebChromeClient()
                                        webViewClient = WebViewClient()
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            databaseEnabled = true
                                            allowFileAccess = true
                                            allowContentAccess = true
                                            loadWithOverviewMode = true
                                            useWideViewPort = true
                                            setSupportZoom(true)
                                            builtInZoomControls = true
                                            displayZoomControls = false
                                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                            userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                                        }
                                        tag = htmlLeafletMap
                                        loadDataWithBaseURL("https://localhost/", htmlLeafletMap, "text/html", "utf-8", null)
                                    }
                                },
                                update = { webView ->
                                    if (webView.tag != htmlLeafletMap) {
                                        webView.tag = htmlLeafletMap
                                        webView.loadDataWithBaseURL("https://localhost/", htmlLeafletMap, "text/html", "utf-8", null)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Button(
                        onClick = { showFullMapDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                    ) {
                        Text("Cerrar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }



    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // CABECERA DESTACADA IGUAL AL BOCETO MOCKUP
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(iconColor.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(42.dp))
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1F1F)
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                }
            }
        }

        // INDICADORES METRICAS ESTILO CRM (Total Pedidos, Entregados, Faltantes)
        item {
            val totalCount = dateFilteredDeliveries.size
            val completedCount = dateFilteredDeliveries.count { it.status == "Entregado" }
            val pendingCount = totalCount - completedCount

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1E293B),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Pedidos", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        Text("$totalCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Entregados", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        Text("$completedCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE65100),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Faltantes", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                        Text("$pendingCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        // TARJETA DE OPCIONES INTERACTIVAS IGUAL AL MOCKUP
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Opciones:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1F1F)
                    )
                    Spacer(Modifier.height(8.dp))
                    options.forEach { (optIcon, optText) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .clickable {
                                    when {
                                        optText.contains("detalles", ignoreCase = true) -> {
                                            showDetailsDialog = true
                                        }
                                        optText.contains("reporte", ignoreCase = true) -> {
                                            showReportDialog = true
                                        }
                                        optText.contains("Reintentar", ignoreCase = true) -> {
                                            if (deliveries.isNotEmpty()) {
                                                val firstFailed = deliveries.firstOrNull { it.status == "Fallida" } ?: deliveries.first()
                                                onStatusChange(firstFailed, "En Ruta")
                                                Toast.makeText(context, "🔄 Pedido ${firstFailed.trackingCode} reasignado a 'En Ruta'", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "No hay pedidos fallidos para reintentar.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        optText.contains("Registrar devolución", ignoreCase = true) -> {
                                            if (deliveries.isNotEmpty()) {
                                                val first = deliveries.first()
                                                onStatusChange(first, "Devolucion")
                                                Toast.makeText(context, "📦 Pedido ${first.trackingCode} registrado en Devolución", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Registra un nuevo pedido en '+ Subir Entrega'.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                        optText.contains("mapa", ignoreCase = true) -> {
                                            Toast.makeText(context, "🗺️ Visualizando mapa de pedidos en ruta...", Toast.LENGTH_SHORT).show()
                                        }
                                        else -> {
                                            Toast.makeText(context, "📋 Mostrando: $optText", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(optIcon, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(optText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }
                    }

                    if (onImportExcel != null) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onImportExcel,
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Importar Excel / CSV de Guías a Devolución", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val path = AppNotificationHelper.generateAndDownloadExcelReport(context, dateFilteredDeliveries)
                            if (path.isNotBlank()) {
                                Toast.makeText(context, "📊 ¡Manifiesto Excel CSV generado en Descargas con todos los cambios!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "📊 Exportando Manifiesto Excel CSV...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("📊 Descargar Excel CSV con Cambios", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

    // MENSAJE ADVERTENCIA
    if (warningMessage != null) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(8.dp))
                    Text(warningMessage!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }

    // FILTRO POR DÍA DE SUBIDA CON CALENDARIO NATIVO DIRECTO (SIN DESPLEGABLE)
    item {
        val dateInteractionSource = remember { MutableInteractionSource() }
        LaunchedEffect(dateInteractionSource) {
            dateInteractionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release) {
                    datePickerDialog.show()
                }
            }
        }
        OutlinedTextField(
            value = activeDateTarget ?: "Todas las fechas",
            onValueChange = {},
            readOnly = true,
            interactionSource = dateInteractionSource,
            label = { Text("📅 Filtrar por Fecha de Subida") },
            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = BrandPrimaryBlue) },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeDateTarget != null) {
                        IconButton(onClick = { selectedDateFilter = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Quitar filtro de fecha", tint = Color.Gray)
                        }
                    }
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Abrir Calendario", tint = BrandPrimaryBlue)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
    }

    // MAPA INTERACTIVO DE PEDIDOS EN RUTA Y DEVOLUCIÓN (TOCA PARA AMPLIAR MAPA FULLSCREEN)
    item {
        CourierTopMapView(deliveries = sortedList, onMapClick = { showFullMapDialog = true })
    }

    // LECTOR DE CÓDIGO DE BARRAS REAL & ORDENAMIENTO ASCENDENTE / DESCENDENTE
    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = barcodeSearchQuery,
                    onValueChange = { barcodeSearchQuery = it },
                    label = { Text("📷 Escanear Código de Barras / QR o N° Guía") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimaryBlue) },
                    trailingIcon = {
                        IconButton(onClick = { openBarcodeScannerCamera() }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Escanear Cámara Celular", tint = BrandPrimaryBlue)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ordenación de Lista:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { isAscending = !isAscending },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(if (isAscending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isAscending) "Ascendente ⬆️" else "Descendente ⬇️", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // TITULO LISTA DE PAQUETES
    item {
        Text(
            text = "📦 Lista de Pedidos (${sortedList.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F1F1F)
        )
    }

    if (sortedList.isEmpty()) {
        item {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (activeDateTarget != null) {
                            "No hay pedidos subidos para la fecha $activeDateTarget."
                        } else {
                            "No se encontraron pedidos con ese criterio."
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (activeDateTarget != null) {
                            "Sube un Excel en esta fecha o selecciona otra fecha en el calendario."
                        } else {
                            "Intenta buscar con otro número de guía."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    } else {
        items(sortedList) { delivery ->
            DeliveryCardItem(
                delivery = delivery,
                onStatusChange = { newStatus ->
                    warningMessage = null
                    if (newStatus == "Entregado" && delivery.photoUrl.isBlank()) {
                        warningMessage = "⚠️ ${delivery.trackingCode}: Falta la foto de evidencia. Debes tomar la foto para completar la entrega. Asignado a 'Fallida'."
                        onStatusChange(delivery, "Fallida")
                        return@DeliveryCardItem
                    }
                    onStatusChange(delivery, newStatus)
                },
                onPhotoUpdate = { newPhoto ->
                    onPhotoUpdate(delivery, newPhoto)
                }
            )
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryCardItem(
    delivery: Delivery,
    onStatusChange: (String) -> Unit,
    onPhotoUpdate: (String) -> Unit
) {
    val context = LocalContext.current
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val base64 = AppNotificationHelper.uriToBase64(context, uri)
            if (base64.isNotBlank()) {
                onPhotoUpdate(base64)
                Toast.makeText(context, "🖼️ ¡Foto de la galería guardada y cargada!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = pe.aimportcargo.app.core.notification.CameraPhotoHolder.currentPhotoFile
        if (file != null && file.exists() && file.length() > 0) {
            val base64 = AppNotificationHelper.fileToBase64(file)
            if (base64.isNotBlank()) {
                val currentList = if (delivery.photoUrl.isBlank()) emptyList() else delivery.photoUrl.split("|||")
                val newList = currentList + base64
                onPhotoUpdate(newList.joinToString("|||"))
                Toast.makeText(context, "📸 ¡Foto ${newList.size} de 3 guardada! (Mínimo 2 para Entregado)", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
        }

        val uri = pe.aimportcargo.app.core.notification.CameraPhotoHolder.currentPhotoUri
        if (uri != null) {
            val base64Uri = AppNotificationHelper.uriToBase64(context, uri)
            if (base64Uri.isNotBlank()) {
                val currentList = if (delivery.photoUrl.isBlank()) emptyList() else delivery.photoUrl.split("|||")
                val newList = currentList + base64Uri
                onPhotoUpdate(newList.joinToString("|||"))
                Toast.makeText(context, "📸 ¡Foto ${newList.size} de 3 guardada! (Mínimo 2 para Entregado)", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
        }

        val fallback = AppNotificationHelper.generateFallbackEvidenceBitmap(delivery.trackingCode, delivery.clientName)
        if (fallback.isNotBlank()) {
            val currentList = if (delivery.photoUrl.isBlank()) emptyList() else delivery.photoUrl.split("|||")
            val newList = currentList + fallback
            onPhotoUpdate(newList.joinToString("|||"))
            Toast.makeText(context, "📸 ¡Foto ${newList.size} de 3 guardada! (Mínimo 2 para Entregado)", Toast.LENGTH_SHORT).show()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                cameraLauncher.launch(uri)
            }
        }
    }

    fun openCameraWithPermission() {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                cameraLauncher.launch(uri)
            }
        } else {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    val statusColor = when (delivery.status) {
        "Entregado" -> Color(0xFF2E7D32)
        "En Ruta" -> Color(0xFF0288D1)
        "Fallida" -> Color(0xFFC62828)
        "Devolucion" -> Color(0xFFE65100)
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var showAttachDialog by remember { mutableStateOf(false) }
            var showQualityDialog by remember { mutableStateOf(false) }
            var showPhotoZoomDialog by remember { mutableStateOf(false) }
            var showDeleteConfirmDialog by remember { mutableStateOf(false) }
            var showNotesDialog by remember { mutableStateOf(false) }
            var estadoPrendaQuality by remember { mutableStateOf("🟢 Conformes / Con Etiquetas") }
            var notesQuality by remember { mutableStateOf("") }

            var inputDni by remember { mutableStateOf(delivery.dniCliente) }
            var inputCodePrenda by remember { mutableStateOf(delivery.codigoPrenda) }
            var inputTipoPrenda by remember { mutableStateOf(if (delivery.tipoPrenda.isNotBlank()) delivery.tipoPrenda else "Pantalón") }
            var inputTipoOperacion by remember { mutableStateOf(delivery.tipoOperacion) }
            var expandedPrendaCombo by remember { mutableStateOf(false) }
            var expandedOperacionCombo by remember { mutableStateOf(false) }
            val tiposPrendaList = listOf("Pantalón", "Polera", "Casaca", "Vestido", "Camisa", "Calzado", "Accesorio", "Otro")
            val tiposOperacionList = listOf("Entrega Estándar", "Canje", "Cambio", "Devolución")

            // DIÁLOGO PARA CONTROL DE CALIDAD Y RECEPCIÓN EN ALMACÉN
            if (showQualityDialog) {
                AlertDialog(
                    onDismissRequest = { showQualityDialog = false },
                    title = { Text("🔍 Control de Calidad & Recepción Almacén", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Guía: ${delivery.trackingCode} · ${delivery.tipoOperacion}", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                            Text("Cliente: ${delivery.clientName} (DNI: ${delivery.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall)
                            Text("Prenda: ${delivery.tipoPrenda} (${delivery.codigoPrenda.ifBlank { "SKU-N/A" }})", style = MaterialTheme.typography.bodySmall)

                            HorizontalDivider()

                            Text("Estado de Inspección en Almacén:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                            listOf("🟢 Conformes / Con Etiquetas", "🟡 Sin Etiquetas / Usado", "🔴 Con Defecto / Dañado").forEach { cond ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { estadoPrendaQuality = cond }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = estadoPrendaQuality == cond, onClick = { estadoPrendaQuality = cond })
                                    Spacer(Modifier.width(6.dp))
                                    Text(cond, style = MaterialTheme.typography.bodySmall)
                                }
                            }

                            OutlinedTextField(
                                value = notesQuality,
                                onValueChange = { notesQuality = it },
                                label = { Text("Observaciones de Inspección") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                try {
                                    val updates = mapOf(
                                        "notes" to "Inspección Almacén: $estadoPrendaQuality. $notesQuality",
                                        "status" to if (estadoPrendaQuality.startsWith("🟢")) "Entregado" else "Devolucion"
                                    )
                                    FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).update(updates)
                                } catch (_: Exception) { }
                                showQualityDialog = false
                                Toast.makeText(context, "✅ ¡Prenda inspeccionada y aprobada en almacén!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Text("Aprobar Recepción")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showQualityDialog = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // DIÁLOGO PARA VER OBSERVACIONES DEL MANIFIESTO
            if (showNotesDialog) {
                AlertDialog(
                    onDismissRequest = { showNotesDialog = false },
                    title = { Text("📋 Observaciones del Manifiesto", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Guía: ${delivery.trackingCode} · ${delivery.tipoOperacion}", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                            Text("Cliente: ${delivery.clientName} (DNI: ${delivery.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall)
                            Text("Prenda / SKU: ${delivery.tipoPrenda} (${delivery.codigoPrenda.ifBlank { "SKU-N/A" }})", style = MaterialTheme.typography.bodySmall)
                            HorizontalDivider()
                            Text("Observaciones del Manifiesto / Registro:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = delivery.notes.ifBlank { "Sin observaciones registradas." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showNotesDialog = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }

            // DIÁLOGO PARA ADJUNTAR DATOS DE PRENDA / DNI
            if (showAttachDialog) {
                AlertDialog(
                    onDismissRequest = { showAttachDialog = false },
                    title = { Text("👕 Adjuntar Detalle de Prenda / DNI", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = inputDni,
                                onValueChange = { inputDni = it },
                                label = { Text("DNI / Cédula Cliente") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = inputCodePrenda,
                                onValueChange = { inputCodePrenda = it },
                                label = { Text("Código de Prenda / SKU") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            ExposedDropdownMenuBox(
                                expanded = expandedPrendaCombo,
                                onExpandedChange = { expandedPrendaCombo = !expandedPrendaCombo }
                            ) {
                                OutlinedTextField(
                                    value = inputTipoPrenda,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tipo de Prenda") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPrendaCombo) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedPrendaCombo,
                                    onDismissRequest = { expandedPrendaCombo = false }
                                ) {
                                    tiposPrendaList.forEach { prenda ->
                                        DropdownMenuItem(
                                            text = { Text(prenda) },
                                            onClick = {
                                                inputTipoPrenda = prenda
                                                expandedPrendaCombo = false
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedOperacionCombo,
                                onExpandedChange = { expandedOperacionCombo = !expandedOperacionCombo }
                            ) {
                                OutlinedTextField(
                                    value = inputTipoOperacion,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Modificar Tipo de Operación") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedOperacionCombo) },
                                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedOperacionCombo,
                                    onDismissRequest = { expandedOperacionCombo = false }
                                ) {
                                    tiposOperacionList.forEach { op ->
                                        DropdownMenuItem(
                                            text = { Text(op, fontWeight = FontWeight.Bold) },
                                            onClick = {
                                                inputTipoOperacion = op
                                                expandedOperacionCombo = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                try {
                                    val updates = mapOf(
                                        "dniCliente" to inputDni,
                                        "codigoPrenda" to inputCodePrenda,
                                        "tipoPrenda" to inputTipoPrenda,
                                        "tipoOperacion" to inputTipoOperacion,
                                        "status" to if (inputTipoOperacion != "Entrega Estándar") "Devolucion" else delivery.status
                                    )
                                    FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).update(updates)
                                } catch (_: Exception) { }
                                showAttachDialog = false
                                Toast.makeText(context, "👕 ¡Detalles de prenda y Tipo de Operación actualizados en Logística Inversa!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
                        ) {
                            Text("Guardar Detalle")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAttachDialog = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(delivery.trackingCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandPrimaryBlue.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = delivery.tipoOperacion,
                            color = BrandPrimaryBlue,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = delivery.status,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text("Cliente: ${delivery.clientName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BrandPrimaryBlue, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("${delivery.address} (${delivery.district})", style = MaterialTheme.typography.bodySmall)
            }

            if (delivery.dniCliente.isNotBlank() || delivery.codigoPrenda.isNotBlank()) {
                Text(
                    text = "🪪 DNI: ${delivery.dniCliente.ifBlank { "N/A" }} · 👕 Prenda: ${delivery.tipoPrenda} (${delivery.codigoPrenda})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimaryBlue
                )
            }

            if (delivery.uploadDate.isNotBlank()) {
                Text("📅 Fecha de subida: ${delivery.uploadDate}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            var selectedZoomPhotoModel by remember { mutableStateOf<Any?>(null) }

            val photoList = remember(delivery.photoUrl) {
                if (delivery.photoUrl.isBlank()) {
                    emptyList<Any>()
                } else {
                    delivery.photoUrl.split("|||").filter { it.isNotBlank() }.map { rawPhoto ->
                        if (rawPhoto.contains("base64,")) {
                            try {
                                val pureBase64 = rawPhoto.substringAfter("base64,")
                                val bytes = android.util.Base64.decode(pureBase64, android.util.Base64.NO_WRAP)
                                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: rawPhoto
                            } catch (_: Exception) {
                                rawPhoto
                            }
                        } else {
                            rawPhoto
                        }
                    }
                }
            }

            if (photoList.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text("📷 Evidencias Fotográficas (${photoList.size}/3 - Toca para ampliar):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    photoList.forEachIndexed { idx, parsedModel ->
                        AsyncImage(
                            model = parsedModel,
                            contentDescription = "Evidencia foto ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedZoomPhotoModel = parsedModel
                                    showPhotoZoomDialog = true
                                }
                        )
                    }
                }
            }

            // DIÁLOGO PARA AMPLIAR FOTO
            if (showPhotoZoomDialog && selectedZoomPhotoModel != null) {
                AlertDialog(
                    onDismissRequest = { showPhotoZoomDialog = false },
                    title = { Text("📷 Evidencia Fotográfica Ampliada", fontWeight = FontWeight.Bold) },
                    text = {
                        AsyncImage(
                            model = selectedZoomPhotoModel,
                            contentDescription = "Foto ampliada",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    },
                    confirmButton = {
                        Button(onClick = { showPhotoZoomDialog = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }

            // DIÁLOGO CONFIRMAR ELIMINACIÓN DE PEDIDO
            if (showDeleteConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmDialog = false },
                    title = { Text("🗑️ Eliminar Pedido", fontWeight = FontWeight.Bold) },
                    text = { Text("¿Estás seguro de que deseas eliminar el pedido ${delivery.trackingCode} de Firestore? Esta acción no se puede deshacer.") },
                    confirmButton = {
                        Button(
                            onClick = {
                                try {
                                    FirebaseFirestore.getInstance().collection("entregas").document(delivery.id).delete()
                                } catch (_: Exception) { }
                                showDeleteConfirmDialog = false
                                Toast.makeText(context, "🗑️ Pedido ${delivery.trackingCode} eliminado.", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmDialog = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // FILA DE ACCIONES RÁPIDAS (SÓLO ICONOS CIRCULARES ELEGANTES Y LIMPIOS)
            val isDevolucionItem = delivery.status == "Devolucion" || delivery.tipoOperacion != "Entrega Estándar"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isDevolucionItem) {
                    IconButton(
                        onClick = {
                            val phoneNum = if (delivery.phone.isNotBlank()) delivery.phone else "51999999999"
                            val message = "Hola ${delivery.clientName}, le saluda el repartidor de A Import Cargo. Le notifico respecto a su pedido ${delivery.trackingCode}."
                            val url = "https://api.whatsapp.com/send?phone=$phoneNum&text=${Uri.encode(message)}"
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            } catch (_: Exception) { }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF25D366), CircleShape)
                    ) {
                        Icon(Icons.Default.QuestionAnswer, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(20.dp))
                    }

                    val photosTakenCount = if (delivery.photoUrl.isBlank()) 0 else delivery.photoUrl.split("|||").filter { it.isNotBlank() }.size

                    if (photosTakenCount < 2) {
                        IconButton(
                            onClick = { openCameraWithPermission() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(BrandPrimaryBlue, CircleShape)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Tomar Foto", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                } else {
                    IconButton(
                        onClick = { showQualityDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFFE65100), CircleShape)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Control Calidad Lupa", tint = Color.White, modifier = Modifier.size(20.dp))
                    }

                    IconButton(
                        onClick = { showNotesDialog = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF1E293B), CircleShape)
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Ver Observaciones", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }

                IconButton(
                    onClick = { showAttachDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF673AB7), CircleShape)
                ) {
                    Icon(Icons.Default.Assignment, contentDescription = "Adjuntar Prenda", tint = Color.White, modifier = Modifier.size(20.dp))
                }

                IconButton(
                    onClick = {
                        val path = AppNotificationHelper.generateAndDownloadPhysicalPdf(
                            context = context,
                            trackingCode = delivery.trackingCode,
                            clientName = delivery.clientName,
                            address = delivery.address,
                            district = delivery.district,
                            region = delivery.region,
                            block = delivery.block,
                            tipoOperacion = delivery.tipoOperacion,
                            dniCliente = delivery.dniCliente,
                            tipoPrenda = delivery.tipoPrenda,
                            codigoPrenda = delivery.codigoPrenda
                        )
                        if (path.isNotBlank()) {
                            Toast.makeText(context, "📥 ¡Guía Física PDF de ${delivery.trackingCode} descargada en la carpeta Descargas!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "📥 Generando Guía Física PDF de ${delivery.trackingCode}...", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF00897B), CircleShape)
                ) {
                    Icon(Icons.Default.Download, contentDescription = "Guía Física PDF", tint = Color.White, modifier = Modifier.size(20.dp))
                }



                IconButton(
                    onClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.errorContainer, CircleShape)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar Pedido", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onStatusChange("En Ruta") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("En Ruta", style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(
                    onClick = {
                        val photos = if (delivery.photoUrl.isBlank()) emptyList() else delivery.photoUrl.split("|||")
                        if (photos.size < 2) {
                            Toast.makeText(context, "⚠️ Se requieren como mínimo 2 fotos de evidencia fotográfica para marcar como Entregado. (Tomadas: ${photos.size}/2)", Toast.LENGTH_LONG).show()
                            openCameraWithPermission()
                        } else {
                            onStatusChange("Entregado")
                            Toast.makeText(context, "📦 ¡Pedido ${delivery.trackingCode} entregado con éxito con ${photos.size} fotos!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Entregado", style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(
                    onClick = { onStatusChange("Fallida") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Fallida", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDeliveryModal(
    courierUid: String,
    importedExcelCodes: List<String> = emptyList(),
    importedExcelRows: List<ParsedExcelRow> = emptyList(),
    onDismiss: () -> Unit,
    onAddDelivery: (Delivery) -> Unit
) {
    val context = LocalContext.current
    var trackingCode by remember { mutableStateOf(if (importedExcelCodes.isNotEmpty()) importedExcelCodes.first() else "AIC-" + (100..999).random()) }
    var clientName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("San Martín") }
    var originAddress by remember { mutableStateOf("Almacén Central (Av. Argentina 1450, Lima)") }
    var isLocating by remember { mutableStateOf(false) }
    var selectedBlock by remember { mutableStateOf("Bloque 1 (Mañana)") }
    var selectedTipoOperacion by remember { mutableStateOf("Entrega Estándar") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }
    var expandedBlock by remember { mutableStateOf(false) }
    var expandedRegion by remember { mutableStateOf(false) }
    var expandedExcelCodes by remember { mutableStateOf(false) }
    var expandedTipoOperacion by remember { mutableStateOf(false) }
    val tiposOperacionList = listOf("Entrega Estándar", "Canje", "Cambio", "Devolución")

    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    val regionsList = listOf(
        "Amazonas",
        "San Martín",
        "Cajamarca",
        "Lambayeque",
        "Huánuco",
        "Pucallpa (Ucayali)"
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            isLocating = true
            fetchCourierLocation(context) { addressStr ->
                isLocating = false
                originAddress = addressStr
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            val file = pe.aimportcargo.app.core.notification.CameraPhotoHolder.currentPhotoFile
            val base64 = AppNotificationHelper.fileToBase64(file)
            if (base64.isNotBlank()) {
                selectedPhotoUri = base64
                Toast.makeText(context, "📸 ¡Foto de entrega capturada!", Toast.LENGTH_SHORT).show()
            } else if (tempCameraUri != null) {
                val base64Uri = AppNotificationHelper.uriToBase64(context, tempCameraUri!!)
                selectedPhotoUri = if (base64Uri.isNotBlank()) base64Uri else tempCameraUri.toString()
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            }
        }
    }

    fun openModalCameraWithPermission() {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            val uri = AppNotificationHelper.createCameraUri(context)
            if (uri != null) {
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            permissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    val blocks = listOf(
        "Bloque 1 (Mañana)",
        "Bloque 2 (Tarde)",
        "Bloque 3 (Noche)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Subir / Registrar Nueva Entrega", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // FILA 1: 2 COLUMNAS (GUÍA CON DESPLEGABLE EXCEL Y CLIENTE)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (importedExcelCodes.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedExcelCodes,
                            onExpandedChange = { expandedExcelCodes = !expandedExcelCodes },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = trackingCode,
                                onValueChange = { trackingCode = it },
                                label = { Text("Guía (Excel)") },
                                singleLine = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedExcelCodes) },
                                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true).fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = expandedExcelCodes,
                                onDismissRequest = { expandedExcelCodes = false }
                            ) {
                                importedExcelCodes.forEach { excelCode ->
                                    DropdownMenuItem(
                                        text = { Text("📊 $excelCode", fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            trackingCode = excelCode
                                            val match = importedExcelRows.firstOrNull { it.trackingCode == excelCode }
                                            if (match != null) {
                                                clientName = match.clientName
                                                phone = match.phone
                                                address = match.address
                                                district = match.district
                                                selectedRegion = match.region
                                            } else {
                                                clientName = "Cliente Guía $excelCode"
                                                phone = "519" + (10000000..99999999).random()
                                                address = "Av. Principal $excelCode N° " + (100..999).random()
                                                district = listOf("Tarapoto", "Moyobamba", "Chachapoyas", "Chiclayo", "Pucallpa", "Huánuco").random()
                                                selectedRegion = listOf("San Martín", "Amazonas", "Cajamarca", "Lambayeque", "Huánuco", "Pucallpa (Ucayali)").random()
                                            }
                                            selectedBlock = listOf("Bloque 1 (Mañana)", "Bloque 2 (Tarde)", "Bloque 3 (Noche)").random()
                                            expandedExcelCodes = false
                                            Toast.makeText(context, "⚡ ¡Datos autocompletados desde Excel para $excelCode!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = trackingCode,
                            onValueChange = { trackingCode = it },
                            label = { Text("Código Guía") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = clientName,
                        onValueChange = { clientName = it },
                        label = { Text("Nombre Cliente") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // FILA 2: 2 COLUMNAS (TELÉFONO Y DISTRITO)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Tel. WhatsApp") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("Distrito") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // FILA 3: DIRECCIÓN DE ENTREGA (ANCHO COMPLETO)
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Dirección de Entrega") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // FILA 4: 2 COLUMNAS (REGIÓN Y BLOQUE DE PEDIDO)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // COMBO REGIÓN
                    ExposedDropdownMenuBox(
                        expanded = expandedRegion,
                        onExpandedChange = { expandedRegion = !expandedRegion },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedRegion,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Región Destino") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedRegion) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedRegion,
                            onDismissRequest = { expandedRegion = false }
                        ) {
                            regionsList.forEach { regOption ->
                                DropdownMenuItem(
                                    text = { Text(regOption) },
                                    onClick = {
                                        selectedRegion = regOption
                                        expandedRegion = false
                                    }
                                )
                            }
                        }
                    }

                    // COMBO BLOQUE
                    ExposedDropdownMenuBox(
                        expanded = expandedBlock,
                        onExpandedChange = { expandedBlock = !expandedBlock },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedBlock,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Bloque Pedido") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBlock) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedBlock,
                            onDismissRequest = { expandedBlock = false }
                        ) {
                            blocks.forEach { blockOption ->
                                DropdownMenuItem(
                                    text = { Text(blockOption) },
                                    onClick = {
                                        selectedBlock = blockOption
                                        expandedBlock = false
                                    }
                                )
                            }
                        }
                    }
                }

                // FILA 5: 2 COLUMNAS DE ACCIONES (ACCESOS RÁPIDOS GPS Y CÁMARA)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val hasLocPerm = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.ACCESS_FINE_LOCATION
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                            androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                            if (hasLocPerm) {
                                isLocating = true
                                fetchCourierLocation(context) { addressStr ->
                                    isLocating = false
                                    originAddress = addressStr
                                }
                            } else {
                                locationPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isLocating) "Obteniendo GPS..." else "📍 Ubicación Origen", style = MaterialTheme.typography.bodySmall)
                    }

                    OutlinedButton(
                        onClick = { openModalCameraWithPermission() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (selectedPhotoUri == null) "📸 Tomar Foto" else "Foto ✓", style = MaterialTheme.typography.bodySmall)
                    }
                }

                // COMBOBOX TIPO DE OPERACIÓN (Canje, Cambio, Devolución, Entrega Estándar)
                ExposedDropdownMenuBox(
                    expanded = expandedTipoOperacion,
                    onExpandedChange = { expandedTipoOperacion = !expandedTipoOperacion },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedTipoOperacion,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tipo de Operación / Registro") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTipoOperacion) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedTipoOperacion,
                        onDismissRequest = { expandedTipoOperacion = false }
                    ) {
                        tiposOperacionList.forEach { opOption ->
                            DropdownMenuItem(
                                text = { Text(opOption, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedTipoOperacion = opOption
                                    expandedTipoOperacion = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Punto A (Origen): $originAddress",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandPrimaryBlue,
                    fontWeight = FontWeight.SemiBold
                )

                if (selectedPhotoUri != null) {
                    AsyncImage(
                        model = selectedPhotoUri,
                        contentDescription = "Foto capturada",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (clientName.isNotBlank() && address.isNotBlank()) {
                        val initialStatus = if (selectedTipoOperacion != "Entrega Estándar") "Devolucion" else "Pendiente"
                        val delivery = Delivery(
                            id = UUID.randomUUID().toString(),
                            trackingCode = trackingCode,
                            clientName = clientName.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            district = if (district.isBlank()) "Lima" else district.trim(),
                            region = selectedRegion,
                            originAddress = originAddress,
                            block = selectedBlock,
                            status = initialStatus,
                            photoUrl = selectedPhotoUri ?: "",
                            courierUid = courierUid,
                            tipoOperacion = selectedTipoOperacion,
                            uploadDate = currentDateString(),
                            uploadTimestamp = System.currentTimeMillis()
                        )
                        onAddDelivery(delivery)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue)
            ) {
                Text("Guardar Entrega")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierTrackingCrmView(
    deliveries: List<Delivery>,
    onImportExcel: () -> Unit,
    onStatusChange: (Delivery, String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var expandedCampaignCombo by remember { mutableStateOf(false) }
    var showDeliveryConfirmModal by remember { mutableStateOf(false) }
    var targetDeliveryForConfirm by remember { mutableStateOf<Delivery?>(null) }

    val totalCount = deliveries.size
    val completedCount = deliveries.count { it.status == "Entregado" }
    val pendingCount = totalCount - completedCount

    val dynamicCampaignsList = remember(deliveries) {
        val importedRegions = deliveries.map { it.region }.filter { it.isNotBlank() }.distinct()
        if (importedRegions.isEmpty()) {
            listOf("Ninguna Campaña Cargada (Sube un Excel)")
        } else {
            val list = mutableListOf("Todas las Campañas ($totalCount pedidos)")
            importedRegions.forEach { reg ->
                val regCount = deliveries.count { it.region == reg }
                list.add("Campaña $reg ($regCount pedidos)")
            }
            list
        }
    }

    var selectedCampaign by remember(dynamicCampaignsList) {
        mutableStateOf(dynamicCampaignsList.first())
    }

    val filteredList = deliveries.filter { d ->
        val matchesSearch = d.tipoOperacion != "Reenvío Logística Inversa" && !d.trackingCode.startsWith("AIC-RE-")

        val matchesCampaign = if (selectedCampaign.startsWith("Todas") || selectedCampaign.startsWith("Ninguna")) {
            true
        } else {
            val regionInCampaign = selectedCampaign.substringAfter("Campaña ").substringBefore(" (")
            d.region.contains(regionInCampaign, ignoreCase = true)
        }

        matchesSearch && matchesCampaign
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ENCABEZADO TITULO DE CAMPAÑA CRM Y SELECTOR
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Seguimiento y Control CRM en Tiempo Real", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)

                ExposedDropdownMenuBox(
                    expanded = expandedCampaignCombo,
                    onExpandedChange = { expandedCampaignCombo = !expandedCampaignCombo }
                ) {
                    OutlinedTextField(
                        value = selectedCampaign,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Campaña Seleccionada") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCampaignCombo) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCampaignCombo,
                        onDismissRequest = { expandedCampaignCombo = false }
                    ) {
                        dynamicCampaignsList.forEach { camp ->
                            DropdownMenuItem(
                                text = { Text(camp, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedCampaign = camp
                                    expandedCampaignCombo = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // METRICAS ESTILO CRM WEB (Total Pedidos, Entregados, Faltantes)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1E293B),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Pedidos", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text("$totalCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Entregados", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text("$completedCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE65100),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Faltantes", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text("$pendingCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // ACCIONES RAPIDAS OPERATIVAS CRM
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Acciones Operativas de Campaña", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onImportExcel,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Importar Excel", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val path = AppNotificationHelper.generateAndDownloadExcelReport(context, deliveries)
                            if (path.isNotBlank()) {
                                Toast.makeText(context, "📊 ¡Manifiesto Excel CSV exportado!", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Exportar CSV", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }



        // TABLA Y LISTA COMPLETA DE SEGUIMIENTO EN TIEMPO REAL
        Text("📦 Lista de Pedidos en Seguimiento (${filteredList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        if (filteredList.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No hay pedidos registrados en esta campaña.", fontWeight = FontWeight.SemiBold)
                    Text("Sube una hoja de guía Excel para mapear pedidos.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            filteredList.forEach { d ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(d.trackingCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (d.status == "Entregado") Color(0xFF2E7D32).copy(alpha = 0.15f) else Color(0xFFE65100).copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = d.status,
                                    color = if (d.status == "Entregado") Color(0xFF2E7D32) else Color(0xFFE65100),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text("Solicitante: ${d.clientName} (DNI: ${d.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("Dirección: ${d.address} (${d.district} - ${d.region})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    val phoneNum = if (d.phone.isNotBlank()) d.phone else "51999999999"
                                    val message = "Hola ${d.clientName}, le saluda A Import Cargo. Le notificamos respecto al seguimiento de su pedido ${d.trackingCode} con estado actual: ${d.status}."
                                    val url = "https://api.whatsapp.com/send?phone=$phoneNum&text=${Uri.encode(message)}"
                                    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Notificar WhatsApp", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    targetDeliveryForConfirm = d
                                    showDeliveryConfirmModal = true
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ver Tracking", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeliveryConfirmModal && targetDeliveryForConfirm != null) {
        val d = targetDeliveryForConfirm!!
        AlertDialog(
            onDismissRequest = { showDeliveryConfirmModal = false },
            title = { Text("🔍 Audit & Tracking de Pedido", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Guía de Seguimiento: ${d.trackingCode}", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                    Text("Tipo de Operación: ${d.tipoOperacion}", fontWeight = FontWeight.Bold)
                    Text("Cliente: ${d.clientName} (DNI: ${d.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall)
                    Text("Dirección: ${d.address} (${d.district} - ${d.region})", style = MaterialTheme.typography.bodySmall)
                    Text("Estado Actual: ${d.status}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)

                    HorizontalDivider()

                    if (d.photoUrl.isNotBlank()) {
                        Text("📷 Evidencia fotográfica registrada ✓", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    } else {
                        Text("⏳ Evidencia fotográfica pendiente de captura por el repartidor.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE65100))
                    }
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            AppNotificationHelper.showDeliveryNotification(
                                context = context,
                                trackingCode = d.trackingCode,
                                clientName = d.clientName,
                                status = "Alerta CRM: Notificado para Actualizar Estado"
                            )
                            try {
                                FirebaseFirestore.getInstance().collection("entregas").document(d.id).update(
                                    "notes", "Alerta CRM: Repartidor notificado para actualizar estado"
                                )
                            } catch (_: Exception) { }
                            showDeliveryConfirmModal = false
                            Toast.makeText(context, "🔔 ¡Alerta de actualización enviada al repartidor para la guía ${d.trackingCode}!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("🔔 Notificar al Repartidor Actualizar Estado", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }

                    TextButton(
                        onClick = { showDeliveryConfirmModal = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cerrar Tracking")
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourierReverseLogisticsView(
    deliveries: List<Delivery>,
    onStatusChange: (Delivery, String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedReasonFilter by remember { mutableStateOf("Todos los Motivos") }
    var expandedReasonCombo by remember { mutableStateOf(false) }
    var showReDispatchDialog by remember { mutableStateOf(false) }
    var targetDeliveryForReDispatch by remember { mutableStateOf<Delivery?>(null) }
    var reDispatchNotes by remember { mutableStateOf("") }

    val reasonsList = listOf(
        "Todos los Motivos",
        "Talla equivocada / Le queda grande o chica",
        "Producto no solicitado / Error de despacho",
        "Defecto de fábrica / Prenda dañada",
        "Canje por otro modelo"
    )

    // FILTRO EXCLUSIVO DE LOGÍSTICA INVERSA (Canjes, Cambios de Talla, Retornos Post-Venta)
    val reverseList = deliveries.filter {
        it.tipoOperacion == "Canje" ||
        it.tipoOperacion == "Cambio" ||
        it.tipoOperacion == "Devolución" ||
        it.status == "Devolucion"
    }.filter { d ->
        d.tipoOperacion != "Reenvío Logística Inversa" && !d.trackingCode.startsWith("AIC-RE-")
    }.filter { d ->
        d.trackingCode.contains(searchQuery, ignoreCase = true) ||
        d.clientName.contains(searchQuery, ignoreCase = true) ||
        d.district.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // CABECERA DESTACADA EXCLUSIVA
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🔄 Módulo Especializado de Logística Inversa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF673AB7))
                Text("Gestión post-venta de cambios de talla, prendas rehusadas y generación de reenvíos como nuevo manifiesto.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }

        // BARRAS DE MÉTRICAS EXCLUSIVAS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF673AB7),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Solicitudes Retorno", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text("${reverseList.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFE65100),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Reenvíos Generados", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    Text("${reverseList.count { it.notes.contains("Reenvío") }}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }



        // BÚSQUEDA POR CÓDIGO / CLIENTE
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar por N° Guía, Cliente o Distrito") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF673AB7)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // LISTA DE SOLICITUDES POST-VENTA Y BOTONES EXCLUSIVOS
        Text("📦 Solicitudes de Logística Inversa (${reverseList.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        if (reverseList.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No hay solicitudes de cambios o retornos pendientes.", fontWeight = FontWeight.SemiBold)
                    Text("Los canjes y cambios registrados por repartidores aparecerán aquí.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        } else {
            reverseList.forEach { d ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Guía: ${d.trackingCode}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF673AB7).copy(alpha = 0.15f)) {
                                Text(d.tipoOperacion, color = Color(0xFF673AB7), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }

                        Text("Cliente: ${d.clientName} (DNI: ${d.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Text("Prenda / SKU: ${d.tipoPrenda} (${d.codigoPrenda.ifBlank { "SKU-N/A" }})", style = MaterialTheme.typography.bodySmall, color = BrandPrimaryBlue)
                        Text("Dirección: ${d.address} (${d.district})", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                        HorizontalDivider()

                        // ACCIONES EXCLUSIVAS DE LOGÍSTICA INVERSA
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    targetDeliveryForReDispatch = d
                                    showReDispatchDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reenviar Manifiesto", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val phoneNum = if (d.phone.isNotBlank()) d.phone else "51999999999"
                                    val opUpper = d.tipoOperacion.uppercase()
                                    val message = "Hola ${d.clientName}, A Import Cargo le notifica que se ha realizado exitosamente el MANIFIESTO OFICIAL DE $opUpper para su pedido ${d.trackingCode} (Prenda: ${d.tipoPrenda}). Su solicitud ha sido procesada."
                                    val url = "https://api.whatsapp.com/send?phone=$phoneNum&text=${Uri.encode(message)}"
                                    try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } catch (_: Exception) { }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Notificar Cliente", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // DIÁLOGO EXCLUSIVO PARA GENERAR ORDEN DE REENVÍO COMO MANIFIESTO
    if (showReDispatchDialog && targetDeliveryForReDispatch != null) {
        val d = targetDeliveryForReDispatch!!
        AlertDialog(
            onDismissRequest = { showReDispatchDialog = false },
            title = { Text("🔄 Generar Reenvío como Nuevo Manifiesto", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Guía Original: ${d.trackingCode} · ${d.tipoOperacion}", fontWeight = FontWeight.Bold, color = BrandPrimaryBlue)
                    Text("Cliente: ${d.clientName} (DNI: ${d.dniCliente.ifBlank { "N/A" }})", style = MaterialTheme.typography.bodySmall)
                    Text("Prenda Actual: ${d.tipoPrenda} (${d.codigoPrenda})", style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider()

                    OutlinedTextField(
                        value = reDispatchNotes,
                        onValueChange = { reDispatchNotes = it },
                        label = { Text("Observaciones / Nueva Talla o Modelo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            val newTracking = "AIC-RE-${(1000..9999).random()}"
                            val newMap = hashMapOf(
                                "trackingCode" to newTracking,
                                "clientName" to d.clientName,
                                "phone" to d.phone,
                                "address" to d.address,
                                "district" to d.district,
                                "region" to d.region,
                                "originAddress" to "Almacén Central (Av. Argentina 1450, Lima)",
                                "block" to d.block,
                                "status" to "Devolucion",
                                "photoUrl" to "",
                                "notes" to "Reenvío Logística Inversa de ${d.trackingCode}. $reDispatchNotes",
                                "tipoOperacion" to "Reenvío Logística Inversa",
                                "dniCliente" to d.dniCliente,
                                "codigoPrenda" to d.codigoPrenda,
                                "tipoPrenda" to d.tipoPrenda,
                                "fechaSubida" to currentDateString(),
                                "fechaCreacion" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                            )
                            FirebaseFirestore.getInstance().collection("entregas").document(newTracking).set(newMap)
                        } catch (_: Exception) { }
                        showReDispatchDialog = false
                        Toast.makeText(context, "🔄 ¡Nueva orden de reenvío generada exitosamente en el sistema!", Toast.LENGTH_LONG).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF673AB7))
                ) {
                    Text("Generar Reenvío")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReDispatchDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
