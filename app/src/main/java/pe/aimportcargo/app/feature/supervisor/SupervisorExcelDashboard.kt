package pe.aimportcargo.app.feature.supervisor

import android.app.DatePickerDialog
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import pe.aimportcargo.app.core.excel.ExcelManifestParser
import pe.aimportcargo.app.core.excel.ParsedExcelRow
import pe.aimportcargo.app.core.notification.AppNotificationHelper
import pe.aimportcargo.app.feature.courier.Delivery
import pe.aimportcargo.app.feature.courier.currentDateString
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ExcelCampaign(
    val id: String,
    val numericId: String,
    val nombreCampana: String,
    val proveedor: String,
    val rucProveedor: String,
    val fechaCreacion: String,
    val fechaMillis: Long = 0L,
    val isVirtual: Boolean = false
)

private val IndigoAction = Color(0xFF1E3A8A)
private val SlateDark = Color(0xFF334155)
private val SlateMuted = Color(0xFF475569)
private val AmberReturn = Color(0xFFCA8A04)
private val PendingPillBg = Color(0xFFFEF3C7)
private val PendingPillText = Color(0xFFB45309)
private val DeliveredPillGreen = Color(0xFF16A34A)
private val AssignedPillGreen = Color(0xFF22C55E)
private val InRoutePillPurple = Color(0xFF9333EA)
private val FailedPillRed = Color(0xFFDC2626)
private val ReturnPillOrange = Color(0xFFEA580C)

private fun parseDmyToStartMillis(dmy: String): Long? {
    if (dmy.isBlank()) return null
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        sdf.isLenient = false
        sdf.parse(dmy.trim())?.time
    } catch (_: Exception) {
        null
    }
}

fun buildCombinedCampaigns(
    storedCampaigns: List<ExcelCampaign>,
    allDeliveries: List<Delivery>
): List<ExcelCampaign> {
    val result = storedCampaigns.toMutableList()
    val storedIds = storedCampaigns.map { it.id }.toSet()

    // Agrupar pedidos históricos que aún no tengan campaña formal asociada
    val uncampaigned = allDeliveries.filter { d ->
        d.campanaId.isBlank() || !storedIds.contains(d.campanaId)
    }

    if (uncampaigned.isNotEmpty()) {
        val grouped = uncampaigned.groupBy { d ->
            val datePart = d.uploadDate.ifBlank { "Sin fecha" }
            val provPart = d.proveedor.ifBlank { d.region.ifBlank { "General" } }
            "$datePart|$provPart"
        }
        var virtualIndex = 100
        grouped.forEach { (_, items) ->
            val sample = items.first()
            val dateStr = sample.uploadDate.ifBlank { currentDateString() }
            val reg = sample.region.ifBlank { "General" }
            val campName = sample.campanaNombre.ifBlank { "Data Excel $reg ($dateStr)" }
            val campId = sample.campanaId.ifBlank { "virtual_${dateStr.replace("/", "-")}_${reg.replace(" ", "_")}" }
            val prov = sample.proveedor.ifBlank { "LEONISA PERU" }
            result.add(
                ExcelCampaign(
                    id = campId,
                    numericId = "${virtualIndex++}",
                    nombreCampana = campName,
                    proveedor = prov,
                    rucProveedor = "20301409151",
                    fechaCreacion = dateStr,
                    fechaMillis = sample.uploadTimestamp.takeIf { it > 0L } ?: (parseDmyToStartMillis(dateStr) ?: 0L),
                    isVirtual = true
                )
            )
        }
    }

    return result.sortedByDescending { it.fechaMillis }
}

fun getCampaignDeliveries(
    campaign: ExcelCampaign,
    allDeliveries: List<Delivery>
): List<Delivery> {
    return if (!campaign.isVirtual) {
        allDeliveries.filter { it.campanaId == campaign.id }
    } else {
        allDeliveries.filter { d ->
            if (d.campanaId.isNotBlank() && d.campanaId == campaign.id) {
                true
            } else if (d.campanaId.isBlank()) {
                val dDate = d.uploadDate.ifBlank { currentDateString() }
                val dReg = d.region.ifBlank { "General" }
                val virtualId = "virtual_${dDate.replace("/", "-")}_${dReg.replace(" ", "_")}"
                virtualId == campaign.id
            } else {
                false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupervisorExcelDashboardView(
    campaigns: List<ExcelCampaign>,
    allDeliveries: List<Delivery>,
    onVerPedidos: (ExcelCampaign) -> Unit,
    onVerEstadisticas: (ExcelCampaign) -> Unit,
    onGenerarCodigos: (ExcelCampaign) -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUserUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var selectedProvider by remember { mutableStateOf("Todos") }
    var providerExpanded by remember { mutableStateOf(false) }

    var searchCampaign by remember { mutableStateOf("") }
    var startDateFilter by remember { mutableStateOf("") }
    var endDateFilter by remember { mutableStateOf("") }

    var selectedOrderStateFilter by remember { mutableStateOf("Todos") }
    var stateExpanded by remember { mutableStateOf(false) }

    var pendingParsedRows by remember { mutableStateOf<List<ParsedExcelRow>>(emptyList()) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var uploadCampaignName by remember { mutableStateOf("") }
    var uploadProvider by remember { mutableStateOf("LEONISA PERU") }
    var uploadRuc by remember { mutableStateOf("20301409151") }

    var campaignToDelete by remember { mutableStateOf<ExcelCampaign?>(null) }

    val excelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { fileUri ->
            val rows = ExcelManifestParser.parseExcelOrCsvFullRows(context, fileUri)
            if (rows.isEmpty()) {
                Toast.makeText(
                    context,
                    "No se encontraron pedidos válidos en el archivo Excel/CSV.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                val displayName = ExcelManifestParser.resolveDisplayName(context, fileUri)
                val firstProv = rows.firstOrNull { it.proveedor.isNotBlank() }?.proveedor ?: "LEONISA PERU"
                pendingParsedRows = rows
                uploadCampaignName = displayName
                uploadProvider = firstProv
                showUploadDialog = true
            }
        }
    }

    fun openDatePicker(onPicked: (String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, y, m, d ->
                val formatted = "${d.toString().padStart(2, '0')}/${(m + 1).toString().padStart(2, '0')}/$y"
                onPicked(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val providerOptions = remember(campaigns) {
        listOf("Todos") + campaigns.map { it.proveedor }.filter { it.isNotBlank() }.distinct()
    }
    val stateOptions = listOf("Todos", "Con pendientes", "Completados")

    val startMillis = remember(startDateFilter) { parseDmyToStartMillis(startDateFilter) }
    val endMillis = remember(endDateFilter) {
        parseDmyToStartMillis(endDateFilter)?.plus(86_399_999L)
    }

    val filteredCampaigns = remember(
        campaigns,
        allDeliveries,
        selectedProvider,
        searchCampaign,
        startMillis,
        endMillis,
        selectedOrderStateFilter
    ) {
        campaigns.filter { camp ->
            val matchesProvider = selectedProvider == "Todos" ||
                camp.proveedor.equals(selectedProvider, ignoreCase = true)
            val matchesSearch = searchCampaign.isBlank() ||
                camp.nombreCampana.contains(searchCampaign, ignoreCase = true) ||
                camp.numericId.contains(searchCampaign, ignoreCase = true)

            val campTime = parseDmyToStartMillis(camp.fechaCreacion) ?: camp.fechaMillis
            val matchesStart = startMillis == null || campTime >= startMillis
            val matchesEnd = endMillis == null || campTime <= endMillis

            val campDeliveries = getCampaignDeliveries(camp, allDeliveries)
            val total = campDeliveries.size
            val done = campDeliveries.count { it.status == "Entregado" }
            val pending = (total - done).coerceAtLeast(0)

            val matchesState = when (selectedOrderStateFilter) {
                "Con pendientes" -> pending > 0
                "Completados" -> total > 0 && pending == 0
                else -> true
            }

            matchesProvider && matchesSearch && matchesStart && matchesEnd && matchesState
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // CABECERA & BOTÓN SUBIR EXCEL EXCLUSIVO DE SUPERVISOR
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Datas Excel & Campañas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "Solo el Supervisor sube archivos Excel. Selecciona una campaña para gestionar pedidos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AdminPrimaryBlue.copy(alpha = 0.1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = AdminPrimaryBlue,
                                modifier = Modifier.padding(10.dp).size(24.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { excelPickerLauncher.launch(arrayOf("*/*")) },
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoAction),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("upload_excel_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Subir Data Excel (.xlsx / .csv)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // PANEL DE FILTROS ESTILO DASHBOARD (PROVEEDOR, CAMPAÑA, FECHAS, ESTADO, LIMPIAR)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = providerExpanded,
                        onExpandedChange = { providerExpanded = !providerExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedProvider,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filtrar por proveedor") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                .fillMaxWidth(),
                            singleLine = true
                        )
                        ExposedDropdownMenu(
                            expanded = providerExpanded,
                            onDismissRequest = { providerExpanded = false }
                        ) {
                            providerOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedProvider = option
                                        providerExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchCampaign,
                        onValueChange = { searchCampaign = it },
                        label = { Text("Buscar por nombre de campaña") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SlateMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openDatePicker { startDateFilter = it } },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = startDateFilter.ifBlank { "Fecha inicio" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        OutlinedButton(
                            onClick = { openDatePicker { endDateFilter = it } },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = endDateFilter.ifBlank { "Fecha fin" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = stateExpanded,
                            onExpandedChange = { stateExpanded = !stateExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedOrderStateFilter,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Estado por pedidos") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth(),
                                singleLine = true
                            )
                            ExposedDropdownMenu(
                                expanded = stateExpanded,
                                onDismissRequest = { stateExpanded = false }
                            ) {
                                stateOptions.forEach { stateOption ->
                                    DropdownMenuItem(
                                        text = { Text(stateOption) },
                                        onClick = {
                                            selectedOrderStateFilter = stateOption
                                            stateExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                selectedProvider = "Todos"
                                searchCampaign = ""
                                startDateFilter = ""
                                endDateFilter = ""
                                selectedOrderStateFilter = "Todos"
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Limpiar filtros", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // RESUMEN DE CAMPAÑAS
        item {
            Text(
                text = "Campañas Registradas (${filteredCampaigns.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
        }

        if (filteredCampaigns.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Text("No hay datas Excel para los filtros actuales.", fontWeight = FontWeight.Bold)
                        Text(
                            "Presiona 'Subir Data Excel' para cargar un manifiesto de pedidos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(filteredCampaigns, key = { it.id }) { campaign ->
                val campDeliveries = getCampaignDeliveries(campaign, allDeliveries)
                val total = campDeliveries.size
                val delivered = campDeliveries.count { it.status == "Entregado" }
                val pending = (total - delivered).coerceAtLeast(0)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ID ${campaign.numericId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = campaign.nombreCampana,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (pending > 0) PendingPillBg else DeliveredPillGreen.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (pending > 0) "$pending Pendientes" else "Completado",
                                    color = if (pending > 0) PendingPillText else DeliveredPillGreen,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Business,
                                        contentDescription = null,
                                        tint = SlateMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = campaign.proveedor,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF334155)
                                    )
                                }
                                if (campaign.rucProveedor.isNotBlank()) {
                                    Text(
                                        text = campaign.rucProveedor,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$delivered/$total entregados",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "$pending faltan · ${campaign.fechaCreacion}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onVerPedidos(campaign) },
                                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAction),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("ver_pedidos_button_${campaign.id}")
                                ) {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ver Pedidos", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                Button(
                                    onClick = { onVerEstadisticas(campaign) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("estadisticas_campana_button_${campaign.id}")
                                ) {
                                    Icon(Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Estadísticas", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val path = AppNotificationHelper.generateAndDownloadCampaignChangesCsv(
                                            context = context,
                                            campaignName = campaign.nombreCampana,
                                            provider = campaign.proveedor,
                                            deliveries = campDeliveries
                                        )
                                        if (path.isNotBlank()) {
                                            Toast.makeText(
                                                context,
                                                "Cambios de '${campaign.nombreCampana}' exportados en Descargas (${campDeliveries.size} pedidos).",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            Toast.makeText(context, "No se pudo exportar la campaña.", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    border = BorderStroke(1.dp, IndigoAction.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = IndigoAction),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("exportar_campana_button_${campaign.id}")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Exportar", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                OutlinedButton(
                                    onClick = { onGenerarCodigos(campaign) },
                                    border = BorderStroke(1.dp, Color(0xFF334155).copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1E293B)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("generar_codigos_campana_button_${campaign.id}")
                                ) {
                                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Códigos", fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                OutlinedButton(
                                    onClick = { campaignToDelete = campaign },
                                    border = BorderStroke(1.dp, FailedPillRed.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FailedPillRed),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("eliminar_campana_button_${campaign.id}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar campaña", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DIÁLOGO DE CONFIRMACIÓN DE SUBIDA DE EXCEL (EXCLUSIVO SUPERVISOR)
    if (showUploadDialog) {
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Confirmar Subida de Data Excel", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Se detectaron ${pendingParsedRows.size} pedidos válidos en el archivo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IndigoAction,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = uploadCampaignName,
                        onValueChange = { uploadCampaignName = it },
                        label = { Text("Nombre de Campaña") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uploadProvider,
                        onValueChange = { uploadProvider = it },
                        label = { Text("Proveedor") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = uploadRuc,
                        onValueChange = { uploadRuc = it },
                        label = { Text("RUC Proveedor") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val todayStr = currentDateString()
                        val nowMillis = System.currentTimeMillis()
                        val campId = "camp_$nowMillis"
                        val numericId = ((campaigns.size + 390)).toString()
                        val finalName = uploadCampaignName.trim().ifBlank { "Campaña $todayStr" }
                        val finalProvider = uploadProvider.trim().ifBlank { "LEONISA PERU" }
                        val finalRuc = uploadRuc.trim()

                        val campMap = hashMapOf(
                            "numericId" to numericId,
                            "nombreCampana" to finalName,
                            "proveedor" to finalProvider,
                            "rucProveedor" to finalRuc,
                            "fechaCreacion" to todayStr,
                            "fechaMillis" to nowMillis,
                            "totalPedidos" to pendingParsedRows.size,
                            "creadoPorUid" to currentUserUid,
                            "timestamp" to FieldValue.serverTimestamp()
                        )
                        try {
                            db.collection("campanas_excel").document(campId).set(campMap)
                            for (row in pendingParsedRows) {
                                val guideMap = hashMapOf(
                                    "code" to row.trackingCode,
                                    "clientName" to row.clientName,
                                    "phone" to row.phone,
                                    "address" to row.address,
                                    "district" to row.district,
                                    "region" to row.region,
                                    "dniCliente" to row.dni,
                                    "proveedor" to finalProvider,
                                    "campanaId" to campId,
                                    "campanaNombre" to finalName,
                                    "fechaSubida" to todayStr,
                                    "fechaImportacion" to FieldValue.serverTimestamp()
                                )
                                db.collection("guias_excel").document(row.trackingCode).set(guideMap)

                                val deliveryMap = hashMapOf(
                                    "trackingCode" to row.trackingCode,
                                    "clientName" to row.clientName,
                                    "phone" to row.phone,
                                    "address" to row.address,
                                    "district" to row.district,
                                    "region" to row.region,
                                    "originAddress" to "Almacén Central (Av. Argentina 1450, Lima)",
                                    "block" to "Bloque 1 (Mañana)",
                                    "status" to "En Ruta",
                                    "tipoOperacion" to "Entrega Estándar",
                                    "dniCliente" to row.dni,
                                    "photoUrl" to "",
                                    "notes" to "",
                                    "courierUid" to "",
                                    "asignadoNombre" to "Asignado",
                                    "campanaId" to campId,
                                    "campanaNombre" to finalName,
                                    "proveedor" to finalProvider,
                                    "fechaSubida" to todayStr,
                                    "fechaImportacion" to FieldValue.serverTimestamp(),
                                    "fechaCreacion" to FieldValue.serverTimestamp()
                                )
                                db.collection("entregas").document(row.trackingCode).set(deliveryMap)
                            }
                            Toast.makeText(
                                context,
                                "✅ Data Excel '$finalName' subida (${pendingParsedRows.size} pedidos).",
                                Toast.LENGTH_LONG
                            ).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error al subir Excel: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                        showUploadDialog = false
                        pendingParsedRows = emptyList()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAction)
                ) {
                    Text("Subir Campaña")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // DIÁLOGO DE CONFIRMACIÓN PARA ELIMINAR CAMPAÑA Y SUS PEDIDOS
    if (campaignToDelete != null) {
        val targetCamp = campaignToDelete!!
        val campDeliveries = getCampaignDeliveries(targetCamp, allDeliveries)
        AlertDialog(
            onDismissRequest = { campaignToDelete = null },
            title = { Text("Eliminar Campaña Excel", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "¿Deseas eliminar '${targetCamp.nombreCampana}' y sus ${campDeliveries.size} pedidos asociados de Firestore?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        try {
                            if (!targetCamp.isVirtual) {
                                db.collection("campanas_excel").document(targetCamp.id).delete()
                            }
                            campDeliveries.forEach { d ->
                                db.collection("entregas").document(d.id).delete()
                                db.collection("guias_excel").document(d.trackingCode).delete()
                            }
                            Toast.makeText(context, "Campaña eliminada correctamente.", Toast.LENGTH_SHORT).show()
                        } catch (_: Exception) { }
                        campaignToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = FailedPillRed)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { campaignToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupervisorCampaignOrdersView(
    campaign: ExcelCampaign,
    deliveries: List<Delivery>,
    onBack: () -> Unit,
    onOpenMap: (tracking: String, client: String, address: String, district: String, status: String, originAddress: String) -> Unit
) {
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }

    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusChip by remember { mutableStateOf("Todos") }
    var selectedZoneFilter by remember { mutableStateOf("Todas") }

    var photosModalDelivery by remember { mutableStateOf<Delivery?>(null) }
    var motiveModalDelivery by remember { mutableStateOf<Delivery?>(null) }
    var motiveInput by remember { mutableStateOf("") }

    val ucayaliCount = remember(deliveries) { deliveries.count { matchesOrderZoneFilter(it, "Ucayali") } }
    val huanucoCount = remember(deliveries) { deliveries.count { matchesOrderZoneFilter(it, "Huánuco") } }
    val tingoCount = remember(deliveries) { deliveries.count { matchesOrderZoneFilter(it, "Tingo María") } }

    val filteredOrders = remember(deliveries, searchQuery, selectedStatusChip, selectedZoneFilter) {
        deliveries.filter { d ->
            val matchesQuery = searchQuery.isBlank() ||
                d.trackingCode.contains(searchQuery, ignoreCase = true) ||
                d.clientName.contains(searchQuery, ignoreCase = true) ||
                d.dniCliente.contains(searchQuery, ignoreCase = true) ||
                d.district.contains(searchQuery, ignoreCase = true)

            val matchesChip = when (selectedStatusChip) {
                "Entregado" -> d.status == "Entregado"
                "En reparto" -> d.status == "En Ruta" || d.status == "Pendiente"
                "Fallido" -> d.status == "Fallida" || d.status == "Devolucion"
                else -> true
            }

            val matchesZone = matchesOrderZoneFilter(d, selectedZoneFilter)

            matchesQuery && matchesChip && matchesZone
        }
    }

    val total = deliveries.size
    val deliveredCount = deliveries.count { it.status == "Entregado" }
    val pendingCount = (total - deliveredCount).coerceAtLeast(0)

    Column(modifier = Modifier.fillMaxSize()) {
        // CABECERA DE PEDIDOS DE LA CAMPAÑA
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
                        modifier = Modifier.testTag("back_to_campaigns_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a Datas Excel",
                            tint = IndigoAction
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = campaign.nombreCampana,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${campaign.proveedor} · $deliveredCount/$total entregados ($pendingCount faltan)",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                    }
                    IconButton(
                        onClick = {
                            val listToExport = if (selectedZoneFilter == "Todas") deliveries else filteredOrders
                            val path = AppNotificationHelper.generateAndDownloadCampaignChangesCsv(
                                context = context,
                                campaignName = campaign.nombreCampana,
                                provider = campaign.proveedor,
                                deliveries = listToExport
                            )
                            if (path.isNotBlank()) {
                                Toast.makeText(
                                    context,
                                    "Cambios exportados (${listToExport.size} pedidos) en Descargas.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(context, "Error al exportar CSV.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.testTag("orders_export_changes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Exportar cambios de esta campaña",
                            tint = IndigoAction
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar por N° guía, nombre o DNI") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = IndigoAction) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Todos", "Entregado", "En reparto", "Fallido").forEach { chipLabel ->
                        FilterChip(
                            selected = selectedStatusChip == chipLabel,
                            onClick = { selectedStatusChip = chipLabel },
                            label = { Text(chipLabel, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }

                // FILTRO POR ZONA / DATA: UCAYALI, HUÁNUCO Y TINGO MARÍA
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Filtrar por Zona (Data):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SlateMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val zoneChips = listOf(
                            "Todas" to "Todas ($total)",
                            "Ucayali" to "Ucayali ($ucayaliCount)",
                            "Huánuco" to "Huánuco ($huanucoCount)",
                            "Tingo María" to "Tingo María ($tingoCount)"
                        )
                        zoneChips.forEach { (zoneKey, zoneLabel) ->
                            FilterChip(
                                selected = selectedZoneFilter == zoneKey,
                                onClick = { selectedZoneFilter = zoneKey },
                                label = { Text(zoneLabel, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.testTag("zone_filter_chip_${zoneKey.lowercase().replace(" ", "_")}")
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredOrders.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No hay pedidos que coincidan con el filtro.", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                items(filteredOrders, key = { it.id }) { order ->
                    val photoCount = remember(order.photoUrl) {
                        if (order.photoUrl.isBlank()) 0
                        else order.photoUrl.split("|||").count { it.isNotBlank() }
                    }
                    val isDelivered = order.status == "Entregado"
                    val statusLabel = when (order.status) {
                        "Entregado" -> "entregado"
                        "Fallida" -> "fallido"
                        "Devolucion" -> "devolucion"
                        else -> "en reparto"
                    }
                    val statusColor = when (order.status) {
                        "Entregado" -> DeliveredPillGreen
                        "Fallida" -> FailedPillRed
                        "Devolucion" -> ReturnPillOrange
                        else -> InRoutePillPurple
                    }
                    val isAssigned = order.courierUid.isNotBlank() || order.asignadoNombre.isNotBlank()

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // CABECERA DE BOTONES DE ACCIÓN (Ver fotos: N / Devolver a reparto / Entregar / Registrar un motivo)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { photosModalDelivery = order },
                                    colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ver_fotos_button_${order.trackingCode}")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Ver fotos: $photoCount", fontWeight = FontWeight.Bold)
                                }

                                if (isDelivered) {
                                    Button(
                                        onClick = {
                                            try {
                                                db.collection("entregas").document(order.id)
                                                    .update("status", "En Ruta")
                                                Toast.makeText(
                                                    context,
                                                    "Pedido ${order.trackingCode} devuelto a reparto.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } catch (_: Exception) { }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberReturn),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("devolver_reparto_button_${order.trackingCode}")
                                    ) {
                                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Devolver a reparto", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            try {
                                                db.collection("entregas").document(order.id)
                                                    .update("status", "Entregado")
                                                Toast.makeText(
                                                    context,
                                                    "Pedido ${order.trackingCode} marcado como Entregado.",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } catch (_: Exception) { }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = IndigoAction),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("entregar_button_${order.trackingCode}")
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Entregar", fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            motiveInput = order.notes
                                            motiveModalDelivery = order
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SlateMuted),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("registrar_motivo_button_${order.trackingCode}")
                                    ) {
                                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Registrar un motivo", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            // CAMPOS DE CABECERA DEL PEDIDO: GUÍA, ESTADO, ASIGNADO, NOMBRE, DNI, DIRECCIÓN
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = order.trackingCode,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = statusColor
                                    ) {
                                        Text(
                                            text = statusLabel,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isAssigned) AssignedPillGreen else Color(0xFF94A3B8)
                                    ) {
                                        Text(
                                            text = if (isAssigned) "Asignado" else "Sin asignar",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelMedium,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        onOpenMap(
                                            order.trackingCode,
                                            order.clientName,
                                            order.address,
                                            order.district,
                                            order.status,
                                            order.originAddress
                                        )
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Ver ubicación en mapa",
                                        tint = IndigoAction
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = order.clientName.uppercase(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "DNI: ${order.dniCliente.ifBlank { "No registrado" }} · Tel: ${order.phone.ifBlank { "No registrado" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = order.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF334155)
                                )
                                Text(
                                    text = "${order.region.uppercase()} - ${order.district.uppercase()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }

                            if (order.notes.isNotBlank() && !order.notes.startsWith("Importado desde Excel")) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = FailedPillRed.copy(alpha = 0.08f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Motivo registrado: ${order.notes}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FailedPillRed,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // MODAL VER FOTOS DE ENTREGA
    if (photosModalDelivery != null) {
        val target = photosModalDelivery!!
        val parsedPhotos = remember(target.photoUrl) {
            if (target.photoUrl.isBlank()) {
                emptyList<Any>()
            } else {
                target.photoUrl.split("|||").filter { it.isNotBlank() }.map { raw ->
                    if (raw.contains("base64,")) {
                        try {
                            val pure = raw.substringAfter("base64,")
                            val bytes = Base64.decode(pure, Base64.NO_WRAP)
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: raw
                        } catch (_: Exception) {
                            raw
                        }
                    } else {
                        raw
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = { photosModalDelivery = null },
            title = { Text("Fotos del Pedido ${target.trackingCode}", fontWeight = FontWeight.Bold) },
            text = {
                if (parsedPhotos.isEmpty()) {
                    Text(
                        "Este pedido aún no tiene fotos de evidencia cargadas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        parsedPhotos.forEachIndexed { index, model ->
                            AsyncImage(
                                model = model,
                                contentDescription = "Foto evidencia ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { photosModalDelivery = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // MODAL REGISTRAR UN MOTIVO
    if (motiveModalDelivery != null) {
        val target = motiveModalDelivery!!
        val presetMotives = listOf(
            "Cliente ausente en domicilio",
            "Dirección incorrecta o incompleta",
            "Teléfono no contesta",
            "Rechazado por el cliente",
            "Reprogramado para mañana"
        )
        AlertDialog(
            onDismissRequest = { motiveModalDelivery = null },
            title = { Text("Registrar Motivo · ${target.trackingCode}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Selecciona o escribe el motivo de incidencia para ${target.clientName}:",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presetMotives.forEach { preset ->
                            FilterChip(
                                selected = motiveInput == preset,
                                onClick = { motiveInput = preset },
                                label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = motiveInput,
                        onValueChange = { motiveInput = it },
                        label = { Text("Motivo / Observación") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = motiveInput.trim()
                        if (trimmed.isNotEmpty()) {
                            try {
                                db.collection("entregas").document(target.id).update(
                                    mapOf(
                                        "notes" to trimmed,
                                        "status" to "Fallida"
                                    )
                                )
                                Toast.makeText(
                                    context,
                                    "Motivo guardado para guía ${target.trackingCode}.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (_: Exception) { }
                            motiveModalDelivery = null
                        } else {
                            Toast.makeText(context, "Ingresa un motivo antes de guardar.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoAction)
                ) {
                    Text("Guardar Motivo")
                }
            },
            dismissButton = {
                TextButton(onClick = { motiveModalDelivery = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
