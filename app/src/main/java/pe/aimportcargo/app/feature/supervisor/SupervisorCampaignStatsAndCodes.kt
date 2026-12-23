package pe.aimportcargo.app.feature.supervisor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.aimportcargo.app.core.barcode.Code128BarcodeView
import pe.aimportcargo.app.core.notification.AppNotificationHelper
import pe.aimportcargo.app.feature.courier.Delivery
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Locale

private val NavyStat = Color(0xFF0F172A)
private val EmeraldStat = Color(0xFF15803D)
private val AmberStat = Color(0xFFD97706)
private val TealChart = Color(0xFF0D9488)
private val IndigoBtn = Color(0xFF1E3A8A)
private val SlateText = Color(0xFF475569)

private val ChartPalette = listOf(
    Color(0xFF0D9488),
    Color(0xFF2563EB),
    Color(0xFFD97706),
    Color(0xFF9333EA),
    Color(0xFF16A34A),
    Color(0xFFDC2626),
    Color(0xFF0284C7)
)

internal fun normalizeZoneSearchText(raw: String): String {
    val decomposed = Normalizer.normalize(raw.lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}

internal fun isTingoMariaOrder(delivery: Delivery): Boolean {
    val haystack = normalizeZoneSearchText("${delivery.region} ${delivery.district} ${delivery.address}")
    return haystack.contains("tingo maria") ||
        haystack.contains("rupa-rupa") ||
        haystack.contains("rupa rupa") ||
        haystack.contains("leoncio prado") ||
        haystack.contains("castillo grande") ||
        haystack.contains("tingales") ||
        haystack.contains("luyando") ||
        haystack.contains("aucayacu")
}

internal fun isUcayaliOrder(delivery: Delivery): Boolean {
    val haystack = normalizeZoneSearchText("${delivery.region} ${delivery.district} ${delivery.address}")
    return haystack.contains("ucayali") ||
        haystack.contains("ucuyali") ||
        haystack.contains("pucallpa") ||
        haystack.contains("calleria") ||
        haystack.contains("yarinacocha") ||
        haystack.contains("manantay") ||
        haystack.contains("campo verde") ||
        haystack.contains("padre abad") ||
        haystack.contains("aguaytia")
}

internal fun isHuanucoOrder(delivery: Delivery): Boolean {
    if (isTingoMariaOrder(delivery)) return false
    val haystack = normalizeZoneSearchText("${delivery.region} ${delivery.district} ${delivery.address}")
    return haystack.contains("huanuco") ||
        haystack.contains("amarilis") ||
        haystack.contains("pillco marca") ||
        haystack.contains("ambo") ||
        haystack.contains("tomayquichua") ||
        haystack.contains("chinchao")
}

internal fun matchesOrderZoneFilter(delivery: Delivery, zoneFilter: String): Boolean {
    return when (zoneFilter) {
        "Ucayali" -> isUcayaliOrder(delivery)
        "Huánuco" -> isHuanucoOrder(delivery)
        "Tingo María" -> isTingoMariaOrder(delivery)
        else -> true
    }
}

internal fun resolveDepartmentLabel(delivery: Delivery): String {
    return when {
        isTingoMariaOrder(delivery) -> "TINGO MARÍA"
        isUcayaliOrder(delivery) -> "UCAYALI"
        isHuanucoOrder(delivery) -> "HUÁNUCO"
        delivery.region.isNotBlank() -> delivery.region.uppercase()
        else -> "OTROS"
    }
}

private fun parseDmyMillisForChart(dmy: String): Long {
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(dmy.trim())?.time ?: 0L
    } catch (_: Exception) {
        0L
    }
}

@Composable
fun SupervisorCampaignStatsScreen(
    campaign: ExcelCampaign,
    deliveries: List<Delivery>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val totalCount = deliveries.size
    val deliveredList = remember(deliveries) { deliveries.filter { it.status == "Entregado" } }
    val deliveredCount = deliveredList.size
    val processedOtherCount = (totalCount - deliveredCount).coerceAtLeast(0)
    val inRouteCount = deliveries.count { it.status == "En Ruta" || it.status == "Pendiente" }
    val failedCount = deliveries.count { it.status == "Fallida" || it.status == "Devolucion" }
    val effectivenessPct = if (totalCount > 0) (deliveredCount * 100) / totalCount else 0

    // Datos de pastel: Entregados por Departamento (si aún no hay entregados, usa todos para mostrar distribución)
    val deptSource = if (deliveredList.isNotEmpty()) deliveredList else deliveries
    val deptSlices = remember(deptSource) {
        deptSource
            .groupBy { resolveDepartmentLabel(it) }
            .map { (label, items) -> label to items.size }
            .sortedByDescending { it.second }
    }

    // Datos de línea: Entregas Diarias agrupadas por fecha
    val dailyPoints = remember(deliveredList, deliveries) {
        val base = if (deliveredList.isNotEmpty()) deliveredList else deliveries
        base
            .groupBy { it.uploadDate.ifBlank { "Sin fecha" } }
            .map { (dateStr, items) ->
                Triple(dateStr, items.size, parseDmyMillisForChart(dateStr))
            }
            .sortedBy { it.third }
    }

    // Datos de barras: Conexiones por Distrito (Entregados)
    val districtCounts = remember(deliveredList) {
        deliveredList
            .groupBy { d ->
                val reg = d.region.ifBlank { "SIN REGIÓN" }.uppercase()
                val dist = d.district.ifBlank { "SIN DISTRITO" }.uppercase()
                "$reg - $dist"
            }
            .map { (label, items) -> label to items.size }
            .sortedByDescending { it.second }
    }
    var selectedDistrictLabel by remember(districtCounts) {
        mutableStateOf(districtCounts.firstOrNull()?.first)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("stats_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver a Datas Excel",
                        tint = IndigoBtn
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Estadísticas de Pedidos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NavyStat
                    )
                    Text(
                        text = "${campaign.nombreCampana} · ${campaign.proveedor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = {
                        val path = AppNotificationHelper.generateAndDownloadCampaignChangesCsv(
                            context = context,
                            campaignName = campaign.nombreCampana,
                            provider = campaign.proveedor,
                            deliveries = deliveries
                        )
                        if (path.isNotBlank()) {
                            Toast.makeText(context, "Cambios exportados en Descargas.", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "No se pudo exportar la data.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("stats_export_csv_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Exportar", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // KPI PILLS SUPERIORES: Total pedidos | Entregados | Procesados
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatHighlightPill(
                        label = "Total pedidos",
                        value = totalCount,
                        bgColor = NavyStat,
                        modifier = Modifier.weight(1f)
                    )
                    StatHighlightPill(
                        label = "Entregados",
                        value = deliveredCount,
                        bgColor = EmeraldStat,
                        modifier = Modifier.weight(1f)
                    )
                    StatHighlightPill(
                        label = "Procesados",
                        value = processedOtherCount,
                        bgColor = AmberStat,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "En reparto: $inRouteCount · Incidencias: $failedCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Efectividad: $effectivenessPct%",
                            style = MaterialTheme.typography.bodySmall,
                            color = IndigoBtn,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // GRÁFICO CIRCULAR: ENTREGADOS POR DEPARTAMENTO
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (deliveredList.isNotEmpty()) {
                                "Entregados por Departamento"
                            } else {
                                "Distribución por Departamento (Total campaña)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyStat
                        )

                        if (deptSlices.isEmpty()) {
                            Text(
                                text = "No hay datos de departamentos en esta campaña.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        } else {
                            val totalSlices = deptSlices.sumOf { it.second }.coerceAtLeast(1)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(160.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        var startAngle = -90f
                                        deptSlices.forEachIndexed { index, (_, count) ->
                                            val sweep = (count.toFloat() / totalSlices.toFloat()) * 360f
                                            drawArc(
                                                color = ChartPalette[index % ChartPalette.size],
                                                startAngle = startAngle,
                                                sweepAngle = sweep,
                                                useCenter = true
                                            )
                                            if (deptSlices.size > 1) {
                                                drawArc(
                                                    color = Color.White,
                                                    startAngle = startAngle,
                                                    sweepAngle = sweep,
                                                    useCenter = true,
                                                    style = Stroke(width = 3f)
                                                )
                                            }
                                            startAngle += sweep
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    deptSlices.forEachIndexed { index, (label, count) ->
                                        val pct = (count * 100) / totalSlices
                                        val sliceColor = ChartPalette[index % ChartPalette.size]
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clip(CircleShape)
                                                    .background(sliceColor)
                                            )
                                            Column {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NavyStat
                                                )
                                                Text(
                                                    text = "$count pedidos ($pct%)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SlateText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // GRÁFICO DE LÍNEAS: ENTREGAS DIARIAS
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (deliveredList.isNotEmpty()) {
                                "Entregas Diarias"
                            } else {
                                "Pedidos Cargados por Fecha"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyStat
                        )

                        if (dailyPoints.isEmpty()) {
                            Text(
                                text = "Aún no hay fechas registradas para graficar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        } else {
                            val maxVal = (dailyPoints.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(end = 8.dp, bottom = 22.dp)
                                        .height(150.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text("$maxVal", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                    Text("${(maxVal + 1) / 2}", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                    Text("0", style = MaterialTheme.typography.labelSmall, color = SlateText)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(180.dp)
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                    ) {
                                        val gridColor = Color(0xFFE2E8F0)
                                        listOf(0f, 0.5f, 1f).forEach { frac ->
                                            val y = size.height * frac
                                            drawLine(
                                                color = gridColor,
                                                start = Offset(0f, y),
                                                end = Offset(size.width, y),
                                                strokeWidth = 2f
                                            )
                                        }

                                        val count = dailyPoints.size
                                        val coords = dailyPoints.mapIndexed { idx, (_, value, _) ->
                                            val x = if (count == 1) {
                                                size.width / 2f
                                            } else {
                                                val pad = 24f
                                                pad + (idx.toFloat() / (count - 1).toFloat()) * (size.width - pad * 2f)
                                            }
                                            val yRatio = value.toFloat() / maxVal.toFloat()
                                            val y = size.height - (yRatio * (size.height - 16f)) - 4f
                                            Offset(x, y)
                                        }

                                        if (coords.size > 1) {
                                            val linePath = Path().apply {
                                                moveTo(coords.first().x, coords.first().y)
                                                for (i in 1 until coords.size) {
                                                    lineTo(coords[i].x, coords[i].y)
                                                }
                                            }
                                            drawPath(
                                                path = linePath,
                                                color = TealChart,
                                                style = Stroke(
                                                    width = 5f,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round
                                                )
                                            )
                                        }

                                        coords.forEach { pt ->
                                            drawCircle(
                                                color = Color.White,
                                                radius = 9f,
                                                center = pt
                                            )
                                            drawCircle(
                                                color = TealChart,
                                                radius = 6f,
                                                center = pt
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        dailyPoints.forEach { (dateStr, count, _) ->
                                            Text(
                                                text = "${dateStr.take(5)} ($count)",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NavyStat,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // GRÁFICO DE BARRAS: CONEXIONES POR DISTRITO (ENTREGADOS)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Conexiones por Distrito (Entregados)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyStat
                        )

                        if (districtCounts.isEmpty()) {
                            Text(
                                text = "Aún no hay pedidos entregados por distrito en esta campaña.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateText
                            )
                        } else {
                            val selectedEntry = districtCounts.firstOrNull { it.first == selectedDistrictLabel }
                                ?: districtCounts.first()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(
                                        text = selectedEntry.first,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyStat
                                    )
                                    Text(
                                        text = "Entregados: ${selectedEntry.second}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TealChart,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            val maxDistrictCount = (districtCounts.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                districtCounts.forEach { (distLabel, count) ->
                                    val isSelected = distLabel == selectedEntry.first
                                    val barHeightDp = ((count.toFloat() / maxDistrictCount.toFloat()) * 110f).coerceAtLeast(14f).dp
                                    val shortName = distLabel.substringAfter(" - ").take(10)

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .width(72.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedDistrictLabel = distLabel }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) IndigoBtn else TealChart
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(28.dp)
                                                .height(barHeightDp)
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                .background(if (isSelected) IndigoBtn else TealChart)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = shortName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatHighlightPill(
    label: String,
    value: Int,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$label:",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
    }
}

@Composable
fun SupervisorCampaignBarcodesScreen(
    campaign: ExcelCampaign,
    deliveries: List<Delivery>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val uniqueOrders = remember(deliveries) {
        deliveries
            .filter { it.trackingCode.isNotBlank() }
            .distinctBy { it.trackingCode.trim() }
    }
    val allIdsCommaText = remember(uniqueOrders) {
        uniqueOrders.joinToString(", ") { it.trackingCode.trim() }
    }

    var searchCodeQuery by remember { mutableStateOf("") }
    val filteredOrders = remember(uniqueOrders, searchCodeQuery) {
        if (searchCodeQuery.isBlank()) {
            uniqueOrders
        } else {
            uniqueOrders.filter {
                it.trackingCode.contains(searchCodeQuery, ignoreCase = true) ||
                    it.clientName.contains(searchCodeQuery, ignoreCase = true) ||
                    it.district.contains(searchCodeQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("barcodes_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a Datas Excel",
                            tint = IndigoBtn
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Generador de Códigos para campaña",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyStat
                        )
                        Text(
                            text = "${campaign.nombreCampana} · ${uniqueOrders.size} guías capturadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("IDs Campaña", allIdsCommaText))
                            Toast.makeText(
                                context,
                                "${uniqueOrders.size} números de guía copiados.",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        enabled = uniqueOrders.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("copy_campaign_ids_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copiar IDs", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val pdfPath = AppNotificationHelper.generateAndDownloadCampaignBarcodesPdf(
                                context = context,
                                campaignName = campaign.nombreCampana,
                                deliveries = uniqueOrders
                            )
                            if (pdfPath.isNotBlank()) {
                                Toast.makeText(
                                    context,
                                    "PDF con ${uniqueOrders.size} códigos generado en Descargas.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(context, "Error al generar PDF de códigos.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = uniqueOrders.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoBtn),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("export_barcodes_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF Códigos", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // BLOQUE SUPERIOR: "IDs a generar: 10555015, 10555234, ..."
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                tint = IndigoBtn,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "IDs a generar (${uniqueOrders.size}):",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyStat
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 120.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = allIdsCommaText.ifBlank { "Sin guías registradas en esta campaña." },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 18.sp
                                    ),
                                    color = Color(0xFF1E293B)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = searchCodeQuery,
                            onValueChange = { searchCodeQuery = it },
                            label = { Text("Filtrar código de barra o cliente") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IndigoBtn) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            if (filteredOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No se encontraron guías para generar códigos de barra.", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                itemsIndexed(filteredOrders, key = { _, item -> item.id }) { index, order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${index + 1} · ${order.clientName.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyStat,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${order.region} - ${order.district}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            Code128BarcodeView(
                                code = order.trackingCode,
                                barHeight = 72.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
