package pe.aimportcargo.app.core.excel

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream

data class ParsedExcelRow(
    val trackingCode: String,
    val clientName: String,
    val phone: String,
    val address: String,
    val district: String,
    val region: String = "San Martín",
    val dni: String = "",
    val proveedor: String = ""
)

object ExcelManifestParser {

    fun resolveDisplayName(context: Context, uri: Uri): String {
        var name = ""
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    name = cursor.getString(idx) ?: ""
                }
            }
        } catch (_: Exception) { }
        if (name.isBlank()) {
            name = uri.lastPathSegment?.substringAfterLast("/") ?: "Manifiesto Excel"
        }
        return name.substringBeforeLast(".").ifBlank { "Manifiesto Excel" }
    }

    fun parseXlsxZipBytes(bytes: ByteArray): List<ParsedExcelRow> {
        val list = mutableListOf<ParsedExcelRow>()
        val sharedStrings = mutableListOf<String>()

        try {
            var zipStream = ZipInputStream(ByteArrayInputStream(bytes))
            var entry: ZipEntry?
            while (zipStream.nextEntry.also { entry = it } != null) {
                val entryName = entry?.name ?: ""
                if (entryName.endsWith("sharedstrings.xml", ignoreCase = true)) {
                    val xmlStr = String(zipStream.readBytes(), StandardCharsets.UTF_8)
                    val siMatcher = Pattern.compile("<si>(.*?)</si>", Pattern.DOTALL).matcher(xmlStr)
                    while (siMatcher.find()) {
                        val siContent = siMatcher.group(1) ?: ""
                        val tMatcher = Pattern.compile("<t[^>]*?>(.*?)</t>", Pattern.DOTALL).matcher(siContent)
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

            zipStream = ZipInputStream(ByteArrayInputStream(bytes))
            while (zipStream.nextEntry.also { entry = it } != null) {
                val entryName = entry?.name ?: ""
                if (entryName.lowercase().contains("worksheets/") && entryName.endsWith(".xml", ignoreCase = true)) {
                    val sheetXml = String(zipStream.readBytes(), StandardCharsets.UTF_8)
                    val rowMatcher = Pattern.compile("<row[^>]*?>(.*?)</row>", Pattern.DOTALL).matcher(sheetXml)
                    val cPattern = Pattern.compile("<c([^>]*?)>(.*?)</c>", Pattern.DOTALL)
                    val rPattern = Pattern.compile("r=\"([A-Za-z]+)[0-9]+\"")
                    val vPattern = Pattern.compile("<v>(.*?)</v>", Pattern.DOTALL)
                    val isPattern = Pattern.compile("<is>.*?<t[^>]*?>(.*?)</t>.*?</is>", Pattern.DOTALL)

                    var headerDetected = false
                    var guiaColIdx = 1
                    var nombreColIdx = 3
                    var dniColIdx = -1
                    var tel2ColIdx = 5
                    var celColIdx = 6
                    var deptColIdx = 8
                    var ciudadColIdx = 9
                    var dirColIdx = 10
                    var provColIdx = -1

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
                            val isInlineStr = attrs.contains("t=\"inlineStr\"") || attrs.contains("t='inlineStr'")
                            val vMatcher = vPattern.matcher(body)
                            val rawValue = if (vMatcher.find()) {
                                vMatcher.group(1) ?: ""
                            } else if (isInlineStr) {
                                val isM = isPattern.matcher(body)
                                if (isM.find()) isM.group(1) ?: "" else ""
                            } else {
                                ""
                            }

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

                        if (!headerDetected) {
                            var isHeaderRow = false
                            for ((idx, valStr) in rowCellMap) {
                                val upper = valStr.uppercase()
                                when {
                                    upper.contains("GUIA") || upper.contains("GUÍA") -> { guiaColIdx = idx; isHeaderRow = true }
                                    upper.contains("NOMBRE") || upper.contains("CLIENTE") || upper.contains("DESTINATARIO") -> { nombreColIdx = idx; isHeaderRow = true }
                                    upper.contains("DNI") || upper.contains("CEDULA") || upper.contains("CÉDULA") || upper.contains("DOCUMENTO") -> { dniColIdx = idx; isHeaderRow = true }
                                    upper.contains("CELULAR") || upper.contains("MOVIL") -> { celColIdx = idx; isHeaderRow = true }
                                    upper.contains("TELEFONO 2") || upper.contains("TELÉFONO 2") || upper.contains("TELEFONO") -> { tel2ColIdx = idx; isHeaderRow = true }
                                    upper.contains("DEPARTAMENTO") || upper.contains("ZONA") || upper.contains("REGION") -> { deptColIdx = idx; isHeaderRow = true }
                                    upper.contains("CIUDAD") || upper.contains("DISTRITO") -> { ciudadColIdx = idx; isHeaderRow = true }
                                    upper.contains("DIRECCION") || upper.contains("DIRECCIÓN") -> { dirColIdx = idx; isHeaderRow = true }
                                    upper.contains("PROVEEDOR") || upper.contains("EMPRESA") -> { provColIdx = idx; isHeaderRow = true }
                                }
                            }

                            if (isHeaderRow) {
                                headerDetected = true
                                continue
                            }
                        }

                        val code = rowCellMap[guiaColIdx]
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

                        val dni = if (dniColIdx >= 0) {
                            rowCellMap[dniColIdx]?.takeIf { it.isNotBlank() && !it.uppercase().contains("DNI") }.orEmpty()
                        } else {
                            rowCellMap[2]?.takeIf { it.matches(Regex("\\d{7,12}")) }.orEmpty()
                        }

                        val proveedor = if (provColIdx >= 0) rowCellMap[provColIdx].orEmpty() else ""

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

                        if (phone.length == 9 && !phone.startsWith("51")) phone = "51$phone"
                        if (name.isBlank()) name = "Cliente $code"
                        if (address.isBlank()) address = "Sin dirección ($code)"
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
                                region = region,
                                dni = dni,
                                proveedor = proveedor
                            )
                        )
                    }
                }
            }
            zipStream.close()
        } catch (_: Exception) { }

        return list
    }

    fun parseExcelOrCsvFullRows(context: Context, uri: Uri): List<ParsedExcelRow> {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val bytes = inputStream.readBytes()
                inputStream.close()

                if (bytes.size > 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()) {
                    val xlsxRows = parseXlsxZipBytes(bytes)
                    if (xlsxRows.isNotEmpty()) {
                        return xlsxRows
                    }
                }

                val textContent = String(bytes, StandardCharsets.UTF_8)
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

                    val name = parts.getOrNull(3)?.takeIf { it.isNotBlank() } ?: "Cliente $code"
                    var phone = parts.getOrNull(6)?.takeIf { it.isNotBlank() && it != "0" }
                        ?: parts.getOrNull(5)?.takeIf { it.isNotBlank() && it != "0" }
                        ?: ""
                    var region = parts.getOrNull(8)?.takeIf { it.isNotBlank() } ?: "San Martín"
                    val district = parts.getOrNull(9)?.takeIf { it.isNotBlank() } ?: "CALLERIA"
                    val address = parts.getOrNull(10)?.takeIf { it.isNotBlank() } ?: "Sin dirección ($code)"
                    val dni = parts.getOrNull(2)?.takeIf { it.matches(Regex("\\d{7,12}")) }.orEmpty()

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
                            region = region,
                            dni = dni
                        )
                    )
                }

                if (csvList.isNotEmpty()) {
                    return csvList
                }
            }
        } catch (_: Exception) { }

        return emptyList()
    }
}
