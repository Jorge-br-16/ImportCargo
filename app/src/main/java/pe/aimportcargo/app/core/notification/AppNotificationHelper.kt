package pe.aimportcargo.app.core.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import pe.aimportcargo.app.R
import java.io.File
import java.io.FileOutputStream

object CameraPhotoHolder {
    var currentPhotoFile: File? = null
    var currentPhotoUri: Uri? = null
}

object AppNotificationHelper {
    private const val CHANNEL_ID = "entregas_supervisor_channel_v2"
    private const val CHANNEL_NAME = "A Import Cargo · Notificaciones Operativas"

    fun showDeliveryNotification(context: Context, trackingCode: String, clientName: String, status: String) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    return
                }
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notificaciones fluidas en tiempo real de entregas y cambios de estado"
                    enableLights(true)
                    enableVibration(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                notificationManager.createNotificationChannel(channel)
            }

            val title = if (status == "Entregado") "📦 Entrega Entregada · $trackingCode" else "🚚 Actualización de Pedido · $trackingCode"
            val textContent = "El pedido $trackingCode para $clientName ha sido marcado como: $status"
            val expandedText = "Notificación de Operaciones · A Import Cargo\n\nGuía: $trackingCode\nDestinatario: $clientName\nEstado Actual: $status"

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_app_logo)
                .setContentTitle(title)
                .setContentText(textContent)
                .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)

            notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
        } catch (_: Exception) { }
    }

    fun compressAndScaleBitmap(bitmap: Bitmap, maxDimension: Int = 800): Bitmap {
        return try {
            val width = bitmap.width
            val height = bitmap.height
            if (width <= maxDimension && height <= maxDimension) return bitmap

            val aspectRatio = width.toFloat() / height.toFloat()
            val newWidth: Int
            val newHeight: Int
            if (width > height) {
                newWidth = maxDimension
                newHeight = (maxDimension / aspectRatio).toInt()
            } else {
                newHeight = maxDimension
                newWidth = (maxDimension * aspectRatio).toInt()
            }
            Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
        } catch (_: Exception) {
            bitmap
        }
    }

    fun generateAndDownloadReturnManifestPdf(
        context: Context,
        trackingCode: String,
        clientName: String,
        address: String,
        district: String,
        region: String,
        tipoPrenda: String,
        codigoPrenda: String,
        dniCliente: String
    ): String {
        return try {
            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#E65100")
                textSize = 18f
                isFakeBoldText = true
            }

            val headerPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 12f
                isFakeBoldText = true
            }

            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 11f
            }

            var yPos = 50f

            canvas.drawText("A IMPORT CARGO · MANIFIESTO OFICIAL DE DEVOLUCIÓN DE PRENDA", 40f, yPos, titlePaint)
            yPos += 22f
            canvas.drawText("Recepción en Almacén & Control de Calidad · Imprenta Oficial", 40f, yPos, headerPaint)
            yPos += 18f
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.LTGRAY
                strokeWidth = 2f
            }
            canvas.drawLine(40f, yPos, 555f, yPos, paint)
            yPos += 28f

            val manifestCode = "MAN-DEV-${(1000..9999).random()}"
            canvas.drawText("CÓDIGO MANIFIESTO DE DEVOLUCIÓN: $manifestCode", 40f, yPos, headerPaint)
            yPos += 20f
            canvas.drawText("Guía de Origen: $trackingCode", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Cliente / Solicitante: $clientName (DNI: ${if (dniCliente.isNotBlank()) dniCliente else "N/A"})", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Prenda / SKU Devuelto: $tipoPrenda ($codigoPrenda)", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Ubicación Origen Retorno: $district - $region", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Destino de Almacén: Almacén Central Lima (Av. Argentina 1450, Lima)", 40f, yPos, textPaint)

            yPos += 20f
            canvas.drawLine(40f, yPos, 555f, yPos, paint)
            yPos += 45f

            canvas.drawText("SECCIÓN DE AUDITORÍA Y REGISTRO EN ALMACÉN LIMA", 40f, yPos, headerPaint)
            yPos += 55f
            canvas.drawLine(60f, yPos, 250f, yPos, paint)
            canvas.drawLine(320f, yPos, 510f, yPos, paint)
            yPos += 15f
            canvas.drawText("Firma del Auditor Almacén", 75f, yPos, textPaint)
            canvas.drawText("Firma Gestor de Devoluciones", 330f, yPos, textPaint)

            pdfDocument.finishPage(page)

            val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val pdfFile = File(downloadsDir, "Manifiesto_Devolucion_${trackingCode}.pdf")
            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            showDeliveryNotification(
                context = context,
                trackingCode = manifestCode,
                clientName = clientName,
                status = "Manifiesto de Devolución PDF Generado"
            )

            pdfFile.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    private fun escapeCsvCell(raw: String): String {
        val cleaned = raw.replace("\r", " ").replace("\n", " ").trim()
        return if (cleaned.contains(",") || cleaned.contains("\"") || cleaned.contains(";")) {
            "\"" + cleaned.replace("\"", "\"\"") + "\""
        } else {
            cleaned
        }
    }

    fun generateAndDownloadExcelReport(context: Context, deliveries: List<pe.aimportcargo.app.feature.courier.Delivery>): String {
        return try {
            val sb = StringBuilder()
            // BOM UTF-8 + 3 columnas solicitadas: numero de guia, nombre completo y numero de telefono
            sb.append("\uFEFF")
            sb.append("NUMERO_GUIA,NOMBRE_COMPLETO,NUMERO_TELEFONO\n")

            deliveries.forEach { d ->
                val guia = escapeCsvCell(d.trackingCode)
                val nombre = escapeCsvCell(d.clientName)
                val telefono = escapeCsvCell(d.phone)
                sb.append("$guia,$nombre,$telefono\n")
            }

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val csvFile = File(downloadsDir, "Pedidos_Devolucion_${System.currentTimeMillis()}.csv")
            FileOutputStream(csvFile).use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }

            showDeliveryNotification(
                context = context,
                trackingCode = "EXPORT_CSV",
                clientName = "Exportación CSV (${deliveries.size} pedidos)",
                status = "CSV generado con N° Guía, Nombre Completo y Teléfono"
            )

            csvFile.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    fun generateAndDownloadCampaignChangesCsv(
        context: Context,
        campaignName: String,
        provider: String,
        deliveries: List<pe.aimportcargo.app.feature.courier.Delivery>
    ): String {
        return try {
            val sb = StringBuilder()
            sb.append("\uFEFF")
            sb.append("NUMERO_GUIA,CAMPANA,PROVEEDOR,ESTADO_ACTUAL,ASIGNADO,CLIENTE,DNI,TELEFONO,DIRECCION,DISTRITO,REGION,BLOQUE,TIPO_OPERACION,MOTIVO_NOTAS,FECHA_SUBIDA\n")

            deliveries.forEach { d ->
                val assignedLabel = d.asignadoNombre.ifBlank {
                    if (d.courierUid.isNotBlank()) "Asignado" else "Sin asignar"
                }
                val row = listOf(
                    escapeCsvCell(d.trackingCode),
                    escapeCsvCell(campaignName),
                    escapeCsvCell(d.proveedor.ifBlank { provider }),
                    escapeCsvCell(d.status),
                    escapeCsvCell(assignedLabel),
                    escapeCsvCell(d.clientName),
                    escapeCsvCell(d.dniCliente),
                    escapeCsvCell(d.phone),
                    escapeCsvCell(d.address),
                    escapeCsvCell(d.district),
                    escapeCsvCell(d.region),
                    escapeCsvCell(d.block),
                    escapeCsvCell(d.tipoOperacion),
                    escapeCsvCell(d.notes),
                    escapeCsvCell(d.uploadDate)
                ).joinToString(",")
                sb.append(row).append("\n")
            }

            val safeName = campaignName
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                .replace(Regex("_+"), "_")
                .trim('_')
                .ifBlank { "Campana" }
                .take(36)

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val csvFile = File(downloadsDir, "Cambios_${safeName}_${System.currentTimeMillis()}.csv")
            FileOutputStream(csvFile).use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }

            val csvUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )
            val openCsvIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(csvUri, "text/csv")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 10000).toInt(),
                openCsvIntent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
            )

            try {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                ) {
                    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_app_logo)
                        .setContentTitle("📊 Cambios Exportados · $campaignName")
                        .setContentText("${deliveries.size} pedidos exportados en Descargas (${csvFile.name}).")
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true)
                    notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())
                }
            } catch (_: Exception) { }

            csvFile.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    fun generateAndDownloadCampaignBarcodesPdf(
        context: Context,
        campaignName: String,
        deliveries: List<pe.aimportcargo.app.feature.courier.Delivery>
    ): String {
        return try {
            val pdfDocument = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1E3A8A")
                textSize = 15f
                isFakeBoldText = true
            }
            val subtitlePaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 10f
            }
            val metaPaint = Paint().apply {
                color = Color.parseColor("#475569")
                textSize = 8.5f
            }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            val codes = deliveries.map { it.trackingCode.trim() }.filter { it.isNotBlank() }.distinct()
            val deliveryByCode = deliveries.associateBy { it.trackingCode.trim() }

            val cols = 2
            val marginX = 30f
            val gapX = 16f
            val cardWidth = (pageWidth - marginX * 2f - gapX) / cols
            val cardHeight = 112f
            val gapY = 12f

            var pageNumber = 1
            var page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas

            fun drawPageHeader(pCanvas: android.graphics.Canvas, pageIdx: Int) {
                pCanvas.drawText("Generador de Códigos para campaña: $campaignName", marginX, 34f, titlePaint)
                pCanvas.drawText(
                    "Total guías: ${codes.size} · Hoja $pageIdx",
                    marginX,
                    50f,
                    subtitlePaint
                )
            }

            drawPageHeader(canvas, pageNumber)
            var currentY = 66f
            var index = 0

            while (index < codes.size) {
                if (currentY + cardHeight > pageHeight - 28f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                    canvas = page.canvas
                    drawPageHeader(canvas, pageNumber)
                    currentY = 66f
                }

                for (col in 0 until cols) {
                    if (index >= codes.size) break
                    val code = codes[index]
                    val order = deliveryByCode[code]
                    val cardX = marginX + col * (cardWidth + gapX)

                    canvas.drawRect(cardX, currentY, cardX + cardWidth, currentY + cardHeight, borderPaint)

                    val barcodeBmp = pe.aimportcargo.app.core.barcode.Code128BarcodeGenerator.renderBarcodeBitmap(
                        code = code,
                        widthPx = 440,
                        heightPx = 120,
                        includeText = true
                    )
                    val destRect = android.graphics.RectF(
                        cardX + 10f,
                        currentY + 8f,
                        cardX + cardWidth - 10f,
                        currentY + cardHeight - 24f
                    )
                    canvas.drawBitmap(barcodeBmp, null, destRect, null)
                    barcodeBmp.recycle()

                    val clientLabel = (order?.clientName ?: "").take(28)
                    val zoneLabel = listOfNotNull(
                        order?.district?.takeIf { it.isNotBlank() },
                        order?.region?.takeIf { it.isNotBlank() }
                    ).joinToString(" · ").take(28)
                    val footerLine = if (zoneLabel.isNotBlank()) "$clientLabel ($zoneLabel)" else clientLabel
                    canvas.drawText(footerLine.take(40), cardX + 10f, currentY + cardHeight - 8f, metaPaint)

                    index++
                }
                currentY += cardHeight + gapY
            }

            pdfDocument.finishPage(page)

            val safeName = campaignName
                .replace(Regex("[^A-Za-z0-9_-]"), "_")
                .replace(Regex("_+"), "_")
                .trim('_')
                .ifBlank { "Campana" }
                .take(36)

            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val pdfFile = File(downloadsDir, "Codigos_Barra_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            val pdfUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val openPdfIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(pdfUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            try {
                context.startActivity(openPdfIntent)
            } catch (_: Exception) { }

            pdfFile.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    fun generateFallbackEvidenceBitmap(trackingCode: String, clientName: String): String {
        return try {
            val bitmap = Bitmap.createBitmap(600, 400, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)
            canvas.drawColor(android.graphics.Color.parseColor("#0B57D0"))

            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = 22f
                isFakeBoldText = true
            }

            canvas.drawText("📷 EVIDENCIA DE ENTREGA", 40f, 70f, paint)

            paint.textSize = 18f
            paint.isFakeBoldText = false
            canvas.drawText("Guía / Orden: $trackingCode", 40f, 140f, paint)
            canvas.drawText("Cliente: $clientName", 40f, 200f, paint)
            canvas.drawText("Fecha: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}", 40f, 260f, paint)

            paint.textSize = 16f
            paint.isFakeBoldText = true
            canvas.drawText("A IMPORT CARGO · CONFIRMADO ✓", 40f, 330f, paint)

            bitmapToBase64(bitmap)
        } catch (_: Exception) {
            ""
        }
    }

    fun bitmapToBase64(bitmap: Bitmap): String {
        return try {
            val scaledBitmap = compressAndScaleBitmap(bitmap, 800)
            val byteArrayOutputStream = java.io.ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            "data:image/jpeg;base64," + android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
        } catch (e: Exception) {
            ""
        }
    }

    fun fileToBase64(file: File?): String {
        if (file == null || !file.exists() || file.length() == 0L) return ""
        return try {
            val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
            if (bitmap != null) {
                bitmapToBase64(bitmap)
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun uriToBase64(context: Context, uri: Uri): String {
        return try {
            var bitmap: Bitmap? = null
            for (attempt in 1..3) {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    if (inputStream != null) {
                        bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                        inputStream.close()
                        if (bitmap != null) break
                    }
                } catch (_: Exception) { }
                Thread.sleep(80)
            }

            if (bitmap != null) {
                bitmapToBase64(bitmap)
            } else {
                uri.toString()
            }
        } catch (_: Exception) {
            uri.toString()
        }
    }

    fun generateAndDownloadPhysicalPdf(
        context: Context,
        trackingCode: String,
        clientName: String,
        address: String,
        district: String,
        region: String,
        block: String,
        tipoOperacion: String,
        dniCliente: String = "",
        tipoPrenda: String = "",
        codigoPrenda: String = ""
    ): String {
        return try {
            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = android.graphics.Paint()
            val titlePaint = android.graphics.Paint().apply {
                color = android.graphics.Color.parseColor("#0B57D0")
                textSize = 18f
                isFakeBoldText = true
            }

            val headerPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.DKGRAY
                textSize = 12f
                isFakeBoldText = true
            }

            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.BLACK
                textSize = 11f
            }

            var yPos = 50f

            // CABECERA DE HOJA DE GUÍA FÍSICA
            canvas.drawText("A IMPORT CARGO · HOJA DE GUÍA FÍSICA Y SEGUIMIENTO", 40f, yPos, titlePaint)
            yPos += 22f
            canvas.drawText("Almacén Central Lima (Av. Argentina 1450, Lima) · Sistema de Courier Última Milla", 40f, yPos, headerPaint)
            yPos += 18f
            paint.color = android.graphics.Color.LTGRAY
            paint.strokeWidth = 2f
            canvas.drawLine(40f, yPos, 555f, yPos, paint)
            yPos += 28f

            // DETALLES DE GUÍA
            canvas.drawText("CÓDIGO DE GUÍA DE SEGUIMIENTO: $trackingCode", 40f, yPos, headerPaint)
            yPos += 20f
            canvas.drawText("Tipo de Operación: $tipoOperacion", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Cliente / Destinatario: $clientName (DNI: ${if (dniCliente.isNotBlank()) dniCliente else "N/A"})", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Dirección de Entrega: $address", 40f, yPos, textPaint)
            yPos += 18f
            canvas.drawText("Distrito y Región: $district - $region", 40f, yPos, textPaint)
            yPos += 18f
            val cleanBlock = block.replace(Regex("\\s*\\d{2}:\\d{2}\\s*-\\s*\\d{2}:\\d{2}"), "").trim()
            canvas.drawText("Bloque Asignado: $cleanBlock", 40f, yPos, textPaint)
            yPos += 18f
            if (tipoPrenda.isNotBlank() || codigoPrenda.isNotBlank()) {
                canvas.drawText("Detalle de Prenda / SKU: $tipoPrenda ($codigoPrenda)", 40f, yPos, textPaint)
                yPos += 18f
            }

            yPos += 15f
            canvas.drawLine(40f, yPos, 555f, yPos, paint)
            yPos += 40f

            // SECCIÓN DE FIRMA DE RECEPCIÓN
            canvas.drawText("SECCIÓN DE CONFORMIDAD Y FIRMA DE RECEPCIÓN EN ALMACÉN / CLIENTE", 40f, yPos, headerPaint)
            yPos += 55f
            canvas.drawLine(60f, yPos, 250f, yPos, paint)
            canvas.drawLine(320f, yPos, 510f, yPos, paint)
            yPos += 15f
            canvas.drawText("Firma del Repartidor / Courier", 70f, yPos, textPaint)
            canvas.drawText("Firma del Cliente / Receptor Almacén", 325f, yPos, textPaint)

            pdfDocument.finishPage(page)

            val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val pdfFile = File(downloadsDir, "Guia_Fisica_AIC_${trackingCode}.pdf")
            FileOutputStream(pdfFile).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()

            // CREAR INTENT PARA ABRIR EL PDF AUTOMÁTICAMENTE Y VINCULARLO A LA NOTIFICACIÓN
            val pdfUri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val openPdfIntent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(pdfUri, "application/pdf")
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val pendingIntent = android.app.PendingIntent.getActivity(
                context,
                (System.currentTimeMillis() % 10000).toInt(),
                openPdfIntent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT else android.app.PendingIntent.FLAG_UPDATE_CURRENT
            )

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_app_logo)
                .setContentTitle("📄 Guía Física PDF Generada · $trackingCode")
                .setContentText("Toca aquí para abrir la Guía Física PDF de $clientName.")
                .setStyle(NotificationCompat.BigTextStyle().bigText("Se ha generado la Guía Física en Descargas.\n\nToca esta notificación para abrir el PDF."))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)

            notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), builder.build())

            try {
                context.startActivity(openPdfIntent)
            } catch (_: Exception) { }

            pdfFile.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    fun saveBitmapToCacheUri(context: Context, bitmap: Bitmap): String {
        return try {
            val file = File(context.filesDir, "foto_entrega_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            ""
        }
    }

    fun createCameraFileAndUri(context: Context): Pair<File?, Uri?> {
        return try {
            val storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES) ?: context.cacheDir
            val file = File(storageDir, "camera_evidence_${System.currentTimeMillis()}.jpg")
            if (!file.exists()) {
                file.createNewFile()
            }
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            Pair(file, uri)
        } catch (e: Exception) {
            Pair(null, null)
        }
    }

    fun createCameraUri(context: Context): Uri? {
        val pair = createCameraFileAndUri(context)
        CameraPhotoHolder.currentPhotoFile = pair.first
        CameraPhotoHolder.currentPhotoUri = pair.second
        return pair.second
    }
}
